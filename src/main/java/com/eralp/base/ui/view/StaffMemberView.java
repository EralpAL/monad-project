package com.eralp.base.ui.view;

import com.eralp.base.domain.StaffMember;
import com.eralp.base.service.StaffMemberService;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import jakarta.annotation.security.PermitAll;

@Route("staff")
@RouteAlias("personeller")
@PermitAll
@PageTitle("Staff | Monad")
@Menu(order = 2, icon = "vaadin:users", title = "Staff")
public class StaffMemberView extends PersonListView<StaffMember> {
    public StaffMemberView(StaffMemberService service) {
        super("Staff", service.findAll());
    }
}
