package com.igor.lunaris.schedule;

import com.igor.lunaris.schedule.dto.ScheduleResponse;
import org.springframework.stereotype.Component;

@Component
public class ScheduleMapper {

    public ScheduleResponse toResponse(Schedule schedule) {
        return new ScheduleResponse(
                schedule.getId(),
                schedule.getDayOfWeek(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.isActive(),
                schedule.getBusiness().getId()
        );
    }
}
