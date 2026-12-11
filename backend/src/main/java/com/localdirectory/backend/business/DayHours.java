package com.localdirectory.backend.business;

import java.time.DayOfWeek;

/** open and close are "HH:mm" strings, validated in the DTO layer (3.4). */
public record DayHours(DayOfWeek day, String open, String close, boolean closed) {
}