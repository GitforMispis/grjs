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
public class BookingResponseDTO {
    private Long bookingId;
    private Long scheduleId;
    private Long seatId;
    private String status;
    private LocalDateTime expiresAt;
    private LocalDateTime bookingTime;
}
