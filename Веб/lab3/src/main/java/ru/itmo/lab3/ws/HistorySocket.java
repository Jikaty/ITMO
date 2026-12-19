package ru.itmo.lab3.ws;

import jakarta.websocket.CloseReason;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint(value = "/ws/history", configurator = SocketLoginCheck.class)
public class HistorySocket {

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        Object value = config.getUserProperties().get(SocketLoginCheck.AUTHORIZATION);
        if (value instanceof SocketLoginCheck.Authorization authorization) {
            HistoryConnections.add(session, authorization);
        } else {
            HistoryConnections.closeLoginSocket(session);
        }
    }

    @OnClose
    public void onClose(Session session) {
        HistoryConnections.remove(session);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        HistoryConnections.remove(session);
        HistoryConnections.close(session, CloseReason.CloseCodes.UNEXPECTED_CONDITION, "error");
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        if ("ping".equals(message)) {
            HistoryConnections.send(session, "{\"type\":\"pong\"}");
        }
    }
}
