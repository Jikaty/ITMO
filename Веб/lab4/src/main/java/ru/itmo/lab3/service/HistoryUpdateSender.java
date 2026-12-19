package ru.itmo.lab3.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import ru.itmo.lab3.ws.HistoryConnections;

@ApplicationScoped
public class HistoryUpdateSender {

    public void onHistoryChanged(
            @Observes(during = TransactionPhase.AFTER_SUCCESS) HistoryChanged event) {
        HistoryConnections.sendToUser(event.userId(), "{\"type\":\"history-changed\"}");
    }
}
