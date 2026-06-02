package com.igor.lunaris.schedule;

import com.igor.lunaris.business.Business;
import com.igor.lunaris.business.BusinessService;
import com.igor.lunaris.common.exception.BadRequestException;
import com.igor.lunaris.common.exception.ResourceNotFoundException;
import com.igor.lunaris.schedule.dto.CreateScheduleRequest;
import com.igor.lunaris.schedule.dto.ScheduleResponse;
import com.igor.lunaris.schedule.dto.UpdateScheduleRequest;
import com.igor.lunaris.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final BusinessService businessService;
    private final ScheduleMapper scheduleMapper;

    @Transactional
    public ScheduleResponse createSchedule(CurrentUser currentUser, Long businessId, CreateScheduleRequest request) {
        Business business = businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        validateScheduleTimes(request.startTime(), request.endTime());

        Schedule schedule = Schedule.builder()
                .dayOfWeek(request.dayOfWeek())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .active(true)
                .business(business)
                .build();

        scheduleRepository.save(schedule);
        log.info("Schedule created: {} for business {}", schedule.getId(), businessId);

        return scheduleMapper.toResponse(schedule);
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> getSchedulesByBusiness(CurrentUser currentUser, Long businessId) {
        businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        return scheduleRepository.findByBusinessId(businessId).stream()
                .map(scheduleMapper::toResponse)
                .toList();
    }

    @Transactional
    public ScheduleResponse updateSchedule(CurrentUser currentUser, Long businessId, Long scheduleId, UpdateScheduleRequest request) {
        businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found"));

        if (request.dayOfWeek() != null) {
            schedule.setDayOfWeek(request.dayOfWeek());
        }
        if (request.startTime() != null && request.endTime() != null) {
            validateScheduleTimes(request.startTime(), request.endTime());
            schedule.setStartTime(request.startTime());
            schedule.setEndTime(request.endTime());
        } else if (request.startTime() != null) {
            validateScheduleTimes(request.startTime(), schedule.getEndTime());
            schedule.setStartTime(request.startTime());
        } else if (request.endTime() != null) {
            validateScheduleTimes(schedule.getStartTime(), request.endTime());
            schedule.setEndTime(request.endTime());
        }
        if (request.active() != null) {
            schedule.setActive(request.active());
        }

        scheduleRepository.save(schedule);
        log.info("Schedule updated: {}", scheduleId);

        return scheduleMapper.toResponse(schedule);
    }

    @Transactional
    public void deleteSchedule(CurrentUser currentUser, Long businessId, Long scheduleId) {
        businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found"));

        scheduleRepository.delete(schedule);
        log.info("Schedule deleted: {}", scheduleId);
    }

    private void validateScheduleTimes(java.time.LocalTime startTime, java.time.LocalTime endTime) {
        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new BadRequestException("Start time must be before end time");
        }
    }
}
