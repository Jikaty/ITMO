package ru.itmo.lab3.ws;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;
import ru.itmo.lab3.auth.Security;
import ru.itmo.lab3.auth.SessionUser;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SocketLoginCheck extends ServerEndpointConfig.Configurator {

    static final String AUTHORIZATION = SocketLoginCheck.class.getName();

    @Override
    public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request,
                                HandshakeResponse response) {
        Object sessionObject = request.getHttpSession();
        if (!(sessionObject instanceof HttpSession session)) {
            return;
        }
        if (!isOriginAllowed(request)) {
            return;
        }
        SessionUser user = sessionUser(session);
        if (user != null) {
            config.getUserProperties().put(AUTHORIZATION, new Authorization(session, user));
        }
    }

    private static SessionUser sessionUser(HttpSession session) {
        try {
            Object value = session.getAttribute(Security.SESSION_USER);
            return value instanceof SessionUser user ? user : null;
        } catch (IllegalStateException e) {
            return null;
        }
    }

    record Authorization(HttpSession session, SessionUser user) {
        boolean isActive() {
            SessionUser current = sessionUser(session);
            return current != null && current.getCsrfToken().equals(user.getCsrfToken());
        }
    }

    private static boolean isOriginAllowed(HandshakeRequest request) {
        String originHeader = header(request, "Origin");
        if (originHeader == null || originHeader.isBlank()) {
            return true;
        }
        String hostHeader = header(request, "Host");
        if (hostHeader == null || hostHeader.isBlank()) {
            return false;
        }
        try {
            URI origin = URI.create(originHeader);
            URI host = URI.create("http://" + hostHeader);
            return origin.getHost() != null
                    && host.getHost() != null
                    && origin.getHost().equalsIgnoreCase(host.getHost())
                    && getPortOrDefault(origin) == getPortOrDefault(host);
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static String header(HandshakeRequest request, String name) {
        Map<String, List<String>> headers = request.getHeaders();
        if (headers == null) {
            return null;
        }
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if (entry.getKey() != null
                    && entry.getKey().toLowerCase(Locale.ROOT).equals(name.toLowerCase(Locale.ROOT))) {
                List<String> values = entry.getValue();
                return values == null || values.isEmpty() ? null : values.get(0);
            }
        }
        return null;
    }

    private static int getPortOrDefault(URI uri) {
        if (uri.getPort() != -1) {
            return uri.getPort();
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        return "https".equals(scheme) || "wss".equals(scheme) ? 443 : 80;
    }
}
