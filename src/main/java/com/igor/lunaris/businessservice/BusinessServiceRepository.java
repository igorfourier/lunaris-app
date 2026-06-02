package com.igor.lunaris.businessservice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusinessServiceRepository extends JpaRepository<BusinessServiceEntity, Long> {
    List<BusinessServiceEntity> findByBusinessId(Long businessId);
    List<BusinessServiceEntity> findByBusinessIdAndActiveTrue(Long businessId);
}
