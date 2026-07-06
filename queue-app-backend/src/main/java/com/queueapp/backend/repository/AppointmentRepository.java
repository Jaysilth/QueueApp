package com.queueapp.backend.repository;

import com.queueapp.backend.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("SELECT a FROM Appointment a JOIN FETCH a.appointmentSlot s JOIN FETCH s.service WHERE a.id = :id")
    Optional<Appointment> findByIdWithSlotAndService(@Param("id") Long id);

    @Query("SELECT a FROM Appointment a JOIN FETCH a.appointmentSlot s JOIN FETCH s.service WHERE a.queueNumber = :queueNumber")
    Optional<Appointment> findByQueueNumber(@Param("queueNumber") String queueNumber);

    @Query("SELECT a FROM Appointment a JOIN FETCH a.appointmentSlot s JOIN FETCH s.service WHERE a.appointmentDate = :date ORDER BY a.queuePosition")
    List<Appointment> findByAppointmentDateOrderByQueuePosition(@Param("date") LocalDate date);

    @Query("SELECT a FROM Appointment a JOIN FETCH a.appointmentSlot s JOIN FETCH s.service WHERE a.appointmentSlot.id = :slotId ORDER BY a.queuePosition")
    List<Appointment> findBySlotIdOrderByQueuePosition(@Param("slotId") Long slotId);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.appointmentSlot.id = :slotId AND a.status = 'WAITING'")
    long countWaitingBySlotId(@Param("slotId") Long slotId);

    @Query("SELECT MAX(a.queuePosition) FROM Appointment a WHERE a.appointmentSlot.id = :slotId")
    Optional<Integer> findMaxQueuePositionBySlotId(@Param("slotId") Long slotId);

    @Query("SELECT a FROM Appointment a WHERE a.appointmentSlot.id = :slotId AND a.status = 'WAITING' ORDER BY a.queuePosition")
    List<Appointment> findWaitingBySlotIdOrderByQueuePosition(@Param("slotId") Long slotId);

    @Query("SELECT a FROM Appointment a JOIN FETCH a.appointmentSlot s JOIN FETCH s.service WHERE a.appointmentDate = :date AND a.status = :status ORDER BY a.queuePosition")
    List<Appointment> findByDateAndStatus(@Param("date") LocalDate date, @Param("status") String status);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.appointmentSlot.id = :slotId AND a.appointmentDate = :date")
    long countBySlotIdAndDate(@Param("slotId") Long slotId, @Param("date") LocalDate date);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.appointmentSlot.service.id = :serviceId AND a.appointmentDate = :date")
    long countByServiceIdAndDate(@Param("serviceId") Long serviceId, @Param("date") LocalDate date);

    @Query("SELECT a FROM Appointment a JOIN FETCH a.appointmentSlot s JOIN FETCH s.service WHERE a.status = 'WAITING' AND a.reminderSent = false AND a.appointmentDate BETWEEN :from AND :to ORDER BY a.appointmentDate, a.appointmentTime")
    List<Appointment> findPendingReminders(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
