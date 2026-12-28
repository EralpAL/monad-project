package com.eralp.base.service;

import java.util.List;

import com.eralp.base.domain.Patient;
import com.eralp.base.domain.Assignment;
import com.eralp.base.domain.StaffMember;
import com.eralp.base.repository.AssignmentRepository;
import com.eralp.base.repository.PatientRepository;
import com.eralp.base.repository.StaffMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssignmentService {
    private final AssignmentRepository assignments;
    private final PatientRepository patients;
    private final StaffMemberRepository staff;

    public enum AssignmentResult { ASSIGNED, ALREADY_ASSIGNED, RECORD_NOT_FOUND }

    @Transactional
    public AssignmentResult assign(String patientId, String staffId) {
        // Serialize concurrent assignments for the same patient.
        if (patients.lockById(patientId).isEmpty() || !staff.existsById(staffId)) {
            return AssignmentResult.RECORD_NOT_FOUND;
        }
        if (assignments.existsByPatientId(patientId)) {
            return AssignmentResult.ALREADY_ASSIGNED;
        }
        var assignment = new Assignment();
        assignment.setPatientId(patientId);
        assignment.setStaffId(staffId);
        assignments.save(assignment);
        return AssignmentResult.ASSIGNED;
    }

    @Transactional(readOnly = true)
    public List<Patient> findPatientsForStaff(String staffId) {
        return patients.findPatientsForStaff(staffId);
    }

    @Transactional(readOnly = true)
    public List<StaffMember> findStaffForPatient(String patientId) {
        return staff.findStaffForPatient(patientId);
    }

    @Transactional
    public long removeAssignment(String staffId, String patientId) {
        return assignments.deleteByStaffIdAndPatientId(staffId, patientId);
    }

    @Transactional
    public long removeAllAssignments(String staffId) {
        return assignments.deleteByStaffId(staffId);
    }
}
