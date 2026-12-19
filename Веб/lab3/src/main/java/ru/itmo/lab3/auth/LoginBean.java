package ru.itmo.lab3.auth;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.Getter;
import lombok.Setter;
import ru.itmo.lab3.entity.User;

import java.io.Serializable;
import java.util.Optional;
import java.util.UUID;

@Named("loginBean")
@RequestScoped
@Getter
@Setter
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private AuthService authService;

    private String username;
    private String password;

    public void login() {
        Optional<User> authenticated = authService.checkLogin(username, password);
        if (authenticated.isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Неверный логин или пароль", null));
            return;
        }

        User user = authenticated.get();
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        HttpServletRequest request = (HttpServletRequest) ec.getRequest();
        HttpSession session = request.getSession(true);
        request.changeSessionId();

        SessionUser sessionUser = new SessionUser(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                UUID.randomUUID().toString()
        );
        session.setAttribute(Security.SESSION_USER, sessionUser);

        try {
            ec.redirect(ec.getRequestContextPath() + "/app/index.xhtml");
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось выполнить редирект после входа", e);
        }
    }

    public void logout() {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        ec.invalidateSession();
        try {
            ec.redirect(ec.getRequestContextPath() + "/login.xhtml");
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось выполнить редирект после выхода", e);
        }
    }
}
