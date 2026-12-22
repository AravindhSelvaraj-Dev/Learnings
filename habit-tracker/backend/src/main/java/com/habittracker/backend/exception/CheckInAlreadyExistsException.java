package com.habittracker.backend.exception;

import java.time.LocalDate;

public class CheckInAlreadyExistsException extends RuntimeException {

    public CheckInAlreadyExistsException(Long habitId, LocalDate date) {
        super("Habit " + habitId + " is already checked in on " + date);
    }
}
