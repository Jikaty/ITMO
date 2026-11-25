package ru.itmo.lab3.service;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class HistoryFilter {

    private Boolean hit;
    private Long versionId;
    private Instant from;
    private Instant to;
}
