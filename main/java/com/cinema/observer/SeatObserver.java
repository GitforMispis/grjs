package com.cinema.observer;

public interface SeatObserver {
    void update(Long seatId, String status);
}