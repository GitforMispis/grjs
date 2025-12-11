package com.cinema.controller;

import com.cinema.model.dto.BookingRequestDTO;
import com.cinema.model.dto.BookingResponseDTO;
import com.cinema.repository.BookingRepository;
import com.cinema.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@CrossOrigin("*")
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository; // Добавьте эту строку

    @PostMapping("/reserve")
    public ResponseEntity<?> reserveSeat(@Valid @RequestBody BookingRequestDTO request) {
        BookingResponseDTO response = bookingService.reserveSeat(request);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("success", true);
        responseBody.put("message", "Seat reserved successfully");
        responseBody.put("data", response);
        responseBody.put("expiresIn", "15 minutes");

        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/{bookingId}/confirm")
    public ResponseEntity<?> confirmBooking(
            @PathVariable Long bookingId,
            @RequestParam String userPhone) {
        bookingService.confirmBooking(bookingId, userPhone);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("success", true);
        responseBody.put("message", "Booking confirmed successfully");
        responseBody.put("bookingId", bookingId);

        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long bookingId) {
        bookingService.cancelBooking(bookingId);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("success", true);
        responseBody.put("message", "Booking cancelled successfully");

        return ResponseEntity.ok(responseBody);
    }

    @GetMapping("/release-expired")
    public ResponseEntity<?> releaseExpiredBookings() {
        bookingService.releaseExpiredBookings();

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("success", true);
        responseBody.put("message", "Expired bookings released");

        return ResponseEntity.ok(responseBody);
    }

    /**
     * Получить информацию о бронировании
     */
    @GetMapping("/{bookingId}")
    public ResponseEntity<?> getBooking(@PathVariable Long bookingId) {
        return bookingRepository.findById(bookingId)
                .map(booking -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("id", booking.getId());
                    response.put("scheduleId", booking.getSchedule().getId());
                    response.put("seatId", booking.getSeat().getId());
                    response.put("userPhone", booking.getUserPhone());
                    response.put("status", booking.getStatus());
                    response.put("bookingTime", booking.getBookingTime());
                    response.put("expiresAt", booking.getExpiresAt());
                    response.put("movieTitle", booking.getSchedule().getMovie().getTitle());
                    response.put("cinemaName", booking.getSchedule().getHall().getCinema().getName());
                    response.put("hallName", booking.getSchedule().getHall().getHallName());
                    response.put("rowNumber", booking.getSeat().getRowNumber());
                    response.put("seatNumber", booking.getSeat().getSeatNumber());
                    response.put("price", booking.getSchedule().getPrice());
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}