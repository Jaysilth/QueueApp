package com.queueapp.backend.service;

import com.queueapp.backend.dto.AppointmentDto;
import com.queueapp.backend.dto.StaffDashboardDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StaffService {

    private final QueueService queueService;

    public StaffService(QueueService queueService) {
        this.queueService = queueService;
    }

    public StaffDashboardDto getDashboard(LocalDate date) {
        List<AppointmentDto> appointments = queueService.getQueueByDate(date);

        long total = appointments.size();
        long waiting = appointments.stream().filter(a -> "WAITING".equals(a.getStatus())).count();
        long called = appointments.stream().filter(a -> "CALLED".equals(a.getStatus())).count();
        long completed = appointments.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count();
        long skipped = appointments.stream().filter(a -> "SKIPPED".equals(a.getStatus())).count();

        StaffDashboardDto dashboard = new StaffDashboardDto();
        dashboard.setDate(date);
        dashboard.setTotalAppointments(total);
        dashboard.setWaitingCount(waiting);
        dashboard.setCalledCount(called);
        dashboard.setCompletedCount(completed);
        dashboard.setSkippedCount(skipped);
        dashboard.setAppointments(appointments);

        return dashboard;
    }
}
