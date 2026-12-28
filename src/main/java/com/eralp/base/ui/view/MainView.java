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
@PageTitle("Genel bakış | Monad")
@PermitAll
public final class MainView extends Main {
    MainView() {
        addClassName("overview");
        add(new H1("Genel bakış"), new Paragraph("Kayıtları inceleyin veya hasta atamalarını yönetin."));
        var links = new Div(
                new RouterLink("Hastalar", HastaView.class),
                new RouterLink("Personel", PersonelView.class),
                new RouterLink("Hasta atamaları", HastaPersonelView.class));
        links.addClassName("quick-links");
        add(links);
    }

    public static void showMainView() {
        UI.getCurrent().navigate(MainView.class);
    }
}
