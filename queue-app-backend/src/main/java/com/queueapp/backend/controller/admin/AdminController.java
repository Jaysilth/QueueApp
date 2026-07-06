package com.queueapp.backend.controller.admin;

import com.queueapp.backend.dto.OperatingHoursDto;
import com.queueapp.backend.dto.ServiceDto;
import com.queueapp.backend.dto.UserDto;
import com.queueapp.backend.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/users")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createUser(userDto));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/users/staff")
    public ResponseEntity<List<UserDto>> getStaffUsers() {
        return ResponseEntity.ok(adminService.getUsersByRole("ROLE_STAFF"));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable Long id,
                                               @Valid @RequestBody UserDto userDto) {
        return ResponseEntity.ok(adminService.updateUser(id, userDto));
    }

    @PatchMapping("/users/{id}/toggle-active")
    public ResponseEntity<UserDto> toggleUserActive(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleUserActive(id));
    }

    @PostMapping("/services")
    public ResponseEntity<ServiceDto> createService(@Valid @RequestBody ServiceDto serviceDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createService(serviceDto));
    }

    @GetMapping("/services")
    public ResponseEntity<List<ServiceDto>> getAllServices() {
        return ResponseEntity.ok(adminService.getAllServices());
    }

    @PutMapping("/services/{id}")
    public ResponseEntity<ServiceDto> updateService(@PathVariable Long id,
                                                     @Valid @RequestBody ServiceDto serviceDto) {
        return ResponseEntity.ok(adminService.updateService(id, serviceDto));
    }

    @PatchMapping("/services/{id}/toggle-active")
    public ResponseEntity<ServiceDto> toggleServiceActive(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleServiceActive(id));
    }

    @PostMapping("/operating-hours")
    public ResponseEntity<OperatingHoursDto> setOperatingHours(
            @Valid @RequestBody OperatingHoursDto operatingHoursDto) {
        return ResponseEntity.ok(adminService.setOperatingHours(operatingHoursDto));
    }

    @GetMapping("/operating-hours")
    public ResponseEntity<List<OperatingHoursDto>> getOperatingHours() {
        return ResponseEntity.ok(adminService.getAllOperatingHours());
    }
}
