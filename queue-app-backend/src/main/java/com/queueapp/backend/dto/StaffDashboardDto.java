package com.queueapp.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StaffDashboardDto {
    private LocalDate date;
    private long totalAppointments;
    private long waitingCount;
    private long calledCount;
    private long completedCount;
    private long skippedCount;
    private List<AppointmentDto> appointments;
}
