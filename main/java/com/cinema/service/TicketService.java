package com.cinema.service;

import com.cinema.model.dto.TicketResponseDTO;
import com.cinema.model.entity.Ticket;

public interface TicketService {
    Ticket purchaseTicket(Long bookingId, String pricingStrategy);
    TicketResponseDTO getTicketByCode(String ticketCode);
    Ticket getTicketById(Long ticketId);
}
