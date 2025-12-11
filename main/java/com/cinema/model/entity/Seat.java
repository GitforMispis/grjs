package com.cinema.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "seat",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"hall_id", "row_number", "seat_number"}
        ))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    private Hall hall;

    @Column(name = "row_number", nullable = false)
    private Integer rowNumber;

    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;

    @Column(name = "seat_type", length = 20)
    private String seatType = "STANDARD"; // STANDARD, VIP, COUPLE

    @Column(name = "status", length = 20)
    private String status = "AVAILABLE"; // AVAILABLE, RESERVED, SOLD

    @JsonIgnore
    @OneToOne(mappedBy = "seat", fetch = FetchType.LAZY)
    private Booking booking;
}