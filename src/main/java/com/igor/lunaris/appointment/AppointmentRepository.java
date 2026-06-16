package com.igor.lunaris.appointment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByBusinessId(Long businessId);
    
    List<Appointment> findByBusinessIdAndDate(Long businessId, LocalDate date);
    
    @Query("""
        SELECT a FROM Appointment a
        WHERE a.business.id = :businessId
          AND a.date = :date
          AND a.staffMember.id = :staffMemberId
    """)
    List<Appointment> findByBusinessIdAndDateAndStaffMemberId(
            @Param("businessId") Long businessId,
            @Param("date") LocalDate date,
            @Param("staffMemberId") Long staffMemberId
    );
    
    @Query("""
        SELECT a FROM Appointment a
        WHERE a.business.id = :businessId
          AND a.date = :date
          AND a.status IN :statuses
        ORDER BY a.startTime
    """)
    List<Appointment> findByBusinessIdAndDateAndStatusIn(
            @Param("businessId") Long businessId,
            @Param("date") LocalDate date,
            @Param("statuses") Collection<AppointmentStatus> statuses
    );
    
    @Query("""
        SELECT COUNT(a) > 0
        FROM Appointment a
        WHERE a.business.id = :businessId
          AND a.date = :date
          AND a.status IN :statuses
          AND :startTime < a.endTime
          AND :endTime > a.startTime
    """)
    boolean existsOverlappingAppointment(
            @Param("businessId") Long businessId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("statuses") Collection<AppointmentStatus> statuses
    );
    
    @Query("""
        SELECT COUNT(a) > 0
        FROM Appointment a
        WHERE a.business.id = :businessId
          AND a.date = :date
          AND a.staffMember.id = :staffMemberId
          AND a.status IN :statuses
          AND :startTime < a.endTime
          AND :endTime > a.startTime
    """)
    boolean existsOverlappingAppointmentForStaff(
            @Param("businessId") Long businessId,
            @Param("date") LocalDate date,
            @Param("staffMemberId") Long staffMemberId,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("statuses") Collection<AppointmentStatus> statuses
    );
}
