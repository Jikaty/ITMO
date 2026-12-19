package ru.itmo.lab3.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import ru.itmo.lab3.dto.AreaDto;
import ru.itmo.lab3.dto.CheckRequest;
import ru.itmo.lab3.dto.CheckResponse;
import ru.itmo.lab3.dto.PointDto;
import ru.itmo.lab3.dto.ResultDto;
import ru.itmo.lab3.entity.AreaVersion;
import ru.itmo.lab3.entity.CheckResult;
import ru.itmo.lab3.entity.IdempotencyRecord;
import ru.itmo.lab3.entity.User;
import ru.itmo.lab3.util.Hash;
import ru.itmo.lab3.util.Json;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class CheckService {

    public static final int MAX_BATCH_SIZE = 500;

    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;

    @Inject
    private AreaService areaService;

    @Inject
    private Validator validator;

    @Inject
    private Event<HistoryChanged> historyChanged;

    @Transactional
    public CheckResponse check(long userId, CheckRequest request, String idempotencyKey) {
        List<PointDto> points = request.toPointList();
        if (points.size() > MAX_BATCH_SIZE) {
            throw new IllegalArgumentException(
                    "Пакет содержит " + points.size() + " точек, максимум " + MAX_BATCH_SIZE);
        }
        validate(points);

        User user = em.find(User.class, userId);
        if (user == null) {
            throw new IllegalStateException("Пользователь не найден: " + userId);
        }

        AreaVersion area = areaService.getCurrentVersion();
        String batchId = UUID.randomUUID().toString();
        Instant createdAt = Instant.now();
        List<ResultDto> results = new ArrayList<>(points.size());

        for (PointDto point : points) {
            long start = System.nanoTime();
            boolean hit = areaService.isHit(point.getX(), point.getY(), point.getR(), area);
            long durationMicros = Math.max(0L, (System.nanoTime() - start) / 1_000L);
            results.add(new ResultDto(
                    point.getX(),
                    point.getY(),
                    point.getR(),
                    hit,
                    createdAt.toString(),
                    durationMicros,
                    area.getId(),
                    area.getVersionNo()
            ));
        }

        AreaDto areaDto = new AreaDto(area.getId(), area.getVersionNo(),
                area.getOffsetX(), area.getOffsetY(), area.getRotationDeg());
        CheckResponse response = new CheckResponse(batchId, areaDto, results);
        String responseJson = Json.write(response);

        String key = idempotencyKey == null ? null : idempotencyKey.trim();
        if (key != null && !key.isEmpty()) {
            if (key.length() > 128) {
                throw new IllegalArgumentException("Idempotency-Key длиннее 128 символов");
            }
            String requestHash = Hash.sha256(sortedPointText(points));
            boolean inserted = trySaveRequestKey(userId, key, requestHash, responseJson);
            if (!inserted) {
                return getSavedResponse(userId, key, requestHash);
            }
        }

        UUID batchUuid = UUID.fromString(batchId);
        for (ResultDto result : results) {
            em.persist(new CheckResult(
                    user,
                    area,
                    result.getX(),
                    result.getY(),
                    result.getR(),
                    result.isHit(),
                    createdAt,
                    result.getDurationMicros(),
                    batchUuid
            ));
        }

        historyChanged.fire(new HistoryChanged(userId));
        return response;
    }

    private void validate(List<PointDto> points) {
        for (int i = 0; i < points.size(); i++) {
            PointDto point = points.get(i);
            if (point == null) {
                throw new IllegalArgumentException("Точка #" + (i + 1) + ": пустой объект");
            }
            Set<ConstraintViolation<PointDto>> violations = validator.validate(point);
            if (!violations.isEmpty()) {
                String details = violations.stream()
                        .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                        .sorted()
                        .collect(Collectors.joining("; "));
                throw new IllegalArgumentException("Точка #" + (i + 1) + ": " + details);
            }
        }
    }

    private boolean trySaveRequestKey(long userId, String key, String hash, String responseJson) {
        List<?> inserted = em.createNativeQuery(
                        "insert into idempotency_record "
                                + "(user_id, idem_key, request_hash, response_json, created_at) "
                                + "values (:userId, :key, :hash, :json, now()) "
                                + "on conflict (user_id, idem_key) do nothing returning id")
                .setParameter("userId", userId)
                .setParameter("key", key)
                .setParameter("hash", hash)
                .setParameter("json", responseJson)
                .getResultList();
        return !inserted.isEmpty();
    }

    private CheckResponse getSavedResponse(long userId, String key, String requestHash) {
        List<IdempotencyRecord> records = em.createQuery(
                        "select r from IdempotencyRecord r where r.user.id = :userId and r.key = :key",
                        IdempotencyRecord.class)
                .setParameter("userId", userId)
                .setParameter("key", key)
                .setMaxResults(1)
                .getResultList();
        if (records.isEmpty()) {
            throw new EntityExistsException(
                    "Запрос с этим Idempotency-Key ещё выполняется, повторите попытку");
        }
        IdempotencyRecord record = records.get(0);
        if (!record.getRequestHash().equals(requestHash)) {
            throw new EntityExistsException(
                    "Idempotency-Key уже использован с другим содержимым запроса");
        }
        return Json.read(record.getResponseJson(), CheckResponse.class);
    }

    private static String sortedPointText(List<PointDto> points) {
        return points.stream()
                .map(p -> p.getX() + "," + p.getY() + "," + p.getR())
                .sorted()
                .collect(Collectors.joining(";"));
    }
}
