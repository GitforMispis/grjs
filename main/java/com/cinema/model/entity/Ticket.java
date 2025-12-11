package com.cinema.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ticket")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "ticket_code", unique = true, nullable = false, length = 50)
    private String ticketCode;

    @Column(name = "purchase_time")
    private LocalDateTime purchaseTime;

    @Column(name = "final_price", nullable = false)
    private Double finalPrice;

    @PrePersist
    public void prePersist() {
        if (ticketCode == null) {
            ticketCode = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        if (purchaseTime == null) {
            purchaseTime = LocalDateTime.now();
        }
    }
}