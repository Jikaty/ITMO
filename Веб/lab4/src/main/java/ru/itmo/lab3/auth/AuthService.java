package ru.itmo.lab3.auth;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import ru.itmo.lab3.entity.User;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class AuthService {

    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;

    @Transactional
    public Optional<User> checkLogin(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return Optional.empty();
        }
        List<User> users = em.createQuery(
                        "select u from User u where u.username = :username", User.class)
                .setParameter("username", username.trim()).setMaxResults(1).getResultList();
        if (users.isEmpty()) {
            PasswordHasher.checkUnknownUserPassword(password);
            return Optional.empty();
        }
        User user = users.get(0);
        if (!PasswordHasher.verify(password, user.getPasswordHash())) {
            return Optional.empty();
        }
        return Optional.of(user);
    }
}
