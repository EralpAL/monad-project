package com.eralp.base.repository;

import java.util.List;

import com.eralp.base.domain.StaffMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface StaffMemberRepository extends JpaRepository<StaffMember, String> {

    @Query("select p from StaffMember p, Assignment a where a.staffId = p.id and a.patientId = ?1")
    List<StaffMember> findStaffForPatient(String patientId);
}
