package com.eralp.base.service;

import com.eralp.base.domain.Patient;
import com.eralp.base.domain.StaffMember;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static com.eralp.base.service.AssignmentService.AssignmentResult.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("demo")
@Import(AssignmentService.class)
class AssignmentTest {
    @Autowired
    AssignmentService service;

    @Test
    void ayniPatientIkinciStaffMembereAtanamaz() {
        assertThat(service.assign("H1", "P2")).isEqualTo(ALREADY_ASSIGNED);
        assertThat(service.findStaffForPatient("H1")).extracting(StaffMember::getId).containsExactly("P1");
    }

    @Test
    void rejectsMissingPatientOrStaffMember() {
        assertThat(service.assign("H2", "yok")).isEqualTo(RECORD_NOT_FOUND);
        assertThat(service.assign("yok", "P1")).isEqualTo(RECORD_NOT_FOUND);
        assertThat(service.findStaffForPatient("H2")).isEmpty();
    }

    @Test
    void silinenAtamaBaskaStaffMembereAktarilabilir() {
        assertThat(service.removeAssignment("P2", "H1")).isZero();
        assertThat(service.removeAssignment("P1", "H1")).isOne();
        assertThat(service.assign("H1", "P2")).isEqualTo(ASSIGNED);
        assertThat(service.findPatientsForStaff("P2")).extracting(Patient::getId).containsExactly("H1");
    }

    @Test
    void topluKaldirmaSadeceSecilenStaffMemberiEtkiler() {
        assertThat(service.assign("H2", "P1")).isEqualTo(ASSIGNED);
        assertThat(service.assign("H3", "P2")).isEqualTo(ASSIGNED);
        assertThat(service.removeAllAssignments("P1")).isEqualTo(2);
        assertThat(service.findPatientsForStaff("P1")).isEmpty();
        assertThat(service.findPatientsForStaff("P2")).extracting(Patient::getId).containsExactly("H3");
    }
}
