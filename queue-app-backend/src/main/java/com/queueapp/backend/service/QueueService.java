package com.queueapp.backend.service;

import com.queueapp.backend.dto.AppointmentDto;
import com.queueapp.backend.dto.websocket.QueueUpdate;
import com.queueapp.backend.entity.Appointment;
import com.queueapp.backend.errorhandling.BadRequestException;
import com.queueapp.backend.errorhandling.ResourceNotFoundException;
import com.queueapp.backend.repository.AppointmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class QueueService {

    private static final Logger log = LoggerFactory.getLogger(QueueService.class);

    private final AppointmentRepository appointmentRepository;
    private final QueueNotificationService notificationService;

    public QueueService(AppointmentRepository appointmentRepository,
                        QueueNotificationService notificationService) {
        this.appointmentRepository = appointmentRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<AppointmentDto> getTodayQueue() {
        return appointmentRepository.findByAppointmentDateOrderByQueuePosition(LocalDate.now())
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AppointmentDto> getQueueByDate(LocalDate date) {
        return appointmentRepository.findByAppointmentDateOrderByQueuePosition(date)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public AppointmentDto callNext(Long appointmentId) {
        Appointment appointment = appointmentRepository.findByIdWithSlotAndService(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", appointmentId));

        if (!"WAITING".equals(appointment.getStatus())) {
            throw new BadRequestException("Appointment is not in waiting status");
        }

        appointment.setStatus("CALLED");
        appointmentRepository.save(appointment);

        log.info("Called appointment: {}", appointment.getQueueNumber());

        notificationService.notifyQueueUpdate(new QueueUpdate(
                "STATUS_UPDATE", appointment.getQueueNumber(),
                appointment.getQueuePosition(), appointment.getCustomerName(),
                "CALLED", "Your appointment is being called", null));

        return toDto(appointment);
    }

    public AppointmentDto completeAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findByIdWithSlotAndService(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", appointmentId));

        if (!"CALLED".equals(appointment.getStatus())) {
            throw new BadRequestException("Only called appointments can be completed");
        }

        appointment.setStatus("COMPLETED");
        appointment.setCompletedAt(LocalDateTime.now());
        appointmentRepository.save(appointment);

        log.info("Completed appointment: {}", appointment.getQueueNumber());

        notificationService.notifyQueueUpdate(new QueueUpdate(
                "STATUS_UPDATE", appointment.getQueueNumber(),
                null, appointment.getCustomerName(),
                "COMPLETED", "Appointment completed", null));

        recalculatePositions(appointment.getAppointmentSlot().getId());

        return toDto(appointment);
    }

    public AppointmentDto skipAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findByIdWithSlotAndService(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", appointmentId));

        if (!"WAITING".equals(appointment.getStatus())) {
            throw new BadRequestException("Only waiting appointments can be skipped");
        }

        appointment.setStatus("SKIPPED");
        appointmentRepository.save(appointment);

        log.info("Skipped appointment: {}", appointment.getQueueNumber());

        notificationService.notifyQueueUpdate(new QueueUpdate(
                "STATUS_UPDATE", appointment.getQueueNumber(),
                null, appointment.getCustomerName(),
                "SKIPPED", "Appointment skipped", null));

        recalculatePositions(appointment.getAppointmentSlot().getId());

        return toDto(appointment);
    }

    private void recalculatePositions(Long slotId) {
        List<Appointment> waitingList = appointmentRepository
                .findWaitingBySlotIdOrderByQueuePosition(slotId);

        for (int i = 0; i < waitingList.size(); i++) {
            Appointment app = waitingList.get(i);
            int newPosition = i + 1;
            if (!app.getQueuePosition().equals(newPosition)) {
                app.setQueuePosition(newPosition);
                appointmentRepository.save(app);

                notificationService.notifyPersonalUpdate(app.getQueueNumber(),
                        new QueueUpdate("POSITION_UPDATE", app.getQueueNumber(),
                                newPosition, app.getCustomerName(),
                                "RECALCULATED", "Your queue position has been updated", null));
            }
        }
    }

    private AppointmentDto toDto(Appointment appointment) {
        AppointmentDto dto = new AppointmentDto();
        dto.setId(appointment.getId());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setAppointmentTime(appointment.getAppointmentTime());
        dto.setServiceId(appointment.getAppointmentSlot().getService().getId());
        dto.setServiceName(appointment.getAppointmentSlot().getService().getName());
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
