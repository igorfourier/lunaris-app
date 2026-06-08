package com.igor.lunaris.staff;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StaffMemberRepository extends JpaRepository<StaffMember, Long> {
    List<StaffMember> findByBusinessIdAndActiveTrue(Long businessId);
    List<StaffMember> findByBusinessId(Long businessId);
}
