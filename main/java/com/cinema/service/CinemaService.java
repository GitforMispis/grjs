package com.cinema.service;

import com.cinema.model.dto.SeatDTO;
import com.cinema.model.entity.Cinema;
import com.cinema.model.entity.Hall;
import com.cinema.model.entity.Movie;
import com.cinema.model.entity.Schedule;

import java.time.LocalDateTime;
import java.util.List;

public interface CinemaService {
    List<Cinema> getAllCinemas();
    Cinema getCinemaById(Long id);
    Cinema createCinema(Cinema cinema);

    List<Hall> getHallsByCinema(Long cinemaId);
    Hall createHall(Hall hall);

    List<Movie> getAllMovies();
    Movie getMovieById(Long id);
    Movie createMovie(Movie movie);

    List<Schedule> getSchedulesByMovie(Long movieId);
    List<Schedule> getSchedulesByHall(Long hallId);
    List<Schedule> getSchedulesByDate(LocalDateTime date);
    Schedule createSchedule(Schedule schedule);

    List<SeatDTO> getSeatsByHall(Long hallId);
    SeatDTO getSeatStatus(Long seatId);
}