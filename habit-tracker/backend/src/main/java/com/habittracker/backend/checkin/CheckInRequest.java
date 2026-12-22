package com.habittracker.backend.checkin;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CheckInRequest(
        @NotNull(message = "Date is required")
        LocalDate date
) {
}
