package com.queueapp.backend.service;

import com.queueapp.backend.entity.Appointment;
import com.queueapp.backend.repository.AppointmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;

@Service
@Transactional
public class ReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");

    private final AppointmentRepository appointmentRepository;
    private final JavaMailSender mailSender;

    @Value("${app.reminder.enabled:false}")
    private boolean reminderEnabled;

    @Value("${app.reminder.hours-before:12}")
    private int hoursBefore;

    @Value("${app.reminder.max-hours-before:24}")
    private int maxHoursBefore;

    public ReminderService(AppointmentRepository appointmentRepository, ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.appointmentRepository = appointmentRepository;
        this.mailSender = mailSenderProvider.getIfAvailable();
    }

    @Scheduled(fixedRate = 3600000)
    public void sendAppointmentReminders() {
        if (!reminderEnabled) {
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate dayAfter = today.plusDays(2);

        List<Appointment> pending = appointmentRepository.findPendingReminders(today, dayAfter);

        int sent = 0;
        for (Appointment appointment : pending) {
            try {
                if (shouldSendReminder(appointment)) {
                    sendReminder(appointment);
                    appointment.setReminderSent(true);
                    appointmentRepository.save(appointment);
                    sent++;
                }
            } catch (Exception e) {
                log.error("Failed to send reminder for {}: {}", appointment.getQueueNumber(), e.getMessage());
            }
        }

        if (sent > 0) {
            log.info("Sent {} appointment reminder(s)", sent);
        }
    }

    private boolean shouldSendReminder(Appointment appointment) {
        LocalDateTime appointmentDt = LocalDateTime.of(
                appointment.getAppointmentDate(),
                LocalTime.parse(appointment.getAppointmentTime(), TIME_FMT)
        );
        LocalDateTime now = LocalDateTime.now();
        long hoursUntil = Duration.between(now, appointmentDt).toHours();

        return hoursUntil >= hoursBefore && hoursUntil <= maxHoursBefore;
    }

    private void sendReminder(Appointment appointment) {
        String email = appointment.getEmail();
        if (email == null || email.isBlank()) return;

        if (mailSender == null) {
            log.warn("MailSender not configured — skipping reminder for {}", email);
            return;
        }

        String encodedQueue = URLEncoder.encode(appointment.getQueueNumber(), StandardCharsets.UTF_8);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Appointment Reminder - QueueApp");
        message.setText(String.format(
                "Dear %s,\n\nThis is a reminder about your upcoming appointment.\n\n" +
                "Service: %s\nDate: %s\nTime: %s\nQueue Number: %s\n\n" +
                "Please arrive on time. You can track your queue position in real-time at:\n" +
                "http://localhost:3000/queue/%s\n\nThank you,\nQueueApp Team",
                appointment.getCustomerName(),
                appointment.getAppointmentSlot().getService().getName(),
                appointment.getAppointmentDate().format(DATE_FMT),
                appointment.getAppointmentTime(),
                appointment.getQueueNumber(),
                encodedQueue
        ));

        try {
            mailSender.send(message);
            log.info("Reminder sent to {} for appointment {}", email, appointment.getQueueNumber());
        } catch (Exception e) {
            log.warn("Failed to send email to {}: {}", email, e.getMessage());
        }
    }
}
