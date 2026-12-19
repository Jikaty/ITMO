package ru.itmo.lab3.entity;


import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(name = "compare_report")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_id")
    private long ownerId;

    @ManyToOne
    @JoinColumn(name = "version_a_id")
    private AreaVersion versionA;

    @ManyToOne
    @JoinColumn(name = "version_b_id")
    private AreaVersion versionB;

    private double radius;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "hit_in_both_count")
    private int hitInBothCount;

    @Column(name = "miss_in_both_count")
    private int missInBothCount;

    @Column(name = "miss_to_hit_count")
    private int missToHitCount;

    @Column(name = "hit_to_miss_count")
    private int hitToMissCount;

    @ElementCollection
    @CollectionTable(name = "changed_point", joinColumns = @JoinColumn(name = "report_id"))
    @OrderBy("x, y")
    private List<ChangedPoint> changedPoints = new ArrayList<>();

    protected Report() {

    }

    public Report(long ownerId, AreaVersion versionA, AreaVersion versionB, double radius,
                  Instant createdAt, int hitInBothCount, int missInBothCount,
                  int missToHitCount, int hitToMissCount, List<ChangedPoint> changedPoints) {
        this.ownerId = ownerId;
        this.versionA = versionA;
        this.versionB = versionB;
        this.radius = radius;
        this.createdAt = createdAt;
        this.hitInBothCount = hitInBothCount;
        this.missInBothCount = missInBothCount;
        this.missToHitCount = missToHitCount;
        this.hitToMissCount = hitToMissCount;
        this.changedPoints.addAll(changedPoints);
    }

    public int getTotalPointCount() {
        return hitInBothCount + missInBothCount + missToHitCount + hitToMissCount;
    }

    public String getFormattedDate() {
        return DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.of("Europe/Moscow")).format(createdAt);
    }


}
