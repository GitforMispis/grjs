package com.cinema.controller;

import com.cinema.model.entity.Schedule;
import com.cinema.repository.CinemaRepository;
import com.cinema.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cinemas")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CinemaScheduleController {

    private final ScheduleRepository scheduleRepository;
    private final CinemaRepository cinemaRepository;

    /**
     * Получить расписание по ID кинотеатра и дате
     */
    @GetMapping("/{cinemaId}/schedules")
    public ResponseEntity<List<Map<String, Object>>> getSchedulesByCinema(
            @PathVariable Long cinemaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {

        if (!cinemaRepository.existsById(cinemaId)) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }

        // Если дата не указана, используем сегодня
        if (date == null) {
            date = LocalDateTime.now();
        }

        LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        // Получаем все расписания на указанную дату
        List<Schedule> allSchedules = scheduleRepository.findByStartTimeBetween(startOfDay, endOfDay);

        // Фильтруем по кинотеатру
        List<Map<String, Object>> result = allSchedules.stream()
                .filter(schedule -> schedule.getHall().getCinema().getId().equals(cinemaId))
                .map(this::convertToMap)
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /**
     * Получить расписание по кинотеатру и дате (альтернативный вариант)
     */
    @GetMapping("/{cinemaId}/schedules/by-date")
    public ResponseEntity<?> getSchedulesByCinemaAndDate(
            @PathVariable Long cinemaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {

        return getSchedulesByCinema(cinemaId, date);
    }

    /**
     * Конвертировать Schedule в Map для JSON
     */
    private Map<String, Object> convertToMap(Schedule schedule) {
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
        map.put("duration", schedule.getMovie().getDurationMinutes());
        return map;
    }
}
