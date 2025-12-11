package com.cinema.service.impl;

import com.cinema.model.dto.BookingRequestDTO;
import com.cinema.model.dto.BookingResponseDTO;
import com.cinema.model.entity.*;
import com.cinema.observer.SeatSubject;
import com.cinema.repository.BookingRepository;
import com.cinema.repository.ScheduleRepository;
import com.cinema.repository.SeatRepository;
import com.cinema.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final ScheduleRepository scheduleRepository;
    private final SeatSubject seatSubject;

    @Override
    @Transactional
    public BookingResponseDTO reserveSeat(BookingRequestDTO request) {
        // Проверка существования места
        Seat seat = seatRepository.findById(request.getSeatId())
                .orElseThrow(() -> new RuntimeException("Seat not found with id: " + request.getSeatId()));

        // Проверка существования сеанса
        Schedule schedule = scheduleRepository.findById(request.getScheduleId())
                .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + request.getScheduleId()));

        // Проверка доступности места
        if (!"AVAILABLE".equals(seat.getStatus())) {
            throw new RuntimeException("Seat is not available. Current status: " + seat.getStatus());
        }

        // Проверка на дублирование брони
        Optional<Booking> existingBooking = bookingRepository
                .findByScheduleIdAndSeatId(request.getScheduleId(), request.getSeatId());

        if (existingBooking.isPresent()) {
            Booking booking = existingBooking.get();
            if ("PENDING".equals(booking.getStatus()) &&
                    booking.getExpiresAt().isAfter(LocalDateTime.now())) {
                throw new RuntimeException("Seat is already reserved by another user");
            }
        }

        // Создание бронирования
        Booking booking = new Booking();
        booking.setSchedule(schedule);
        booking.setSeat(seat);
        booking.setStatus("PENDING");
        booking.setUserPhone(request.getUserPhone());
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(15)); // 15 минут на оплату

        Booking savedBooking = bookingRepository.save(booking);

        // Обновление статуса места
        seat.setStatus("RESERVED");
        seatRepository.save(seat);

        // Уведомление наблюдателей
        seatSubject.setStatus(seat.getId(), "RESERVED");

        return BookingResponseDTO.builder()
                .bookingId(savedBooking.getId())
                .scheduleId(schedule.getId())
                .seatId(seat.getId())
                .status(savedBooking.getStatus())
                .expiresAt(savedBooking.getExpiresAt())
                .bookingTime(savedBooking.getBookingTime())
                .build();
    }

    @Override
    @Transactional
    public void confirmBooking(Long bookingId, String userPhone) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));

        if (!"PENDING".equals(booking.getStatus())) {
            throw new RuntimeException("Invalid booking status: " + booking.getStatus());
        }

        if (booking.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Booking has expired");
        }

        booking.setStatus("CONFIRMED");
        booking.setUserPhone(userPhone);
        bookingRepository.save(booking);

        // Обновление статуса места
        Seat seat = booking.getSeat();
        seat.setStatus("SOLD");
        seatRepository.save(seat);

        // Уведомление наблюдателей
        seatSubject.setStatus(seat.getId(), "SOLD");
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));

        if (!"PENDING".equals(booking.getStatus())) {
            throw new RuntimeException("Only PENDING bookings can be cancelled");
        }

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        // Освобождение места
        Seat seat = booking.getSeat();
        seat.setStatus("AVAILABLE");
        seatRepository.save(seat);

        // Уведомление наблюдателей
        seatSubject.setStatus(seat.getId(), "AVAILABLE");
    }

    @Override
    @Scheduled(fixedRate = 60000) // Каждую минуту
    @Transactional
    public void releaseExpiredBookings() {
        LocalDateTime now = LocalDateTime.now();
        List<Booking> expiredBookings = bookingRepository
                .findExpiredBookings("PENDING", now);

        for (Booking booking : expiredBookings) {
            booking.setStatus("EXPIRED");
            bookingRepository.save(booking);

            // Освобождение места
            Seat seat = booking.getSeat();
            seat.setStatus("AVAILABLE");
            seatRepository.save(seat);

            // Уведомление наблюдателей
            seatSubject.setStatus(seat.getId(), "AVAILABLE");

            System.out.println("Released expired booking: " + booking.getId());
        }
    }

    @Override
    public List<Booking> getActiveBookingsForSchedule(Long scheduleId) {
        LocalDateTime now = LocalDateTime.now();
        // Используем существующий метод из репозитория
        return bookingRepository.findByScheduleId(scheduleId).stream()
                .filter(booking -> "PENDING".equals(booking.getStatus()) &&
                        booking.getExpiresAt().isAfter(now)).toList();
    }
}