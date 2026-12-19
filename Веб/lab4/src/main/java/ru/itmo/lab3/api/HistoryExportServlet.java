package ru.itmo.lab3.api;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itmo.lab3.auth.Security;
import ru.itmo.lab3.service.HistoryRow;
import ru.itmo.lab3.service.HistoryFilter;
import ru.itmo.lab3.service.HistoryService;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicInteger;

@WebServlet("/internal/export")
public class HistoryExportServlet extends HttpServlet {

    private static final DateTimeFormatter FILE_TIME =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").withZone(ZoneOffset.UTC);

    @Inject
    private HistoryService historyService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Boolean.TRUE.equals(request.getAttribute(ControllerServlet.INTERNAL_ATTRIBUTE))) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Long userId = Security.userId(request);
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        HistoryFilter filter;
        try {
            filter = readFilter(request);
        } catch (IllegalArgumentException e) {
            ApiErrors.write(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }

        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"history-" + FILE_TIME.format(Instant.now()) + ".csv\"");

        PrintWriter out = response.getWriter();
        out.write('\uFEFF');
        out.print("id,x,y,r,hit,area_version,created_at,duration_micros\r\n");

        AtomicInteger counter = new AtomicInteger();
        historyService.forEachRow(userId, filter, row -> {
            out.print(toCsvRow(row));
            out.print("\r\n");
            if (counter.incrementAndGet() % 100 == 0) {
                out.flush();
            }
        });
        out.flush();
    }

    private static HistoryFilter readFilter(HttpServletRequest request) {
        HistoryFilter filter = new HistoryFilter();

        String hit = request.getParameter("hit");
        if (hit != null && !hit.isBlank()) {
            if ("HIT".equalsIgnoreCase(hit)) {
                filter.setHit(Boolean.TRUE);
            } else if ("MISS".equalsIgnoreCase(hit)) {
                filter.setHit(Boolean.FALSE);
            } else {
                throw new IllegalArgumentException("hit должен быть HIT или MISS");
            }
        }

        String versionId = request.getParameter("versionId");
        if (versionId != null && !versionId.isBlank()) {
            try {
                filter.setVersionId(Long.parseLong(versionId));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Некорректный versionId");
            }
        }

        filter.setFrom(readDateTime(request.getParameter("from"), "from"));
        filter.setTo(readDateTime(request.getParameter("to"), "to"));
        return filter;
    }

    private static Instant readDateTime(String value, String name) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Некорректное значение " + name + ", ожидается ISO-8601");
        }
    }

    private static String toCsvRow(HistoryRow row) {
        return row.getId() + ","
                + row.getX() + ","
                + row.getY() + ","
                + row.getR() + ","
                + row.isHit() + ","
                + row.getVersionNo() + ","
                + row.getCreatedAt() + ","
                + row.getDurationMicros();
    }
}
