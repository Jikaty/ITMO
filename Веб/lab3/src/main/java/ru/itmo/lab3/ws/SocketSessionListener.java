package ru.itmo.lab3.ws;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import ru.itmo.lab3.auth.Security;
import ru.itmo.lab3.auth.SessionUser;

@WebListener
public class SocketSessionListener implements HttpSessionAttributeListener {

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
        closeOldConnections(event);
    }

    @Override
    public void attributeReplaced(HttpSessionBindingEvent event) {
        closeOldConnections(event);
    }

    private static void closeOldConnections(HttpSessionBindingEvent event) {
        if (Security.SESSION_USER.equals(event.getName()) && event.getValue() instanceof SessionUser user) {
            HistoryConnections.closeLoginSockets(user.getCsrfToken());
        }
    }
}
