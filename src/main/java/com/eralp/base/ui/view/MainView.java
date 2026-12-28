package com.eralp.base.ui.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.security.PermitAll;

@Route("")
@PageTitle("Overview | Monad")
@PermitAll
public final class MainView extends Main {
    MainView() {
        addClassName("overview");
        add(new H1("Overview"), new Paragraph("Browse records or manage patient assignments."));
        var links = new Div(
                new RouterLink("Patients", PatientView.class),
                new RouterLink("Staff", StaffMemberView.class),
                new RouterLink("Patient assignments", AssignmentView.class));
        links.addClassName("quick-links");
        add(links);
    }

    public static void showMainView() {
        UI.getCurrent().navigate(MainView.class);
    }
}
