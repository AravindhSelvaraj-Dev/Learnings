package com.habittracker.backend.checkin;

import com.habittracker.backend.exception.CheckInAlreadyExistsException;
import com.habittracker.backend.exception.CheckInNotFoundException;
import com.habittracker.backend.habit.Habit;
import com.habittracker.backend.habit.HabitService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final HabitService habitService;

    public CheckInService(CheckInRepository checkInRepository, HabitService habitService) {
        this.checkInRepository = checkInRepository;
        this.habitService = habitService;
    }

    public CheckInResponse create(Long habitId, LocalDate date) {
        Habit habit = habitService.getById(habitId);
        if (checkInRepository.existsByHabitIdAndDate(habitId, date)) {
            throw new CheckInAlreadyExistsException(habitId, date);
        }
        CheckIn saved = checkInRepository.save(new CheckIn(habit, date));
        return CheckInResponse.from(saved);
    }

    public List<CheckInResponse> getAll(Long habitId) {
        habitService.getById(habitId);
        return checkInRepository.findByHabitIdOrderByDateDesc(habitId).stream()
                .map(CheckInResponse::from)
                .toList();
    }

    public void delete(Long habitId, LocalDate date) {
        CheckIn checkIn = checkInRepository.findByHabitIdAndDate(habitId, date)
                .orElseThrow(() -> new CheckInNotFoundException(habitId, date));
        checkInRepository.delete(checkIn);
    }

    public int currentStreak(Long habitId, LocalDate today) {
        habitService.getById(habitId);
        Set<LocalDate> dates = checkInRepository.findByHabitIdOrderByDateDesc(habitId).stream()
                .map(CheckIn::getDate)
                .collect(Collectors.toSet());

        LocalDate day = dates.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (dates.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }
}
