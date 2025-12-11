package com.cinema.factory;

import com.cinema.model.entity.Booking;
import com.cinema.model.entity.Ticket;
import org.springframework.stereotype.Component;

@Component
public class TicketFactory {

    public Ticket createTicket(Booking booking, double finalPrice) {
        Ticket ticket = new Ticket();
        ticket.setBooking(booking);
        ticket.setFinalPrice(finalPrice);
        return ticket;
    }
}