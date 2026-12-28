package com.eralp.base.ui.view;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.eralp.base.domain.Person;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

abstract class PersonListView<T extends Person> extends VerticalLayout {
    private static final Locale NAME_LOCALE = Locale.forLanguageTag("tr-TR");

    PersonListView(String title, List<T> records) {
        setSizeFull();
        var grid = new Grid<T>();
        grid.addColumn(Person::getFirstName).setHeader("First name").setSortable(true);
        grid.addColumn(Person::getLastName).setHeader("Last name").setSortable(true);
        grid.addColumn(Person::maskedNationalId).setHeader("National ID");
        grid.setEmptyStateText("No matching records.");

        var firstName = filterField("First name");
        var lastName = filterField("Last name");
        var nationalId = filterField("National ID");
        var row = grid.appendHeaderRow();
        row.getCells().get(0).setComponent(firstName);
        row.getCells().get(1).setComponent(lastName);
        row.getCells().get(2).setComponent(nationalId);
        var items = grid.setItems(records);
        for (var field : List.of(firstName, lastName, nationalId)) {
            field.addValueChangeListener(e -> items.setFilter(person ->
                    matches(person.getFirstName(), firstName) && matches(person.getLastName(), lastName) && matches(person.getNationalId(), nationalId)));
        }
        add(new H2(title));
        addAndExpand(grid);
    }

    private static TextField filterField(String label) {
        var field = new TextField();
        field.setAriaLabel(label + " filter");
        field.setPlaceholder("Search " + label.toLowerCase(Locale.ROOT));
        field.setClearButtonVisible(true);
        field.setValueChangeMode(ValueChangeMode.LAZY);
        field.setWidthFull();
        return field;
    }

    private static boolean matches(String value, TextField field) {
        return Objects.toString(value, "").toLowerCase(NAME_LOCALE).contains(field.getValue().strip().toLowerCase(NAME_LOCALE));
    }
}
