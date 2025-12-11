package com.cinema.controller;

import com.cinema.model.entity.Booking;
import com.cinema.model.entity.Ticket;
import com.cinema.repository.BookingRepository;
import com.cinema.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin("*")
public class PaymentController {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;

    /**
     * Создать платеж для бронирования
     */
    @PostMapping("/create/{bookingId}")
    public ResponseEntity<?> createPayment(@PathVariable Long bookingId) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);

        if (bookingOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Бронирование не найдено"
            ));
        }

        Booking booking = bookingOpt.get();

        // Проверяем статус бронирования
        if (!"PENDING".equals(booking.getStatus())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Бронирование не доступно для оплаты. Статус: " + booking.getStatus()
            ));
        }

        // Проверяем, не истекло ли время брони
        if (booking.getExpiresAt().isBefore(LocalDateTime.now())) {
            booking.setStatus("EXPIRED");
            bookingRepository.save(booking);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Время бронирования истекло"
            ));
        }

        // Создаем информацию о платеже
        Map<String, Object> paymentInfo = new HashMap<>();
        paymentInfo.put("paymentId", "PAY-" + System.currentTimeMillis());
        paymentInfo.put("bookingId", bookingId);
        paymentInfo.put("amount", booking.getSchedule().getPrice());
        paymentInfo.put("currency", "RUB");
        paymentInfo.put("description", "Оплата билета: " + booking.getSchedule().getMovie().getTitle());
        paymentInfo.put("expiresAt", booking.getExpiresAt());
        paymentInfo.put("createdAt", LocalDateTime.now());

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Платеж создан",
                "payment", paymentInfo
        ));
    }

    /**
     * Подтвердить оплату
     */
    @PostMapping("/confirm/{paymentId}")
    public ResponseEntity<?> confirmPayment(
            @PathVariable String paymentId,
            @RequestParam String bookingId,
            @RequestParam(required = false) String paymentMethod) {

        Long bookingIdLong = Long.parseLong(bookingId);
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingIdLong);

        if (bookingOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Бронирование не найдено"
            ));
        }

        Booking booking = bookingOpt.get();

        // Проверяем статус
        if (!"PENDING".equals(booking.getStatus())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Некорректный статус бронирования: " + booking.getStatus()
            ));
        }

        // Проверяем время
        if (booking.getExpiresAt().isBefore(LocalDateTime.now())) {
            booking.setStatus("EXPIRED");
            bookingRepository.save(booking);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Время бронирования истекло"
            ));
        }

        // Создаем билет
        Ticket ticket = new Ticket();
        ticket.setBooking(booking);
        ticket.setFinalPrice(booking.getSchedule().getPrice());
        ticket = ticketRepository.save(ticket);

        // Обновляем статус бронирования
        booking.setStatus("CONFIRMED");
        bookingRepository.save(booking);

        // Обновляем статус места
        booking.getSeat().setStatus("SOLD");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Оплата подтверждена");
        response.put("ticket", Map.of(
                "id", ticket.getId(),
                "code", ticket.getTicketCode(),
                "movie", booking.getSchedule().getMovie().getTitle(),
                "cinema", booking.getSchedule().getHall().getCinema().getName(),
                "hall", booking.getSchedule().getHall().getHallName(),
                "row", booking.getSeat().getRowNumber(),
                "seat", booking.getSeat().getSeatNumber(),
                "time", booking.getSchedule().getStartTime(),
                "price", ticket.getFinalPrice()
        ));

        return ResponseEntity.ok(response);
    }

    /**
     * Получить информацию о платеже
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<?> getPaymentInfo(@PathVariable String paymentId) {
        // В реальном приложении здесь был бы запрос к платежной системе
        return ResponseEntity.ok(Map.of(
                "success", true,
                "paymentId", paymentId,
                "status", "PENDING",
                "createdAt", LocalDateTime.now().minusMinutes(5)
        ));
    }
}