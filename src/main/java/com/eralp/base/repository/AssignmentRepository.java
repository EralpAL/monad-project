package com.eralp.base.repository;

import com.eralp.base.domain.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    boolean existsByPatientId(String patientId);

    long deleteByStaffIdAndPatientId(String staffId, String patientId);
    long deleteByStaffId(String staffId);
}
