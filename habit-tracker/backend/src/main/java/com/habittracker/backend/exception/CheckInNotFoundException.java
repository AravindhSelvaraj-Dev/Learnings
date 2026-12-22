package com.habittracker.backend.exception;

import java.time.LocalDate;

public class CheckInNotFoundException extends RuntimeException {

    public CheckInNotFoundException(Long habitId, LocalDate date) {
        super("No check-in for habit " + habitId + " on " + date);
    }
}
