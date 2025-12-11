package com.cinema.observer;

import org.springframework.stereotype.Component;

@Component
public class SeatStatusObserver implements SeatObserver {
    @Override
    public void update(Long seatId, String status) {
        // Здесь можно реализовать уведомление через WebSocket
        // для обновления интерфейса в реальном времени
        System.out.println("Seat " + seatId + " changed status to: " + status);

        // Пример отправки через WebSocket
        // webSocketService.sendSeatUpdate(seatId, status);
    }
}