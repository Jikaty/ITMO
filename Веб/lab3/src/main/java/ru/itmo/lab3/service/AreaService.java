package ru.itmo.lab3.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import ru.itmo.lab3.entity.AreaDraft;
import ru.itmo.lab3.entity.AreaVersion;

import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class AreaService {

    private static final long DRAFT_ID = 1L;

    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;

    @Transactional
    public AreaVersion getCurrentVersion() {
        List<AreaVersion> versions = em.createQuery(
                        "select v from AreaVersion v order by v.versionNo desc", AreaVersion.class)
                .setMaxResults(1)
                .getResultList();
        if (versions.isEmpty()) {
            throw new IllegalStateException("Нет опубликованной версии области");
        }
        return versions.get(0);
    }

    @Transactional
    public AreaDraft getDraft() {
        AreaDraft draft = em.find(AreaDraft.class, DRAFT_ID);
        if (draft == null) {
            throw new IllegalStateException("Черновик области не инициализирован миграцией");
        }
        return draft;
    }

    @Transactional
    public List<AreaVersion> getPublishedVersions() {
        return em.createQuery("select v from AreaVersion v order by v.versionNo desc", AreaVersion.class)
                .getResultList();
    }

    @Transactional
    public AreaVersion findVersion(long id) {
        return em.find(AreaVersion.class, id);
    }

    @Transactional
    public AreaDraft saveDraft(long expectedVersion, double offsetX, double offsetY,
                               double rotationDeg, String username) {
        return updateDraft(expectedVersion, offsetX, offsetY, rotationDeg, username);
    }

    @Transactional
    public AreaVersion publish(long expectedVersion, double offsetX, double offsetY,
                               double rotationDeg, String username) {
        AreaDraft draft = updateDraft(expectedVersion, offsetX, offsetY, rotationDeg, username);
        Integer max = em.createQuery("select max(v.versionNo) from AreaVersion v", Integer.class)
                .getSingleResult();
        int nextVersion = max == null ? 1 : max + 1;
        AreaVersion version = new AreaVersion(
                nextVersion,
                draft.getOffsetX(),
                draft.getOffsetY(),
                draft.getRotationDeg(),
                Instant.now(),
                username
        );
        em.persist(version);
        em.flush();
        return version;
    }

    private AreaDraft updateDraft(long expectedVersion, double offsetX, double offsetY,
                                  double rotationDeg, String username) {
        AreaDraft draft = em.find(AreaDraft.class, DRAFT_ID);
        if (draft == null) {
            throw new IllegalStateException("Черновик области не инициализирован миграцией");
        }
        if (draft.getLockVersion() != expectedVersion) {
            throw new OptimisticLockException(
                    "Черновик уже изменён в другой вкладке (ожидалась версия "
                            + expectedVersion + ", актуальная " + draft.getLockVersion() + ")");
        }

        draft.setOffsetX(offsetX);
        draft.setOffsetY(offsetY);
        draft.setRotationDeg(normalizeAngle(rotationDeg));
        draft.setUpdatedAt(Instant.now());
        draft.setUpdatedBy(username);

        try {
            em.flush();
        } catch (PersistenceException e) {
            if (e instanceof OptimisticLockException || e.getCause() instanceof OptimisticLockException) {
                throw new OptimisticLockException("Черновик изменён параллельно. Перезагрузите страницу.", e);
            }
            throw e;
        }
        return draft;
    }

    public boolean isHit(double x, double y, double r, AreaVersion version) {
        double dx = x - version.getOffsetX();
        double dy = y - version.getOffsetY();
        double angle = Math.toRadians(version.getRotationDeg());
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        double localX = dx * cos + dy * sin;
        double localY = -dx * sin + dy * cos;

        double scale = Math.max(r, Math.max(Math.abs(version.getOffsetX()), Math.abs(version.getOffsetY())));
        double tolerance = 16 * Math.ulp(scale);
        return isInBaseArea(localX, localY, r, tolerance);
    }

    private static boolean isInBaseArea(double x, double y, double r, double tolerance) {
        boolean rectangle = x >= -r - tolerance && x <= tolerance
                && y >= -tolerance && y <= r + tolerance;
        boolean circle = x <= tolerance && y <= tolerance && Math.hypot(x, y) <= r + tolerance;
        boolean triangle = x >= -tolerance && y >= -tolerance && x + y <= r / 2.0 + tolerance;
        return rectangle || circle || triangle;
    }

    private static double normalizeAngle(double degrees) {
        double value = degrees % 360.0;
        return value < 0 ? value + 360.0 : value;
    }
}
