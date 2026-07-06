package com.queueapp.backend.repository;

import com.queueapp.backend.entity.AppointmentSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentSlotRepository extends JpaRepository<AppointmentSlot, Long> {

    @Query("SELECT a FROM AppointmentSlot a JOIN FETCH a.service WHERE a.id = :id")
    Optional<AppointmentSlot> findByIdWithService(@Param("id") Long id);

    @Query("SELECT a FROM AppointmentSlot a JOIN FETCH a.service WHERE a.slotDate = :date AND a.service.isActive = true ORDER BY a.slotTime")
    List<AppointmentSlot> findBySlotDateWithService(@Param("date") LocalDate date);

    @Query("SELECT a FROM AppointmentSlot a WHERE a.service.id = :serviceId AND a.slotDate = :date ORDER BY a.slotTime")
    List<AppointmentSlot> findByServiceIdAndSlotDate(@Param("serviceId") Long serviceId, @Param("date") LocalDate date);

    @Query("SELECT a FROM AppointmentSlot a WHERE a.service.id = :serviceId AND a.slotDate = :date AND a.currentCapacity < a.maxCapacity ORDER BY a.slotTime")
    List<AppointmentSlot> findAvailableSlots(@Param("serviceId") Long serviceId, @Param("date") LocalDate date);

    long countByServiceIdAndSlotDate(Long serviceId, LocalDate slotDate);
}
