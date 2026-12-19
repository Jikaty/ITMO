package ru.itmo.lab3.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import ru.itmo.lab3.auth.CurrentUser;
import ru.itmo.lab3.entity.AreaVersion;
import ru.itmo.lab3.service.AreaService;
import ru.itmo.lab3.service.HistoryRow;
import ru.itmo.lab3.service.HistoryFilter;
import ru.itmo.lab3.service.HistoryService;
import ru.itmo.lab3.service.PageResult;

import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("historyBean")
@ViewScoped
public class HistoryBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(HistoryBean.class.getName());

    @Inject
    private HistoryService historyService;

    @Inject
    private AreaService areaService;

    @Inject
    private CurrentUser currentUser;

    @Getter
    private int page = 0;
    @Getter
    private int size = 10;
    @Getter
    private String sort = "createdAt";
    @Getter
    private boolean asc = false;

    @Getter
    private String hitFilter = "";
    @Getter
    @Setter
    private Long versionId;
    @Getter
    @Setter
    private Date from;
    @Getter
    @Setter
    private Date to;

    @Getter
    private List<HistoryRow> rows = List.of();
    @Getter
    private long total = 0;
    @Getter
    private List<AreaVersion> versions = List.of();

    @PostConstruct
    public void init() {
        try {
            versions = areaService.getPublishedVersions();
            refresh();
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Не удалось загрузить историю", e);
        }
    }

    public void refresh() {
        if (currentUser.getId() <= 0) {
            return;
        }
        PageResult<HistoryRow> result = historyService.loadPage(
                currentUser.getId(), readFilters(), page, size, sort, asc);
        int pages = result.getTotalPages();
        if (page >= pages) {
            page = Math.max(0, pages - 1);
            result = historyService.loadPage(currentUser.getId(), readFilters(), page, size, sort, asc);
        }
        rows = result.getContent();
        total = result.getTotal();
    }

    public void applyFilters() {
        page = 0;
        refresh();
    }

    public void reset() {
        hitFilter = "";
        versionId = null;
        from = null;
        to = null;
        page = 0;
        sort = "createdAt";
        asc = false;
        refresh();
    }

    public void first() {
        page = 0;
        refresh();
    }

    public void previous() {
        if (page > 0) {
            page--;
            refresh();
        }
    }

    public void next() {
        if (page + 1 < getTotalPages()) {
            page++;
            refresh();
        }
    }

    public void last() {
        page = Math.max(0, getTotalPages() - 1);
        refresh();
    }

    public void sortBy(String field) {
        if (field.equals(sort)) {
            asc = !asc;
        } else {
            sort = field;
            asc = !"createdAt".equals(field);
        }
        page = 0;
        refresh();
    }

    private HistoryFilter readFilters() {
        HistoryFilter filter = new HistoryFilter();
        if ("HIT".equals(hitFilter)) {
            filter.setHit(Boolean.TRUE);
        } else if ("MISS".equals(hitFilter)) {
            filter.setHit(Boolean.FALSE);
        }
        filter.setVersionId(versionId);
        if (from != null) {
            filter.setFrom(from.toInstant());
        }
        if (to != null) {
            filter.setTo(to.toInstant().plusSeconds(59));
        }
        return filter;
    }

    public String getPointsJson() {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < rows.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            HistoryRow row = rows.get(i);
            json.append("{\"x\":").append(row.getX())
                    .append(",\"y\":").append(row.getY())
                    .append(",\"hit\":").append(row.isHit())
                    .append('}');
        }
        return json.append(']').toString();
    }

    public String getExportUrl() {
        String contextPath = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestContextPath();
        List<String> params = new ArrayList<>();
        if ("HIT".equals(hitFilter) || "MISS".equals(hitFilter)) {
            params.add("hit=" + hitFilter);
        }
        if (versionId != null) {
            params.add("versionId=" + versionId);
        }
        if (from != null) {
            params.add("from=" + encode(from.toInstant()));
        }
        if (to != null) {
            params.add("to=" + encode(to.toInstant().plusSeconds(59)));
        }
        return contextPath + "/api/history/export"
                + (params.isEmpty() ? "" : "?" + String.join("&", params));
    }

    private static String encode(Instant instant) {
        return URLEncoder.encode(instant.toString(), StandardCharsets.UTF_8);
    }

    public void setSize(int size) {
        this.size = Math.min(100, Math.max(1, size));
    }

    public void setHitFilter(String hitFilter) {
        this.hitFilter = hitFilter == null ? "" : hitFilter;
    }

    public int getTotalPages() {
        if (total == 0) {
            return 1;
        }
        return (int) ((total + size - 1) / size);
    }

    public boolean hasPreviousPage() {
        return page > 0;
    }

    public boolean hasNextPage() {
        return page + 1 < getTotalPages();
    }
}
