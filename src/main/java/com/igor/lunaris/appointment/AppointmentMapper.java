package com.igor.lunaris.appointment;

import com.igor.lunaris.appointment.dto.AppointmentResponse;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {

    public AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getCustomerName(),
                appointment.getCustomerPhone(),
                appointment.getCustomerEmail(),
                appointment.getDate(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getStatus().name(),
                appointment.getBusiness().getId(),
                appointment.getBusiness().getName(),
                appointment.getService().getId(),
                appointment.getService().getName(),
                appointment.getStaffMember() != null ? appointment.getStaffMember().getId() : null,
                appointment.getStaffMember() != null ? appointment.getStaffMember().getName() : null
        );
    }
}
