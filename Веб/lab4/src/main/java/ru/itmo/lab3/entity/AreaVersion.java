package ru.itmo.lab3.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.Date;

@Getter
@Entity
@Table(name = "area_version")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AreaVersion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_no", nullable = false, unique = true)
    private int versionNo;

    @Column(name = "offset_x", nullable = false)
    private double offsetX;

    @Column(name = "offset_y", nullable = false)
    private double offsetY;

    @Column(name = "rotation_deg", nullable = false)
    private double rotationDeg;

    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;

    @Column(name = "published_by", nullable = false, length = 64)
    private String publishedBy;

    public AreaVersion(int versionNo, double offsetX, double offsetY, double rotationDeg,
                       Instant publishedAt, String publishedBy) {
        this.versionNo = versionNo;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.rotationDeg = rotationDeg;
        this.publishedAt = publishedAt;
        this.publishedBy = publishedBy;
    }

    public Date getPublishedAtDate() {
        return Date.from(publishedAt);
    }
}
