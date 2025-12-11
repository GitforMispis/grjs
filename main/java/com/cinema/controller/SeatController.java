package com.cinema.controller;

import com.cinema.model.dto.SeatDTO;
import com.cinema.model.entity.Hall;
import com.cinema.model.entity.Seat;
import com.cinema.repository.HallRepository;
import com.cinema.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
@CrossOrigin("*")
public class SeatController {

    private final SeatRepository seatRepository;
    private final HallRepository hallRepository;

    @PostMapping
    public ResponseEntity<SeatDTO> createSeat(@Valid @RequestBody CreateSeatRequest request) {
        Hall hall = hallRepository.findById(request.getHallId())
                .orElseThrow(() -> new RuntimeException("Hall not found with id: " + request.getHallId()));

        // Проверяем, не существует ли уже такого места
        boolean seatExists = seatRepository.findByHallId(request.getHallId()).stream()
                .anyMatch(s -> s.getRowNumber().equals(request.getRowNumber())
                        && s.getSeatNumber().equals(request.getSeatNumber()));

        if (seatExists) {
            throw new RuntimeException("Seat already exists at row " + request.getRowNumber()
                    + ", seat " + request.getSeatNumber());
        }

        Seat seat = new Seat();
        seat.setHall(hall);
        seat.setRowNumber(request.getRowNumber());
        seat.setSeatNumber(request.getSeatNumber());
        seat.setSeatType(request.getSeatType() != null ? request.getSeatType() : "STANDARD");
        seat.setStatus("AVAILABLE");

        Seat savedSeat = seatRepository.save(seat);

        SeatDTO dto = SeatDTO.builder()
                .id(savedSeat.getId())
                .rowNumber(savedSeat.getRowNumber())
                .seatNumber(savedSeat.getSeatNumber())
                .seatType(savedSeat.getSeatType())
                .status(savedSeat.getStatus())
                .hallId(savedSeat.getHall().getId())
                .build();

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/hall/{hallId}")
    public ResponseEntity<?> getSeatsByHall(@PathVariable Long hallId) {
        return ResponseEntity.ok(seatRepository.findByHallId(hallId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSeatById(@PathVariable Long id) {
        return ResponseEntity.ok(seatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Seat not found with id: " + id)));
    }

    /**
     * Обновить статус места
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateSeatStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        String newStatus = request.get("status");
        if (newStatus != null && (newStatus.equals("AVAILABLE") || newStatus.equals("RESERVED") || newStatus.equals("SOLD"))) {
            seat.setStatus(newStatus);
            seatRepository.save(seat);
            return ResponseEntity.ok(Map.of("success", true, "message", "Status updated"));
        }

        return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid status"));
    }
}

// DTO для создания места
class CreateSeatRequest {
    private Long hallId;
    private Integer rowNumber;
    private Integer seatNumber;
    private String seatType;

    // геттеры и сеттеры
    public Long getHallId() { return hallId; }
    public void setHallId(Long hallId) { this.hallId = hallId; }

    public Integer getRowNumber() { return rowNumber; }
    public void setRowNumber(Integer rowNumber) { this.rowNumber = rowNumber; }

    public Integer getSeatNumber() { return seatNumber; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }

    public String getSeatType() { return seatType; }
    public void setSeatType(String seatType) { this.seatType = seatType; }
}