package com.cinema.controller;

import com.cinema.model.dto.SeatDTO;
import com.cinema.model.entity.Cinema;
import com.cinema.model.entity.Hall;
import com.cinema.model.entity.Movie;
import com.cinema.model.entity.Schedule;
import com.cinema.repository.ScheduleRepository;
import com.cinema.service.CinemaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cinemas")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CinemaController {

    private final CinemaService cinemaService;
    private final ScheduleRepository scheduleRepository;

    @GetMapping
    public ResponseEntity<List<Cinema>> getAllCinemas() {
        return ResponseEntity.ok(cinemaService.getAllCinemas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cinema> getCinemaById(@PathVariable Long id) {
        return ResponseEntity.ok(cinemaService.getCinemaById(id));
    }

    @PostMapping
    public ResponseEntity<Cinema> createCinema(@RequestBody Cinema cinema) {
        return ResponseEntity.ok(cinemaService.createCinema(cinema));
    }

    @GetMapping("/{cinemaId}/halls")
    public ResponseEntity<List<Hall>> getHallsByCinema(@PathVariable Long cinemaId) {
        return ResponseEntity.ok(cinemaService.getHallsByCinema(cinemaId));
    }

    @PostMapping("/{cinemaId}/halls")
    public ResponseEntity<Hall> createHall(@PathVariable Long cinemaId, @RequestBody Hall hall) {
        Cinema cinema = cinemaService.getCinemaById(cinemaId);
        hall.setCinema(cinema);
        return ResponseEntity.ok(cinemaService.createHall(hall));
    }

    @GetMapping("/movies")
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(cinemaService.getAllMovies());
    }

    @GetMapping("/movies/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(cinemaService.getMovieById(id));
    }

    @PostMapping("/movies")
    public ResponseEntity<Movie> createMovie(@RequestBody Movie movie) {
        return ResponseEntity.ok(cinemaService.createMovie(movie));
    }

    @GetMapping("/schedules/movie/{movieId}")
    public ResponseEntity<List<Schedule>> getSchedulesByMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(cinemaService.getSchedulesByMovie(movieId));
    }

    @GetMapping("/schedules/hall/{hallId}")
    public ResponseEntity<List<Schedule>> getSchedulesByHall(@PathVariable Long hallId) {
        return ResponseEntity.ok(cinemaService.getSchedulesByHall(hallId));
    }

    @GetMapping("/schedules/date")
    public ResponseEntity<List<Schedule>> getSchedulesByDate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        if (date == null) {
            date = LocalDateTime.now();
        }
        return ResponseEntity.ok(cinemaService.getSchedulesByDate(date));
    }

    @GetMapping("/schedules/{id}")
    public ResponseEntity<Map<String, Object>> getScheduleById(@PathVariable Long id) {
        return scheduleRepository.findById(id)
                .map(schedule -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", schedule.getId());
                    map.put("movieId", schedule.getMovie().getId());
                    map.put("movieTitle", schedule.getMovie().getTitle());
                    map.put("hallId", schedule.getHall().getId());
                    map.put("hallName", schedule.getHall().getHallName());
                    map.put("cinemaId", schedule.getHall().getCinema().getId());
                    map.put("cinemaName", schedule.getHall().getCinema().getName());
                    map.put("startTime", schedule.getStartTime().toString());
                    map.put("endTime", schedule.getEndTime().toString());
                    map.put("price", schedule.getPrice());
                    return map;
                })
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/schedules")
    public ResponseEntity<Schedule> createSchedule(@RequestBody Schedule schedule) {
        return ResponseEntity.ok(cinemaService.createSchedule(schedule));
    }

    @GetMapping("/halls/{hallId}/seats")
    public ResponseEntity<List<SeatDTO>> getSeatsByHall(@PathVariable Long hallId) {
        return ResponseEntity.ok(cinemaService.getSeatsByHall(hallId));
    }

    @GetMapping("/seats/{seatId}/status")
    public ResponseEntity<SeatDTO> getSeatStatus(@PathVariable Long seatId) {
        return ResponseEntity.ok(cinemaService.getSeatStatus(seatId));
    }

    /**
     * Получить все расписания в формате JSON (для фронтенда)
     */
    @GetMapping("/schedules/all")
    public ResponseEntity<List<Map<String, Object>>> getAllSchedulesWithDetails(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {

        if (date == null) {
            date = LocalDateTime.now();
        }

        List<Schedule> schedules = cinemaService.getSchedulesByDate(date);

        List<Map<String, Object>> result = schedules.stream()
                .map(schedule -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", schedule.getId());
                    map.put("movieId", schedule.getMovie().getId());
                    map.put("movieTitle", schedule.getMovie().getTitle());
                    map.put("hallId", schedule.getHall().getId());
                    map.put("hallName", schedule.getHall().getHallName());
                    map.put("cinemaId", schedule.getHall().getCinema().getId());
                    map.put("cinemaName", schedule.getHall().getCinema().getName());
                    map.put("startTime", schedule.getStartTime().toString());
                    map.put("endTime", schedule.getEndTime().toString());
                    map.put("price", schedule.getPrice());
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
}