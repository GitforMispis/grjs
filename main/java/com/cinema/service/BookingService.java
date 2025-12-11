package com.cinema.service;

import com.cinema.model.dto.BookingRequestDTO;
import com.cinema.model.dto.BookingResponseDTO;
import com.cinema.model.entity.Booking;

import java.util.List;

public interface BookingService {
    BookingResponseDTO reserveSeat(BookingRequestDTO request);
    void confirmBooking(Long bookingId, String userPhone);
    void cancelBooking(Long bookingId);
    void releaseExpiredBookings();

    // Добавьте этот метод
    List<Booking> getActiveBookingsForSchedule(Long scheduleId);
}