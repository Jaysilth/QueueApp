package com.queueapp.backend.service;

import com.queueapp.backend.dto.AppointmentRequest;
import com.queueapp.backend.entity.Appointment;
import com.queueapp.backend.entity.AppointmentSlot;
import com.queueapp.backend.entity.ServiceEntity;
import com.queueapp.backend.repository.AppointmentRepository;
import com.queueapp.backend.repository.AppointmentSlotRepository;
import com.queueapp.backend.repository.OperatingHoursRepository;
import com.queueapp.backend.repository.ServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private AppointmentSlotRepository appointmentSlotRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private OperatingHoursRepository operatingHoursRepository;

    @Mock
    private QueueNotificationService queueNotificationService;

    @Mock
    private ObjectProvider<JavaMailSender> mailSenderProvider;

    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        when(mailSenderProvider.getIfAvailable()).thenReturn(null);
        appointmentService = new AppointmentService(
                appointmentRepository, appointmentSlotRepository,
                serviceRepository, operatingHoursRepository,
                queueNotificationService, mailSenderProvider);
    }

    @Test
    void bookAppointment_WithValidRequest_ReturnsAppointmentDto() {
        ServiceEntity service = new ServiceEntity();
        service.setId(1L);
        service.setName("Test Service");
        service.setDurationMinutes(15);
        service.setMaxCapacity(10);
        service.setIsActive(true);

        AppointmentSlot slot = new AppointmentSlot();
        slot.setId(1L);
        slot.setService(service);
        slot.setSlotDate(LocalDate.now());
        slot.setSlotTime("09:00");
        slot.setMaxCapacity(10);
        slot.setCurrentCapacity(5);

        AppointmentRequest request = new AppointmentRequest();
        request.setServiceId(1L);
        request.setAppointmentDate(LocalDate.now());
        request.setAppointmentTime("09:00");
        request.setCustomerName("John Doe");

        when(serviceRepository.findById(1L)).thenReturn(Optional.of(service));
        when(appointmentSlotRepository.findByServiceIdAndSlotDate(1L, LocalDate.now()))
                .thenReturn(Collections.singletonList(slot));
        when(appointmentRepository.findMaxQueuePositionBySlotId(1L))
                .thenReturn(Optional.of(5));
        when(appointmentRepository.save(any())).thenAnswer(invocation -> {
            Appointment a = invocation.getArgument(0);
            a.setId(100L);
            return a;
        });

        var result = appointmentService.bookAppointment(request);

        assertNotNull(result);
        assertEquals("John Doe", result.getCustomerName());
        assertNotNull(result.getQueueNumber());
        verify(appointmentRepository).save(any());
    }
}
