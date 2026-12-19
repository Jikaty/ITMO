package ru.itmo.lab3.service;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@AllArgsConstructor
public class HistoryRow implements Serializable {

    private static final long serialVersionUID = 1L;

    @Getter
    private final Long id;
    private final Integer x;
    private final Double y;
    private final Double r;
    private final Boolean hit;
    @Getter
    private final Instant createdAt;
    @Getter
    private final Long versionId;
    private final Integer versionNo;
    private final Long durationMicros;
    @Getter
    private final UUID batchId;

    public int getX() {
        return x == null ? 0 : x;
    }

    public double getY() {
        return y == null ? 0 : y;
    }

    public double getR() {
        return r == null ? 0 : r;
    }

    public boolean isHit() {
        return hit != null && hit;
    }

    public Date getCreatedAtDate() {
        return createdAt == null ? null : Date.from(createdAt);
    }

    public int getVersionNo() {
        return versionNo == null ? 0 : versionNo;
    }

    public long getDurationMicros() {
        return durationMicros == null ? 0 : durationMicros;
    }
}
