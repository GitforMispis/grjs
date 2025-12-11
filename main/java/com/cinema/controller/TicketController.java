package com.cinema.controller;

import com.cinema.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@CrossOrigin("*")  // Добавьте эту строку
public class TicketController {

    private final TicketService ticketService;

    @PostMapping("/purchase/{bookingId}")
    public ResponseEntity<?> purchaseTicket(
            @PathVariable Long bookingId,
            @RequestParam(defaultValue = "standard") String pricingStrategy) {
        String strategyKey = pricingStrategy + "Pricing";
        return ResponseEntity.ok(ticketService.purchaseTicket(bookingId, strategyKey));
    }

    @GetMapping("/code/{ticketCode}")
    public ResponseEntity<?> getTicketByCode(@PathVariable String ticketCode) {
        return ResponseEntity.ok(ticketService.getTicketByCode(ticketCode));
    }

    @GetMapping("/{ticketId}")
    public ResponseEntity<?> getTicketById(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ticketService.getTicketById(ticketId));
    }
}