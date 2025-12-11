package com.cinema.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponseDTO {
    private Long ticketId;
    private String ticketCode;
    private String movieTitle;
    private String cinemaName;
    private String hallName;
    private Integer rowNumber;
    private Integer seatNumber;
    private LocalDateTime startTime;
    private Double price;
    private LocalDateTime purchaseTime;
}
