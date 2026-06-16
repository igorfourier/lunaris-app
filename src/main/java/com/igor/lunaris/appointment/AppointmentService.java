package com.igor.lunaris.appointment;

import com.igor.lunaris.appointment.dto.*;
import com.igor.lunaris.business.Business;
import com.igor.lunaris.business.BusinessRepository;
import com.igor.lunaris.business.BusinessService;
import com.igor.lunaris.businessservice.BusinessServiceEntity;
import com.igor.lunaris.businessservice.BusinessServiceService;
import com.igor.lunaris.common.exception.BadRequestException;
import com.igor.lunaris.common.exception.ResourceNotFoundException;
import com.igor.lunaris.common.exception.VerificationException;
import com.igor.lunaris.schedule.Schedule;
import com.igor.lunaris.schedule.ScheduleRepository;
import com.igor.lunaris.security.CurrentUser;
import com.igor.lunaris.staff.StaffMember;
import com.igor.lunaris.staff.StaffMemberRepository;
import com.igor.lunaris.verification.EmailService;
import com.igor.lunaris.verification.PhoneVerificationProvider;
import com.igor.lunaris.verification.VerificationChannel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final BusinessRepository businessRepository;
    private final BusinessServiceService businessServiceService;
    private final ScheduleRepository scheduleRepository;
    private final StaffMemberRepository staffMemberRepository;
    private final PhoneVerificationProvider phoneVerificationProvider;
    private final EmailService emailService;
    private final AppointmentMapper appointmentMapper;
    private final BusinessService businessService;

    @Transactional
    public AppointmentResponse createAppointmentPublic(String slug, CreateAppointmentRequest request) {
        Business business = businessRepository.findByPublicSlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        if (!business.isActive()) {
            throw new BadRequestException("This business is not currently accepting appointments");
        }

        BusinessServiceEntity service = businessServiceService.getServiceEntityById(request.serviceId());

        if (!service.getBusiness().getId().equals(business.getId())) {
            throw new BadRequestException("Service does not belong to this business");
        }

        if (!service.isActive()) {
            throw new BadRequestException("This service is not currently available");
        }

        // Validate staff member if provided
        StaffMember staffMember = null;
        if (request.staffMemberId() != null) {
            staffMember = staffMemberRepository.findById(request.staffMemberId())
                    .orElseThrow(() -> new ResourceNotFoundException("Staff member not found"));
            
            if (!staffMember.getBusiness().getId().equals(business.getId())) {
                throw new BadRequestException("Staff member does not belong to this business");
            }
            
            if (!staffMember.isActive()) {
                throw new BadRequestException("This staff member is not currently available");
            }
        }

        validateAppointmentTime(business.getId(), request.date(), request.startTime(), service.getDurationMinutes());

        LocalTime endTime = request.startTime().plusMinutes(service.getDurationMinutes());

        checkForOverlappingAppointments(
            business.getId(), 
            request.date(), 
            request.startTime(), 
            endTime,
            request.staffMemberId()
        );

        Appointment appointment = Appointment.builder()
                .customerName(request.customerName())
                .customerPhone(request.customerPhone())
                .customerEmail(request.customerEmail())
                .date(request.date())
                .startTime(request.startTime())
                .endTime(endTime)
                .status(AppointmentStatus.PENDING_PHONE_VERIFICATION)
                .business(business)
                .service(service)
                .staffMember(staffMember)
                .build();

        appointmentRepository.save(appointment);
        log.info("Appointment created: {} for business {}", appointment.getId(), business.getId());

        // Start phone verification
        phoneVerificationProvider.startVerification(request.customerPhone(), VerificationChannel.SMS);

        return appointmentMapper.toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse verifyAndConfirmAppointment(Long appointmentId, VerifyAppointmentRequest request) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.PENDING_PHONE_VERIFICATION) {
            throw new BadRequestException("This appointment is not pending verification");
        }

        boolean isValid = phoneVerificationProvider.checkVerification(
                appointment.getCustomerPhone(),
                request.code()
        );

        if (!isValid) {
            throw new VerificationException("Invalid verification code");
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setConfirmedAt(java.time.LocalDateTime.now());
        appointmentRepository.save(appointment);

        log.info("Appointment confirmed: {}", appointmentId);

        // Send confirmation email if provided
        if (appointment.getCustomerEmail() != null && !appointment.getCustomerEmail().isBlank()) {
            try {
                emailService.sendAppointmentConfirmed(appointment.getCustomerEmail(), appointment);
            } catch (Exception e) {
                log.error("Failed to send confirmation email", e);
            }
        }

        return appointmentMapper.toResponse(appointment);
    }

    @Transactional
    public void resendVerificationCode(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.PENDING_PHONE_VERIFICATION) {
            throw new BadRequestException("This appointment is not pending verification");
        }

        phoneVerificationProvider.startVerification(appointment.getCustomerPhone(), VerificationChannel.SMS);
        log.info("Verification code resent for appointment: {}", appointmentId);
    }

    @Transactional(readOnly = true)
    public List<AvailableSlotResponse> getAvailableSlots(String slug, Long serviceId, LocalDate date) {
        Business business = businessRepository.findByPublicSlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        BusinessServiceEntity service = businessServiceService.getServiceEntityById(serviceId);

        if (!service.getBusiness().getId().equals(business.getId())) {
            throw new BadRequestException("Service does not belong to this business");
        }

        List<Schedule> schedules = scheduleRepository.findByBusinessIdAndDayOfWeekAndActiveTrue(
                business.getId(),
                date.getDayOfWeek()
        );

        if (schedules.isEmpty()) {
            return List.of();
        }

        List<Appointment> existingAppointments = appointmentRepository.findByBusinessIdAndDateAndStatusIn(
                business.getId(),
                date,
                List.of(AppointmentStatus.CONFIRMED, AppointmentStatus.PENDING_PHONE_VERIFICATION)
        );

        List<AvailableSlotResponse> availableSlots = new ArrayList<>();

        for (Schedule schedule : schedules) {
            LocalTime currentTime = schedule.getStartTime();
            LocalTime endTime = schedule.getEndTime();

            while (currentTime.plusMinutes(service.getDurationMinutes()).isBefore(endTime) ||
                   currentTime.plusMinutes(service.getDurationMinutes()).equals(endTime)) {

                final LocalTime slotStart = currentTime; // Make final for lambda
                LocalTime slotEnd = currentTime.plusMinutes(service.getDurationMinutes());

                boolean isAvailable = existingAppointments.stream()
                        .noneMatch(apt -> isOverlapping(slotStart, slotEnd, apt.getStartTime(), apt.getEndTime()));

                if (isAvailable) {
                    availableSlots.add(new AvailableSlotResponse(date, slotStart, slotEnd));
                }

                currentTime = currentTime.plusMinutes(15); // 15-minute intervals
            }
        }

        return availableSlots;
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getBusinessAppointments(CurrentUser currentUser, Long businessId) {
        businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        return appointmentRepository.findByBusinessId(businessId).stream()
                .map(appointmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        return appointmentMapper.toResponse(appointment);
    }

    @Transactional
    public void cancelAppointmentByCustomer(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (appointment.getStatus() == AppointmentStatus.CANCELLED_BY_CUSTOMER ||
            appointment.getStatus() == AppointmentStatus.CANCELLED_BY_OWNER) {
            throw new BadRequestException("Appointment is already cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED_BY_CUSTOMER);
        appointment.setCancelledAt(java.time.LocalDateTime.now());
        appointmentRepository.save(appointment);

        log.info("Appointment cancelled by customer: {}", appointmentId);
    }

    @Transactional
    public void cancelAppointmentByOwner(CurrentUser currentUser, Long businessId, Long appointmentId) {
        businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (appointment.getStatus() == AppointmentStatus.CANCELLED_BY_CUSTOMER ||
            appointment.getStatus() == AppointmentStatus.CANCELLED_BY_OWNER) {
            throw new BadRequestException("Appointment is already cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED_BY_OWNER);
        appointment.setCancelledAt(java.time.LocalDateTime.now());
        appointmentRepository.save(appointment);

        log.info("Appointment cancelled by owner: {}", appointmentId);
    }

    private void validateAppointmentTime(Long businessId, LocalDate date, LocalTime startTime, Integer durationMinutes) {
        if (date.isBefore(LocalDate.now())) {
            throw new BadRequestException("Cannot book appointments in the past");
        }

        List<Schedule> schedules = scheduleRepository.findByBusinessIdAndDayOfWeekAndActiveTrue(
                businessId,
                date.getDayOfWeek()
        );

        if (schedules.isEmpty()) {
            throw new BadRequestException("Business is closed on this day");
        }

        LocalTime endTime = startTime.plusMinutes(durationMinutes);

        boolean isWithinSchedule = schedules.stream()
                .anyMatch(schedule -> 
                    !startTime.isBefore(schedule.getStartTime()) &&
                    !endTime.isAfter(schedule.getEndTime())
                );

        if (!isWithinSchedule) {
            throw new BadRequestException("Selected time is outside business hours");
        }
    }

    private void checkForOverlappingAppointments(Long businessId, LocalDate date, LocalTime startTime, LocalTime endTime, Long staffMemberId) {
        boolean hasOverlap;
        
        if (staffMemberId != null) {
            // Check overlap only for this specific staff member
            hasOverlap = appointmentRepository.existsOverlappingAppointmentForStaff(
                    businessId,
                    date,
                    staffMemberId,
                    startTime,
                    endTime,
                    List.of(AppointmentStatus.CONFIRMED, AppointmentStatus.PENDING_PHONE_VERIFICATION)
            );
        } else {
            // Check general overlap for the business
            hasOverlap = appointmentRepository.existsOverlappingAppointment(
                    businessId,
                    date,
                    startTime,
                    endTime,
                    List.of(AppointmentStatus.CONFIRMED, AppointmentStatus.PENDING_PHONE_VERIFICATION)
            );
        }

        if (hasOverlap) {
            throw new BadRequestException("This time slot is not available");
        }
    }

    private boolean isOverlapping(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }
}
