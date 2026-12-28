package com.eralp.security.dev;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.spring.security.AuthenticationContext;

/**
 * Login view for development.
 */
@PageTitle("Giriş | Monad")
@AnonymousAllowed
// No @Route annotation - the route is registered dynamically by DevSecurityConfig.
class DevLoginView extends Main implements BeforeEnterObserver {

    static final String LOGIN_PATH = "dev-login";
    private final AuthenticationContext authenticationContext;
    private final LoginForm login;

    DevLoginView(AuthenticationContext authenticationContext, org.springframework.core.env.Environment env) {
        this.authenticationContext = authenticationContext;

        // Create the components
        login = new LoginForm();
        login.setAction(LOGIN_PATH);
        login.setForgotPasswordButtonVisible(false);

        var i18n = LoginI18n.createDefault();
        i18n.getForm().setTitle("Monad");
        i18n.getForm().setUsername("Kullanıcı adı");
        i18n.getForm().setPassword("Parola");
        i18n.getForm().setSubmit("Giriş yap");
        i18n.getErrorMessage().setTitle("Giriş başarısız");
        i18n.getErrorMessage().setMessage("Kullanıcı adını ve parolayı kontrol edin.");
        login.setI18n(i18n);

        setSizeFull();
        addClassName("dev-login-view");
        var content = new Div(login);
        content.addClassName("dev-content-div");
        if (!env.matchesProfiles("oracle")) {
            var users = new Div(new Div("Demo hesabı seçin"));
            users.addClassName("dev-users");
            SampleUsers.ALL_USERS.forEach(user -> users.add(createSampleUserCard(user)));
            content.add(users);
        }
        add(content);
    }

    private Component createSampleUserCard(DevUser user) {
        var card = new Div();
        card.addClassNames("dev-user-card");

        var fullName = new H3(user.getAppUser().getFullName());

        var credentials = new DescriptionList();
        credentials.add(new DescriptionList.Term("Kullanıcı adı"), new DescriptionList.Description(user.getUsername()));
        credentials.add(new DescriptionList.Term("Parola"),
                new DescriptionList.Description(SampleUsers.SAMPLE_PASSWORD));

        // Make it easier to log in while still going through the normal authentication process.
        var loginButton = new Button(VaadinIcon.SIGN_IN.create(), event -> {
            login.getElement().executeJs("""
                    document.getElementById("vaadinLoginUsername").value = $0;
                    document.getElementById("vaadinLoginPassword").value = $1;
                    document.forms[0].submit();
                    """, user.getUsername(), SampleUsers.SAMPLE_PASSWORD);
        });
        loginButton.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_TERTIARY);

        card.add(new Div(fullName, credentials));
        card.add(loginButton);

        return card;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authenticationContext.isAuthenticated()) {
            // Redirect to the main view if the user is already logged in. This makes impersonation easier to work with.
            event.forwardTo("");
            return;
        }

        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            login.setError(true);
        }
    }
}
