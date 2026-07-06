package com.queueapp.backend.repository;

import com.queueapp.backend.entity.OperatingHours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface OperatingHoursRepository extends JpaRepository<OperatingHours, Long> {
    List<OperatingHours> findByIsOpenTrue();
    Optional<OperatingHours> findByDayOfWeek(DayOfWeek dayOfWeek);
}
