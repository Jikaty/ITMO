package ru.itmo.lab3.ws;

import jakarta.websocket.CloseReason;
import jakarta.websocket.Session;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

public final class HistoryConnections {

    private static final ConcurrentHashMap<Session, SocketLoginCheck.Authorization> CONNECTIONS =
            new ConcurrentHashMap<>();

    private HistoryConnections() {
    }

    static void add(Session session, SocketLoginCheck.Authorization authorization) {
        CONNECTIONS.put(session, authorization);
        if (!authorization.isActive()) {
            closeLoginSocket(session);
        }
    }

    static void remove(Session session) {
        CONNECTIONS.remove(session);
    }

    static void closeLoginSockets(String csrfToken) {
        CONNECTIONS.forEach((session, authorization) -> {
            if (authorization.user().getCsrfToken().equals(csrfToken)) {
                closeLoginSocket(session);
            }
        });
    }

    static void closeLoginSocket(Session session) {
        remove(session);
        close(session, CloseReason.CloseCodes.VIOLATED_POLICY, "login ended");
    }

    static void close(Session session, CloseReason.CloseCode code, String reason) {
        if (session.isOpen()) {
            try {
                session.close(new CloseReason(code, reason));
            } catch (IOException ignored) {
            }
        }
    }

    public static void sendToUser(long userId, String message) {
        CONNECTIONS.forEach((session, authorization) -> {
            if (authorization.user().getId() == userId) {
                send(session, message);
            }
        });
    }

    static void send(Session session, String message) {
        var authorization = CONNECTIONS.get(session);
        if (authorization == null) {
            return;
        }
        if (!authorization.isActive()) {
            closeLoginSocket(session);
            return;
        }
        try {
            synchronized (session) {
                if (session.isOpen() && CONNECTIONS.get(session) == authorization) {
                    session.getBasicRemote().sendText(message);
                }
            }
        } catch (IOException | IllegalStateException e) {
            remove(session);
            close(session, CloseReason.CloseCodes.UNEXPECTED_CONDITION, "send failed");
        }
    }
}
