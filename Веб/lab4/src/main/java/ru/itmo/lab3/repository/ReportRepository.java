package ru.itmo.lab3.repository;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import ru.itmo.lab3.entity.Report;

import java.util.List;

@ApplicationScoped
@Transactional
public class ReportRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public long save(Report report){
        entityManager.persist(report);
        return report.getId();
    }

    public List<Report> findAllByOwner(long ownerId) {
        return entityManager.createQuery("""
                select report from Report report
                join fetch report.versionA
                join fetch report.versionB
                where report.ownerId = :ownerId
                order by report.createdAt desc
                """, Report.class).setParameter("ownerId", ownerId).getResultList();
    }

    public Report findByOwnerAndId(long ownerId, long reportId) {
        return entityManager.createQuery("""
                select report from Report report
                left join fetch report.changedPoints
                where report.ownerId = :ownerId and report.id = :reportId
                """, Report.class).setParameter("ownerId", ownerId)
                .setParameter("reportId", reportId).getResultStream()
                .findFirst().orElse(null);
    }

    public String getLastClearDate(long ownerId) {
        List<?> dates = entityManager.createNativeQuery("""
                select to_char(cleared_at at time zone 'Europe/Moscow', 'DD.MM.YYYY HH24:MI:SS')
                from report_clear where owner_id = ?1
                """).setParameter(1, ownerId).getResultList();
        return dates.isEmpty() ? "ещё не проводилась" : dates.get(0).toString();
    }

    public void clearReports(long ownerId) {
        entityManager.createNativeQuery("delete from compare_report where owner_id = ?1").setParameter(1, ownerId).executeUpdate();
        entityManager.createNativeQuery("""
                insert into report_clear(owner_id, cleared_at) values (?1, now())
                on conflict(owner_id) do update set cleared_at = excluded.cleared_at
                """).setParameter(1, ownerId).executeUpdate();
    }




}
