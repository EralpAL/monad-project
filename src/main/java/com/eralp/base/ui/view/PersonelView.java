package com.eralp.base.ui.view;

import com.eralp.base.domain.Personel;
import com.eralp.base.service.PersonelService;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route("personeller")
@PermitAll
@PageTitle("Personel | Monad")
@Menu(order = 2, icon = "vaadin:users", title = "Personel")
public class PersonelView extends KisiListesi<Personel> {
    public PersonelView(PersonelService service) {
        super("Personel", service.findAll());
    }
}
