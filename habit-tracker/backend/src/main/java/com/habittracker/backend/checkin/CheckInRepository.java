package com.habittracker.backend.checkin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {

    boolean existsByHabitIdAndDate(Long habitId, LocalDate date);

    Optional<CheckIn> findByHabitIdAndDate(Long habitId, LocalDate date);

    List<CheckIn> findByHabitIdOrderByDateDesc(Long habitId);
}
