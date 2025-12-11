package com.cinema.service.impl;

import com.cinema.factory.TicketFactory;
import com.cinema.model.dto.TicketResponseDTO;
import com.cinema.model.entity.Booking;
import com.cinema.model.entity.Schedule;
import com.cinema.model.entity.Ticket;
import com.cinema.repository.BookingRepository;
import com.cinema.repository.TicketRepository;
import com.cinema.service.TicketService;
import com.cinema.strategy.PricingStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final BookingRepository bookingRepository;
    private final TicketFactory ticketFactory;
    private final Map<String, PricingStrategy> pricingStrategies;

    @Override
    @Transactional
    public Ticket purchaseTicket(Long bookingId, String pricingStrategy) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));

        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new RuntimeException("Booking must be confirmed before purchasing ticket");
        }

        // Получаем стратегию ценообразования
        PricingStrategy strategy = pricingStrategies.get(pricingStrategy);
        if (strategy == null) {
            strategy = pricingStrategies.get("standardPricing");
        }

        // Рассчитываем цену с учетом стратегии
        double basePrice = booking.getSchedule().getPrice();
        double finalPrice = strategy.calculatePrice(basePrice);

        // Создаем билет через фабрику
        Ticket ticket = ticketFactory.createTicket(booking, finalPrice);

        return ticketRepository.save(ticket);
    }

    @Override
    public TicketResponseDTO getTicketByCode(String ticketCode) {
        Ticket ticket = ticketRepository.findByTicketCode(ticketCode)
                .orElseThrow(() -> new RuntimeException("Ticket not found with code: " + ticketCode));

        return convertToDTO(ticket);
    }

    @Override
    public Ticket getTicketById(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
    }

    private TicketResponseDTO convertToDTO(Ticket ticket) {
        Booking booking = ticket.getBooking();
        Schedule schedule = booking.getSchedule();

        return TicketResponseDTO.builder()
                .ticketId(ticket.getId())
                .ticketCode(ticket.getTicketCode())
                .movieTitle(schedule.getMovie().getTitle())
                .cinemaName(schedule.getHall().getCinema().getName())
                .hallName(schedule.getHall().getHallName())
                .rowNumber(booking.getSeat().getRowNumber())
                .seatNumber(booking.getSeat().getSeatNumber())
                .startTime(schedule.getStartTime())
                .price(ticket.getFinalPrice())
                .purchaseTime(ticket.getPurchaseTime())
                .build();
    }
}
