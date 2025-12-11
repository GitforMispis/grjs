package com.cinema.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequestDTO {
    @NotNull(message = "Schedule ID is required")
    private Long scheduleId;

    @NotNull(message = "Seat ID is required")
    private Long seatId;

    private String userPhone;
}
