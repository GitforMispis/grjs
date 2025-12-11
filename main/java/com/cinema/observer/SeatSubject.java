package com.cinema.observer;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SeatSubject {
    private final List<SeatObserver> observers = new ArrayList<>();

    public void addObserver(SeatObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(SeatObserver observer) {
        observers.remove(observer);
    }

    public void setStatus(Long seatId, String status) {
        notifyObservers(seatId, status);
    }

    private void notifyObservers(Long seatId, String status) {
        for (SeatObserver observer : observers) {
            observer.update(seatId, status);
        }
    }
}