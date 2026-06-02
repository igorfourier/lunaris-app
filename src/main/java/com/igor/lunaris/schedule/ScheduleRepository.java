package com.igor.lunaris.schedule;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByBusinessId(Long businessId);
    List<Schedule> findByBusinessIdAndActiveTrue(Long businessId);
    List<Schedule> findByBusinessIdAndDayOfWeekAndActiveTrue(Long businessId, DayOfWeek dayOfWeek);
}
