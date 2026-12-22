package com.habittracker.backend.checkin;

import java.time.LocalDate;

public record CheckInResponse(Long id, LocalDate date) {

    public static CheckInResponse from(CheckIn checkIn) {
        return new CheckInResponse(checkIn.getId(), checkIn.getDate());
    }
}
