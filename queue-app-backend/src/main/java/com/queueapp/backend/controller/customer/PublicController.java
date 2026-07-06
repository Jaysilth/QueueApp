package com.queueapp.backend.controller.customer;

import com.queueapp.backend.dto.AppointmentDto;
import com.queueapp.backend.dto.AppointmentRequest;
import com.queueapp.backend.dto.ServiceDto;
import com.queueapp.backend.service.AdminService;
import com.queueapp.backend.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class PublicController {

    private final AdminService adminService;
    private final AppointmentService appointmentService;

    public PublicController(AdminService adminService, AppointmentService appointmentService) {
        this.adminService = adminService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/services")
    public ResponseEntity<List<ServiceDto>> getActiveServices() {
        return ResponseEntity.ok(adminService.getActiveServices());
    }

    @PostMapping("/appointments/booking")
    public ResponseEntity<AppointmentDto> bookAppointment(
            @Valid @RequestBody AppointmentRequest request) {
        AppointmentDto appointment = appointmentService.bookAppointment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
    }

    @GetMapping("/appointments/{queueNumber}")
    public ResponseEntity<AppointmentDto> getAppointment(
            @PathVariable String queueNumber) {
        return ResponseEntity.ok(appointmentService.getAppointment(queueNumber));
    }
}
