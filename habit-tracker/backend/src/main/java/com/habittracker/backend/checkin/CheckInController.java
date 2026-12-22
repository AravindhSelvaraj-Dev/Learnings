package com.habittracker.backend.checkin;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/habits/{habitId}")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping("/check-ins")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckInResponse create(@PathVariable Long habitId, @Valid @RequestBody CheckInRequest request) {
        return checkInService.create(habitId, request.date());
    }

    @GetMapping("/check-ins")
    public List<CheckInResponse> getAll(@PathVariable Long habitId) {
        return checkInService.getAll(habitId);
    }

    @DeleteMapping("/check-ins/{date}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long habitId,
                       @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        checkInService.delete(habitId, date);
    }

    @GetMapping("/streak")
    public Map<String, Integer> streak(@PathVariable Long habitId,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate today) {
        return Map.of("currentStreak", checkInService.currentStreak(habitId, today));
    }
}
