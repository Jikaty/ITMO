package ru.itmo.lab3.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@AllArgsConstructor
public final class SessionUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private final long id;
    private final String username;
    private final Role role;
    private final String csrfToken;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SessionUser that)) {
            return false;
        }
        return id == that.id && Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username);
    }
}
