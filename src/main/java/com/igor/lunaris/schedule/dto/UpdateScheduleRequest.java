package com.igor.lunaris.schedule.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record UpdateScheduleRequest(
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        Boolean active
) {}
