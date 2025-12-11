package com.cinema.repository;

import com.cinema.model.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByScheduleIdAndSeatId(Long scheduleId, Long seatId);

    @Query("SELECT b FROM Booking b WHERE b.status = :status AND b.expiresAt < :now")
    List<Booking> findExpiredBookings(@Param("status") String status, @Param("now") LocalDateTime now);

    List<Booking> findByScheduleId(Long scheduleId);

    @Query("SELECT b FROM Booking b WHERE b.status = 'PENDING' AND b.expiresAt > :now AND b.schedule.id = :scheduleId")
    List<Booking> findActiveBookingsForSchedule(@Param("scheduleId") Long scheduleId, @Param("now") LocalDateTime now);
}
