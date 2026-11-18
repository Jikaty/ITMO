package ru.itmo.lab3.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.io.Serializable;
import java.time.Instant;

@Setter
@Getter
@Entity
@Table(name = "area_draft")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AreaDraft implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    @Column(name = "offset_x", nullable = false)
    private double offsetX;

    @Column(name = "offset_y", nullable = false)
    private double offsetY;

    @Column(name = "rotation_deg", nullable = false)
    private double rotationDeg;

    @Version
    @Column(name = "lock_version", nullable = false)
    private long lockVersion;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "updated_by", length = 64)
    private String updatedBy;
}
