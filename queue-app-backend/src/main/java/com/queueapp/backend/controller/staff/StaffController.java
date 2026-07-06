package com.queueapp.backend.controller.staff;

import com.queueapp.backend.dto.AppointmentDto;
import com.queueapp.backend.dto.StaffDashboardDto;
import com.queueapp.backend.service.QueueService;
import com.queueapp.backend.service.StaffService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/staff")
@PreAuthorize("hasAnyAuthority('ROLE_STAFF', 'ROLE_ADMIN')")
public class StaffController {

    private final QueueService queueService;
    private final StaffService staffService;

    public StaffController(QueueService queueService, StaffService staffService) {
        this.queueService = queueService;
        this.staffService = staffService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<StaffDashboardDto> getDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        return ResponseEntity.ok(staffService.getDashboard(targetDate));
    }

    @GetMapping("/queue")
    public ResponseEntity<?> getQueue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        return ResponseEntity.ok(queueService.getQueueByDate(targetDate));
    }

    @PostMapping("/queue/call/{appointmentId}")
    public ResponseEntity<AppointmentDto> callNext(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(queueService.callNext(appointmentId));
    }

    @PostMapping("/queue/complete/{appointmentId}")
    public ResponseEntity<AppointmentDto> completeAppointment(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(queueService.completeAppointment(appointmentId));
    }

    @PostMapping("/queue/skip/{appointmentId}")
    public ResponseEntity<AppointmentDto> skipAppointment(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(queueService.skipAppointment(appointmentId));
    }
}
