package com.eralp.base.repository;

import java.util.List;

import com.eralp.base.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface PatientRepository extends JpaRepository<Patient, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from Patient h where h.id = ?1")
    Optional<Patient> lockById(String id);

    @Query("select h from Patient h, Assignment a where a.patientId = h.id and a.staffId = ?1 order by h.lastName, h.firstName")
    List<Patient> findPatientsForStaff(String staffId);
}
