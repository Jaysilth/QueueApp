package com.queueapp.backend.service;

import com.queueapp.backend.dto.AppointmentDto;
import com.queueapp.backend.dto.AppointmentRequest;
import com.queueapp.backend.entity.Appointment;
import com.queueapp.backend.entity.AppointmentSlot;
import com.queueapp.backend.entity.OperatingHours;
import com.queueapp.backend.entity.ServiceEntity;
import com.queueapp.backend.errorhandling.BadRequestException;
import com.queueapp.backend.errorhandling.ResourceNotFoundException;
import com.queueapp.backend.repository.AppointmentRepository;
import com.queueapp.backend.repository.AppointmentSlotRepository;
import com.queueapp.backend.repository.OperatingHoursRepository;
import com.queueapp.backend.repository.ServiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");

    private final AppointmentRepository appointmentRepository;
    private final AppointmentSlotRepository appointmentSlotRepository;
    private final ServiceRepository serviceRepository;
    private final OperatingHoursRepository operatingHoursRepository;
    private final QueueNotificationService queueNotificationService;
    private final JavaMailSender mailSender;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              AppointmentSlotRepository appointmentSlotRepository,
                              ServiceRepository serviceRepository,
                              OperatingHoursRepository operatingHoursRepository,
                              QueueNotificationService queueNotificationService,
                              ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.appointmentRepository = appointmentRepository;
        this.appointmentSlotRepository = appointmentSlotRepository;
        this.serviceRepository = serviceRepository;
        this.operatingHoursRepository = operatingHoursRepository;
        this.queueNotificationService = queueNotificationService;
        this.mailSender = mailSenderProvider.getIfAvailable();
    }

    public AppointmentDto bookAppointment(AppointmentRequest request) {
        ServiceEntity service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service", request.getServiceId()));

        if (!service.getIsActive()) {
            throw new BadRequestException("Service is not available");
        }

        ensureSlotsExist(service, request.getAppointmentDate());

        AppointmentSlot slot = appointmentSlotRepository
                .findByServiceIdAndSlotDate(service.getId(), request.getAppointmentDate())
                .stream()
                .filter(s -> s.getSlotTime().equals(request.getAppointmentTime()))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Time slot not available for the selected time"));

        if (slot.getCurrentCapacity() >= slot.getMaxCapacity()) {
            throw new BadRequestException("Time slot is fully booked");
        }

        String queueNumber = generateQueueNumber(service, slot);
        Integer queuePosition = getNextQueuePosition(slot);
        int estimatedWaitMinutes = queuePosition * service.getDurationMinutes();

        slot.setCurrentCapacity(slot.getCurrentCapacity() + 1);
        appointmentSlotRepository.save(slot);

        Appointment appointment = new Appointment();
        appointment.setAppointmentSlot(slot);
        appointment.setQueueNumber(queueNumber);
        appointment.setQueuePosition(queuePosition);
        appointment.setCustomerName(request.getCustomerName());
        appointment.setPhoneNumber(request.getPhoneNumber());
        appointment.setEmail(request.getEmail());
        appointment.setReminderSent(false);
        appointment.setStatus("WAITING");
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setEstimatedWaitTime(estimatedWaitMinutes + " minutes");

        Appointment saved = appointmentRepository.save(appointment);

        log.info("Appointment booked: {} for service {} at {}",
                queueNumber, service.getName(), request.getAppointmentTime());

        sendBookingConfirmation(saved, service);

        return toDto(saved, service);
    }

    public AppointmentDto getAppointment(String queueNumber) {
        Appointment appointment = appointmentRepository.findByQueueNumber(queueNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "queueNumber", queueNumber));
        return toDto(appointment, appointment.getAppointmentSlot().getService());
    }

    public AppointmentDto getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findByIdWithSlotAndService(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
        return toDto(appointment, appointment.getAppointmentSlot().getService());
    }

    private void ensureSlotsExist(ServiceEntity service, LocalDate date) {
        List<AppointmentSlot> existing = appointmentSlotRepository.findByServiceIdAndSlotDate(service.getId(), date);
        if (!existing.isEmpty()) return;

        DayOfWeek dayOfWeek = date.getDayOfWeek();
        OperatingHours hours = operatingHoursRepository.findByDayOfWeek(dayOfWeek)
                .orElseThrow(() -> new BadRequestException("No operating hours configured for " + dayOfWeek));

        if (!hours.isOpen()) {
            throw new BadRequestException("We are closed on " + dayOfWeek.toString().charAt(0) + dayOfWeek.toString().substring(1).toLowerCase() + "s");
        }

        LocalTime opening = hours.getOpeningTime();
        LocalTime closing = hours.getClosingTime();
        int slotDuration = hours.getSlotDurationMinutes() != null ? hours.getSlotDurationMinutes() : 30;
        int maxCapacity = service.getMaxCapacity() != null ? service.getMaxCapacity() : 10;

        LocalTime time = opening;
        while (time.isBefore(closing)) {
            AppointmentSlot slot = new AppointmentSlot();
            slot.setService(service);
            slot.setSlotDate(date);
            slot.setSlotTime(time.format(TIME_FORMATTER));
            slot.setMaxCapacity(maxCapacity);
            slot.setCurrentCapacity(0);
            appointmentSlotRepository.save(slot);
            time = time.plusMinutes(slotDuration);
        }

        log.info("Generated {} slots for service '{}' on {}", (closing.getHour() - opening.getHour()) * 60 / slotDuration, service.getName(), date);
    }

    private String generateQueueNumber(ServiceEntity service, AppointmentSlot slot) {
        long count = appointmentRepository.countByServiceIdAndDate(service.getId(), slot.getSlotDate());
        String datePart = slot.getSlotDate().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("%s-%s-%03d", service.getName().replaceAll("\\s+", ""), datePart, count + 1);
    }

    private Integer getNextQueuePosition(AppointmentSlot slot) {
        return appointmentRepository.findMaxQueuePositionBySlotId(slot.getId())
                .map(max -> max + 1)
                .orElse(1);
    }

    private void sendBookingConfirmation(Appointment appointment, ServiceEntity service) {
        String email = appointment.getEmail();
        if (email == null || email.isBlank() || mailSender == null) return;

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Booking Confirmation - QueueApp");
            message.setText(String.format(
                    "Dear %s,\n\nYour appointment has been booked successfully!\n\n" +
                    "Service: %s\nDate: %s\nTime: %s\nQueue Number: %s\nQueue Position: %d\nEstimated Wait: %s\n\n" +
                    "Track your queue in real-time:\nhttp://localhost:3000/queue/%s\n\nThank you,\nQueueApp Team",
                    appointment.getCustomerName(),
                    service.getName(),
                    appointment.getAppointmentDate().format(DATE_FMT),
                    appointment.getAppointmentTime(),
                    appointment.getQueueNumber(),
                    appointment.getQueuePosition(),
                    appointment.getEstimatedWaitTime(),
                    java.net.URLEncoder.encode(appointment.getQueueNumber(), java.nio.charset.StandardCharsets.UTF_8)
            ));
            mailSender.send(message);
            log.info("Confirmation sent to {} for appointment {}", email, appointment.getQueueNumber());
        } catch (Exception e) {
            log.warn("Failed to send confirmation to {}: {}", email, e.getMessage());
        }
    }

    private AppointmentDto toDto(Appointment appointment, ServiceEntity service) {
        AppointmentDto dto = new AppointmentDto();
        dto.setId(appointment.getId());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setAppointmentTime(appointment.getAppointmentTime());
        dto.setServiceId(service.getId());
        dto.setServiceName(service.getName());
        dto.setCustomerName(appointment.getCustomerName());
        dto.setPhoneNumber(appointment.getPhoneNumber());
        dto.setEmail(appointment.getEmail());
        dto.setQueueNumber(appointment.getQueueNumber());
        dto.setQueuePosition(appointment.getQueuePosition());
        dto.setEstimatedWaitTime(appointment.getEstimatedWaitTime());
        dto.setStatus(appointment.getStatus());
        dto.setCreatedAt(appointment.getCreatedAt());
        dto.setCompletedAt(appointment.getCompletedAt());
        return dto;
    }
}
