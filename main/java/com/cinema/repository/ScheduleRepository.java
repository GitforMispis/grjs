package com.cinema.repository;

import com.cinema.model.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByMovieId(Long movieId);
    List<Schedule> findByHallId(Long hallId);
    List<Schedule> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
}