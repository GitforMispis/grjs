package com.cinema.service.impl;

import com.cinema.model.dto.SeatDTO;
import com.cinema.model.entity.*;
import com.cinema.repository.*;
import com.cinema.service.CinemaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CinemaServiceImpl implements CinemaService {

    private final CinemaRepository cinemaRepository;
    private final HallRepository hallRepository;
    private final MovieRepository movieRepository;
    private final ScheduleRepository scheduleRepository;
    private final SeatRepository seatRepository;

    @Override
    public List<Cinema> getAllCinemas() {
        return cinemaRepository.findAll();
    }

    @Override
    public Cinema getCinemaById(Long id) {
        return cinemaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cinema not found with id: " + id));
    }

    @Override
    @Transactional
    public Cinema createCinema(Cinema cinema) {
        return cinemaRepository.save(cinema);
    }

    @Override
    public List<Hall> getHallsByCinema(Long cinemaId) {
        return hallRepository.findByCinemaId(cinemaId);
    }

    @Override
    @Transactional
    public Hall createHall(Hall hall) {
        Hall savedHall = hallRepository.save(hall);

        // Автоматическое создание мест для зала
        createSeatsForHall(savedHall);

        return savedHall;
    }

    private void createSeatsForHall(Hall hall) {
        List<Seat> seats = new ArrayList<>();

        for (int row = 1; row <= hall.getRowsCount(); row++) {
            for (int seatNum = 1; seatNum <= hall.getSeatsPerRow(); seatNum++) {
                Seat seat = new Seat();
                seat.setHall(hall);
                seat.setRowNumber(row);
                seat.setSeatNumber(seatNum);

                // Определяем тип места (VIP - первые 2 ряда)
                if (row <= 2) {
                    seat.setSeatType("VIP");
                } else {
                    seat.setSeatType("STANDARD");
                }

                seat.setStatus("AVAILABLE");
                seats.add(seat);
            }
        }

        seatRepository.saveAll(seats);
    }

    @Override
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    @Override
    public Movie getMovieById(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found with id: " + id));
    }

    @Override
    @Transactional
    public Movie createMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    @Override
    public List<Schedule> getSchedulesByMovie(Long movieId) {
        return scheduleRepository.findByMovieId(movieId);
    }

    @Override
    public List<Schedule> getSchedulesByHall(Long hallId) {
        return scheduleRepository.findByHallId(hallId);
    }

    @Override
    public List<Schedule> getSchedulesByDate(LocalDateTime date) {
        LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return scheduleRepository.findByStartTimeBetween(startOfDay, endOfDay);
    }

    @Override
    @Transactional
    public Schedule createSchedule(Schedule schedule) {
        // Проверяем, что время окончания = время начала + длительность фильма
        Movie movie = schedule.getMovie();
        LocalDateTime endTime = schedule.getStartTime().plusMinutes(movie.getDurationMinutes());
        schedule.setEndTime(endTime);

        return scheduleRepository.save(schedule);
    }

    @Override
    public List<SeatDTO> getSeatsByHall(Long hallId) {
        List<Seat> seats = seatRepository.findByHallId(hallId);
        return seats.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SeatDTO getSeatStatus(Long seatId) {
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found with id: " + seatId));
        return convertToDTO(seat);
    }

    private SeatDTO convertToDTO(Seat seat) {
        return SeatDTO.builder()
                .id(seat.getId())
                .rowNumber(seat.getRowNumber())
                .seatNumber(seat.getSeatNumber())
                .seatType(seat.getSeatType())
                .status(seat.getStatus())
                .hallId(seat.getHall().getId())
                .build();
    }
}