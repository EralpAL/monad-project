package com.eralp.base.ui.view;

import com.eralp.base.domain.Hasta;
import com.eralp.base.service.HastaService;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route("hastalar")
@PermitAll
@PageTitle("Hastalar | Monad")
@Menu(order = 1, icon = "vaadin:user-heart", title = "Hastalar")
public class HastaView extends KisiListesi<Hasta> {
    public HastaView(HastaService service) {
        super("Hastalar", service.findAll());
    }
}
