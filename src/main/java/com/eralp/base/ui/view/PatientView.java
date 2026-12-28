package com.eralp.base.ui.view;

import com.eralp.base.domain.Patient;
import com.eralp.base.service.PatientService;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import jakarta.annotation.security.PermitAll;

@Route("patients")
@RouteAlias("hastalar")
@PermitAll
@PageTitle("Patients | Monad")
@Menu(order = 1, icon = "vaadin:user-heart", title = "Patients")
public class PatientView extends PersonListView<Patient> {
    public PatientView(PatientService service) {
        super("Patients", service.findAll());
    }
}
