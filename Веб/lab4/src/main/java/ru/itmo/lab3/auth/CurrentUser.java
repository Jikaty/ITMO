package ru.itmo.lab3.auth;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.io.Serializable;

@Named("currentUser")
@RequestScoped
public class CurrentUser implements Serializable {

    private static final long serialVersionUID = 1L;

    public SessionUser getSessionUser() {
        return (SessionUser) FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().get(Security.SESSION_USER);
    }

    public boolean isLoggedIn() {
        return getSessionUser() != null;
    }

    public boolean isAdmin() {
        SessionUser user = getSessionUser();
        return user != null && Role.ADMIN.equals(user.getRole());
    }

    public long getId() {
        SessionUser user = getSessionUser();
        return user == null ? 0L : user.getId();
    }

    public String getUsername() {
        SessionUser user = getSessionUser();
        return user == null ? "" : user.getUsername();
    }

    public String getCsrfToken() {
        SessionUser user = getSessionUser();
        return user == null ? "" : user.getCsrfToken();
    }
}
