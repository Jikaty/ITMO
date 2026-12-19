package ru.itmo.lab3.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "check_result")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CheckResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_version_id", nullable = false)
    private AreaVersion areaVersion;

    @Column(name = "x", nullable = false)
    private int x;

    @Column(name = "y", nullable = false)
    private double y;

    @Column(name = "r", nullable = false)
    private double r;

    @Column(name = "hit", nullable = false)
    private boolean hit;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "duration_micros", nullable = false)
    private long durationMicros;

    @Column(name = "batch_id")
    private UUID batchId;

    public CheckResult(User user, AreaVersion areaVersion, int x, double y, double r,
                       boolean hit, Instant createdAt, long durationMicros, UUID batchId) {
        this.user = user;
        this.areaVersion = areaVersion;
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.createdAt = createdAt;
        this.durationMicros = durationMicros;
        this.batchId = batchId;
    }
}
