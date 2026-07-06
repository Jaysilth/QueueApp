package com.queueapp.backend.service;

import com.queueapp.backend.dto.AppointmentDto;
import com.queueapp.backend.dto.AppointmentRequest;
import com.queueapp.backend.entity.Appointment;
import com.queueapp.backend.entity.AppointmentSlot;
import com.queueapp.backend.entity.ServiceEntity;
import com.queueapp.backend.errorhandling.BadRequestException;
import com.queueapp.backend.errorhandling.ResourceNotFoundException;
import com.queueapp.backend.repository.AppointmentRepository;
import com.queueapp.backend.repository.AppointmentSlotRepository;
import com.queueapp.backend.repository.ServiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Transactional
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final AppointmentRepository appointmentRepository;
    private final AppointmentSlotRepository appointmentSlotRepository;
    private final ServiceRepository serviceRepository;
    private final QueueNotificationService queueNotificationService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              AppointmentSlotRepository appointmentSlotRepository,
                              ServiceRepository serviceRepository,
                              QueueNotificationService queueNotificationService) {
        this.appointmentRepository = appointmentRepository;
        this.appointmentSlotRepository = appointmentSlotRepository;
        this.serviceRepository = serviceRepository;
        this.queueNotificationService = queueNotificationService;
    }

    public AppointmentDto bookAppointment(AppointmentRequest request) {
        ServiceEntity service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service", request.getServiceId()));

        if (!service.getIsActive()) {
            throw new BadRequestException("Service is not available");
        }

        AppointmentSlot slot = appointmentSlotRepository
                .findByServiceIdAndSlotDate(service.getId(), request.getAppointmentDate())
                .stream()
                .filter(s -> s.getSlotTime().equals(request.getAppointmentTime()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Time slot not available"));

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
        appointment.setStatus("WAITING");
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setEstimatedWaitTime(estimatedWaitMinutes + " minutes");

        Appointment saved = appointmentRepository.save(appointment);

        log.info("Appointment booked: {} for service {} at {}",
                queueNumber, service.getName(), request.getAppointmentTime());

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

    private String generateQueueNumber(ServiceEntity service, AppointmentSlot slot) {
        long count = appointmentRepository.countByServiceIdAndDate(service.getId(), slot.getSlotDate());
        return String.format("%s #%03d", service.getName().replaceAll("\\s+", ""), count + 1);
    }

    private Integer getNextQueuePosition(AppointmentSlot slot) {
        return appointmentRepository.findMaxQueuePositionBySlotId(slot.getId())
                .map(max -> max + 1)
                .orElse(1);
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
