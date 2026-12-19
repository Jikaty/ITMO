package ru.itmo.lab3.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ApplicationScoped
public class HistoryService {

    private static final String SELECT_ROW =
            "select new ru.itmo.lab3.service.HistoryRow("
                    + "r.id, r.x, r.y, r.r, r.hit, r.createdAt, "
                    + "v.id, v.versionNo, r.durationMicros, r.batchId) "
                    + "from CheckResult r join r.areaVersion v ";

    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;

    @Transactional
    public PageResult<HistoryRow> loadPage(long userId, HistoryFilter filter,
                                     int page, int size, String sort, boolean asc) {
        int safeSize = Math.min(100, Math.max(1, size));
        int safePage = Math.max(0, page);
        String conditions = buildFilterSql(filter);
        String order = " order by " + getSortColumn(sort) + (asc ? " asc" : " desc") + ", r.id desc";

        TypedQuery<HistoryRow> query = em.createQuery(SELECT_ROW + conditions + order, HistoryRow.class);
        setQueryValues(query, userId, filter);
        query.setFirstResult(safePage * safeSize);
        query.setMaxResults(safeSize);
        List<HistoryRow> content = query.getResultList();

        TypedQuery<Long> count = em.createQuery(
                "select count(r) from CheckResult r join r.areaVersion v " + conditions, Long.class);
        setQueryValues(count, userId, filter);
        long total = count.getSingleResult();

        return new PageResult<>(content, total, safePage, safeSize);
    }

    @Transactional
    public void forEachRow(long userId, HistoryFilter filter, Consumer<HistoryRow> consumer) {
        String conditions = buildFilterSql(filter);
        String order = " order by r.createdAt asc, r.id asc";
        TypedQuery<HistoryRow> query = em.createQuery(SELECT_ROW + conditions + order, HistoryRow.class);
        setQueryValues(query, userId, filter);
        query.setHint("org.hibernate.fetchSize", 100);
        query.setHint("org.hibernate.readOnly", true);
        try (Stream<HistoryRow> rows = query.getResultStream()) {
            rows.forEach(consumer);
        }
    }

    private static String buildFilterSql(HistoryFilter filter) {
        StringBuilder conditions = new StringBuilder(" where r.user.id = :userId");
        if (filter.getHit() != null) {
            conditions.append(" and r.hit = :hit");
        }
        if (filter.getVersionId() != null) {
            conditions.append(" and v.id = :versionId");
        }
        if (filter.getFrom() != null) {
            conditions.append(" and r.createdAt >= :from");
        }
        if (filter.getTo() != null) {
            conditions.append(" and r.createdAt <= :to");
        }
        return conditions.toString();
    }

    private static void setQueryValues(Query query, long userId, HistoryFilter filter) {
        query.setParameter("userId", userId);
        if (filter.getHit() != null) {
            query.setParameter("hit", filter.getHit());
        }
        if (filter.getVersionId() != null) {
            query.setParameter("versionId", filter.getVersionId());
        }
        if (filter.getFrom() != null) {
            query.setParameter("from", filter.getFrom());
        }
        if (filter.getTo() != null) {
            query.setParameter("to", filter.getTo());
        }
    }

    private static String getSortColumn(String sort) {
        if (sort == null) {
            return "r.createdAt";
        }
        return switch (sort) {
            case "x" -> "r.x";
            case "y" -> "r.y";
            case "r" -> "r.r";
            case "hit" -> "r.hit";
            case "version" -> "v.versionNo";
            default -> "r.createdAt";
        };
    }
}
