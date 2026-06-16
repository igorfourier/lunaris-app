package com.igor.lunaris.publicapi;

import com.igor.lunaris.appointment.Appointment;
import com.igor.lunaris.appointment.AppointmentRepository;
import com.igor.lunaris.appointment.AppointmentStatus;
import com.igor.lunaris.business.Business;
import com.igor.lunaris.business.BusinessRepository;
import com.igor.lunaris.businessservice.BusinessServiceEntity;
import com.igor.lunaris.businessservice.BusinessServiceRepository;
import com.igor.lunaris.common.exception.ResourceNotFoundException;
import com.igor.lunaris.publicapi.dto.AvailableSlotsResponse;
import com.igor.lunaris.publicapi.dto.PublicBusinessResponse;
import com.igor.lunaris.publicapi.dto.PublicServiceResponse;
import com.igor.lunaris.publicapi.dto.PublicStaffMemberResponse;
import com.igor.lunaris.publicapi.dto.TimeSlotResponse;
import com.igor.lunaris.schedule.Schedule;
import com.igor.lunaris.schedule.ScheduleRepository;
import com.igor.lunaris.staff.StaffMember;
import com.igor.lunaris.staff.StaffMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PublicBusinessService {

    private final BusinessRepository businessRepository;
    private final BusinessServiceRepository businessServiceRepository;
    private final StaffMemberRepository staffMemberRepository;
    private final ScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional(readOnly = true)
    public PublicBusinessResponse getPublicBusiness(String slug) {
        Business business = businessRepository.findByPublicSlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        if (!business.isActive()) {
            throw new ResourceNotFoundException("Business not found");
        }

        List<BusinessServiceEntity> services = businessServiceRepository.findByBusinessIdAndActiveTrue(business.getId());

        List<PublicServiceResponse> serviceResponses = services.stream()
                .map(s -> new PublicServiceResponse(
                        s.getId(),
                        s.getName(),
                        s.getDescription(),
                        s.getDurationMinutes(),
                        s.getPrice()
                ))
                .toList();

        return new PublicBusinessResponse(
                business.getName(),
                business.getDescription(),
                business.getContactEmail(),
                business.getContactPhone(),
                business.isEnableStaffSelection(),
                business.getSlotDurationMinutes(),
                business.isRequireServiceDuration(),
                business.isRequireServicePrice(),
                serviceResponses
        );
    }

    @Transactional(readOnly = true)
    public List<PublicStaffMemberResponse> getPublicStaffMembers(String slug) {
        Business business = getActiveBusinessBySlug(slug);

        if (!business.isEnableStaffSelection()) {
            return List.of();
        }

        return staffMemberRepository.findByBusinessIdAndActiveTrue(business.getId())
                .stream()
                .map(staff -> PublicStaffMemberResponse.builder()
                        .id(staff.getId())
                        .name(staff.getName())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public AvailableSlotsResponse getAvailableSlots(String slug, LocalDate date, Long serviceId, Long staffId) {
        Business business = getActiveBusinessBySlug(slug);

        // Verificar que el servicio pertenece al negocio
        if (serviceId != null) {
            BusinessServiceEntity service = businessServiceRepository.findById(serviceId)
                    .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
            if (!service.getBusiness().getId().equals(business.getId())) {
                throw new ResourceNotFoundException("Service not found");
            }
        }

        // Verificar que el empleado pertenece al negocio si está especificado
        if (staffId != null) {
            StaffMember staff = staffMemberRepository.findById(staffId)
                    .orElseThrow(() -> new ResourceNotFoundException("Staff member not found"));
            if (!staff.getBusiness().getId().equals(business.getId()) || !staff.isActive()) {
                throw new ResourceNotFoundException("Staff member not found");
            }
        }

        DayOfWeek dayOfWeek = date.getDayOfWeek();
        List<Schedule> schedules = scheduleRepository.findByBusinessIdAndDayOfWeekAndActiveTrue(business.getId(), dayOfWeek);

        if (schedules.isEmpty()) {
            return AvailableSlotsResponse.builder()
                    .date(date.toString())
                    .slots(List.of())
                    .build();
        }

        // Obtener las citas existentes para ese día y empleado (si está especificado)
        // Solo considerar appointments confirmados o pendientes de verificación
        List<Appointment> existingAppointments;
        if (staffId != null) {
            existingAppointments = appointmentRepository.findByBusinessIdAndDateAndStaffMemberId(business.getId(), date, staffId)
                    .stream()
                    .filter(apt -> apt.getStatus() == AppointmentStatus.CONFIRMED || 
                                   apt.getStatus() == AppointmentStatus.PENDING_PHONE_VERIFICATION)
                    .toList();
        } else {
            existingAppointments = appointmentRepository.findByBusinessIdAndDate(business.getId(), date)
                    .stream()
                    .filter(apt -> apt.getStatus() == AppointmentStatus.CONFIRMED || 
                                   apt.getStatus() == AppointmentStatus.PENDING_PHONE_VERIFICATION)
                    .toList();
        }

        // Generar todos los slots (disponibles y ocupados)
        int slotDuration = business.getSlotDurationMinutes();
        List<TimeSlotResponse> allSlots = new ArrayList<>();

        for (Schedule schedule : schedules) {
            LocalTime currentTime = schedule.getStartTime();
            LocalTime endTime = schedule.getEndTime();

            while (currentTime.plusMinutes(slotDuration).isBefore(endTime) || 
                   currentTime.plusMinutes(slotDuration).equals(endTime)) {
                LocalTime slotEnd = currentTime.plusMinutes(slotDuration);

                // Verificar si el slot está disponible (no se solapa con citas existentes)
                final LocalTime checkStart = currentTime;
                final LocalTime checkEnd = slotEnd;
                boolean isAvailable = existingAppointments.stream()
                        .noneMatch(apt -> 
                            (checkStart.isBefore(apt.getEndTime()) && checkEnd.isAfter(apt.getStartTime()))
                        );

                // Agregar todos los slots con su estado de disponibilidad
                allSlots.add(TimeSlotResponse.builder()
                        .startTime(currentTime.toString())
                        .endTime(slotEnd.toString())
                        .available(isAvailable)
                        .build());

                currentTime = currentTime.plusMinutes(slotDuration);
            }
        }

        return AvailableSlotsResponse.builder()
                .date(date.toString())
                .slots(allSlots)
                .build();
    }

    private Business getActiveBusinessBySlug(String slug) {
        Business business = businessRepository.findByPublicSlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        if (!business.isActive()) {
            throw new ResourceNotFoundException("Business not found");
        }

        return business;
    }
}
