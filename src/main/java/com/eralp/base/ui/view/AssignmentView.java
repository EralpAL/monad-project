package com.eralp.base.ui.view;

import com.eralp.base.domain.Patient;
import com.eralp.base.domain.Person;
import com.eralp.base.domain.StaffMember;
import com.eralp.base.service.AssignmentService;
import com.eralp.base.service.PatientService;
import com.eralp.base.service.StaffMemberService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import jakarta.annotation.security.PermitAll;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

import java.util.List;

@PermitAll
@Route("assignments")
@RouteAlias("personel-hasta-iliskisi")
@Menu(order = 3, icon = "vaadin:link", title = "Assignments")
@PageTitle("Assignments | Monad")
public class AssignmentView extends VerticalLayout {
    private final PatientService patients;
    private final StaffMemberService staff;
    private final AssignmentService assignments;
    private final ComboBox<StaffMember> staffMember = new ComboBox<>("Staff");
    private final ComboBox<Patient> patient = new ComboBox<>("Patient");
    private final Grid<StaffMember> staffGrid;
    private final Grid<Patient> patientGrid;

    public AssignmentView(PatientService patients, StaffMemberService staff, AssignmentService assignments) {
        this.patients = patients;
        this.staff = staff;
        this.assignments = assignments;
        setSizeFull();
        staffMember.setItemLabelGenerator(Person::displayLabel);
        patient.setItemLabelGenerator(Person::displayLabel);
        var assignButton = new Button("Assign patient", e -> assign());
        assignButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var form = new HorizontalLayout(staffMember, patient, assignButton);
        form.setWidthFull();
        form.setWrap(true);
        form.setAlignItems(Alignment.END);
        form.expand(staffMember, patient);

        staffGrid = createGrid(p -> showAssignments(p, assignments.findPatientsForStaff(p.getId())), staff::save);
        patientGrid = createGrid(h -> showAssignments(h, assignments.findStaffForPatient(h.getId())), patients::save);
        var staffTab = new Tab("Staff");
        var tabs = new Tabs(staffTab, new Tab("Patients"));
        patientGrid.setVisible(false);
        tabs.addSelectedChangeListener(e -> {
            boolean staffSelected = e.getSelectedTab() == staffTab;
            staffGrid.setVisible(staffSelected);
            patientGrid.setVisible(!staffSelected);
        });
        add(new H2("Patient assignments"), form, tabs);
        addAndExpand(staffGrid, patientGrid);
        refresh();
    }

    private <T extends Person> Grid<T> createGrid(Consumer<T> showAssignments, Consumer<T> save) {
        var grid = new Grid<T>();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.addColumn(Person::getFirstName).setHeader("First name").setSortable(true);
        grid.addColumn(Person::getLastName).setHeader("Last name").setSortable(true);
        grid.addColumn(Person::maskedNationalId).setHeader("National ID");
        grid.addComponentColumn(k -> new HorizontalLayout(
                new Button("View assignments", e -> showAssignments.accept(k)),
                new Button("Edit", e -> edit(k, save))))
                .setHeader("Actions").setAutoWidth(true).setFlexGrow(0);
        return grid;
    }

    private void refresh() {
        var p = staff.findAll();
        var h = patients.findAll();
        staffMember.setItems(p);
        patient.setItems(h);
        staffGrid.setItems(p);
        patientGrid.setItems(h);
    }

    private void assign() {
        if (patient.isEmpty() || staffMember.isEmpty()) {
            Notification.show("Select a patient and a staff member.");
            return;
        }
        switch (assignments.assign(patient.getValue().getId(), staffMember.getValue().getId())) {
            case ASSIGNED -> {
                Notification.show("Patient assigned.");
                patient.clear();
            }
            case ALREADY_ASSIGNED -> Notification.show("This patient already has an assignment. Remove it first.");
            case RECORD_NOT_FOUND -> {
                Notification.show("Record not found. The lists have been refreshed.");
                refresh();
            }
        }
    }

    private void showAssignments(Person person, List<? extends Person> items) {
        var dialog = new Dialog();
        dialog.setHeaderTitle(person.displayLabel());
        var content = new VerticalLayout();
        content.setPadding(false);
        if (items.isEmpty()) {
            content.add(new Span("No assignments yet."));
        }
        for (Person target : items) {
            String staffId = person instanceof StaffMember ? person.getId() : target.getId();
            String patientId = person instanceof Patient ? person.getId() : target.getId();
            var removeAssignment = new Button("Remove", e -> confirmRemoval(dialog, "Remove this assignment?",
                    () -> assignments.removeAssignment(staffId, patientId)));
            var row = new HorizontalLayout(new Span(target.displayLabel()), removeAssignment);
            row.setAlignItems(Alignment.CENTER);
            content.add(row);
        }
        if (person instanceof StaffMember && items.size() > 1) {
            dialog.getFooter().add(new Button("Remove all", e -> confirmRemoval(dialog,
                    "Remove all assignments for this staff member?", () -> assignments.removeAllAssignments(person.getId()))));
        }
        dialog.add(content);
        dialog.getFooter().add(new Button("Close", e -> dialog.close()));
        dialog.open();
    }

    private void confirmRemoval(Dialog dialog, String question, LongSupplier action) {
        var confirmation = new ConfirmDialog();
        confirmation.setHeader(question);
        confirmation.setText("Patient and staff records will be kept.");
        confirmation.setCancelable(true);
        confirmation.setCancelText("Cancel");
        confirmation.setConfirmText("Remove");
        confirmation.setConfirmButtonTheme("error primary");
        confirmation.addConfirmListener(e -> {
            long count = action.getAsLong();
            Notification.show(count == 0 ? "No assignment found." : count == 1 ? "Assignment removed." : count + " assignments removed.");
            dialog.close();
        });
        confirmation.open();
    }

    private <T extends Person> void edit(T person, Consumer<T> save) {
        var dialog = new Dialog();
        dialog.setHeaderTitle(person instanceof Patient ? "Edit patient" : "Edit staff member");
        var firstName = new TextField("First name");
        var lastName = new TextField("Last name");
        var nationalId = new TextField("National ID");
        firstName.setValue(Objects.toString(person.getFirstName(), ""));
        lastName.setValue(Objects.toString(person.getLastName(), ""));
        nationalId.setValue(Objects.toString(person.getNationalId(), ""));
        nationalId.setMaxLength(11);
        nationalId.setAllowedCharPattern("[0-9]");
        dialog.add(new VerticalLayout(firstName, lastName, nationalId));
        var saveButton = new Button("Save", e -> {
            if (firstName.getValue().isBlank() || lastName.getValue().isBlank() || !nationalId.getValue().matches("[0-9]{11}")) {
                Notification.show("Enter a first name, a last name and an 11-digit national ID.");
                return;
            }
            person.setFirstName(firstName.getValue().strip());
            person.setLastName(lastName.getValue().strip());
            person.setNationalId(nationalId.getValue());
            save.accept(person);
            dialog.close();
            refresh();
            Notification.show("Record updated.");
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(new Button("Cancel", e -> dialog.close()), saveButton);
        dialog.open();
    }
}
