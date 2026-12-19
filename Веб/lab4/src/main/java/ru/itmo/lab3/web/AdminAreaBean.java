package ru.itmo.lab3.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.OptimisticLockException;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import ru.itmo.lab3.auth.CurrentUser;
import ru.itmo.lab3.entity.AreaDraft;
import ru.itmo.lab3.entity.AreaVersion;
import ru.itmo.lab3.service.AreaService;

import java.io.Serializable;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("adminAreaBean")
@ViewScoped
public class AdminAreaBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(AdminAreaBean.class.getName());

    @Inject
    private AreaService areaService;

    @Inject
    private CurrentUser currentUser;

    @NotNull
    @DecimalMin(value = "-20", message = "Смещение X должно быть не меньше -20")
    @DecimalMax(value = "20", message = "Смещение X должно быть не больше 20")
    @Getter
    @Setter
    private Double offsetX = 0.0;

    @NotNull
    @DecimalMin(value = "-20", message = "Смещение Y должно быть не меньше -20")
    @DecimalMax(value = "20", message = "Смещение Y должно быть не больше 20")
    @Getter
    @Setter
    private Double offsetY = 0.0;

    @NotNull
    @DecimalMin(value = "-360", message = "Поворот должен быть не меньше -360")
    @DecimalMax(value = "360", message = "Поворот должен быть не больше 360")
    @Getter
    @Setter
    private Double rotationDeg = 0.0;

    @Getter
    private long draftVersion;
    @Getter
    private List<AreaVersion> versions = List.of();
    @Getter
    private String message;
    @Getter
    private String error;

    @PostConstruct
    public void init() {
        try {
            load();
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Не удалось загрузить черновик области", e);
            error = "Не удалось загрузить черновик: " + e.getMessage();
        }
    }

    private void load() {
        AreaDraft draft = areaService.getDraft();
        offsetX = draft.getOffsetX();
        offsetY = draft.getOffsetY();
        rotationDeg = draft.getRotationDeg();
        draftVersion = draft.getLockVersion();
        versions = areaService.getPublishedVersions();
    }

    public void reload() {
        message = null;
        error = null;
        try {
            load();
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Не удалось перезагрузить черновик", e);
            error = "Не удалось перезагрузить черновик: " + e.getMessage();
        }
    }

    public void save() {
        message = null;
        error = null;
        try {
            AreaDraft draft = areaService.saveDraft(
                    draftVersion, offsetX, offsetY, rotationDeg, currentUser.getUsername());
            draftVersion = draft.getLockVersion();
            versions = areaService.getPublishedVersions();
            message = "Черновик сохранён (версия " + draftVersion + ")";
        } catch (OptimisticLockException e) {
            error = e.getMessage();
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Ошибка сохранения черновика", e);
            error = "Ошибка сохранения: " + e.getMessage();
        }
    }

    public void publish() {
        message = null;
        error = null;
        try {
            AreaVersion version = areaService.publish(
                    draftVersion, offsetX, offsetY, rotationDeg, currentUser.getUsername());
            load();
            message = "Опубликована неизменяемая версия " + version.getVersionNo();
        } catch (OptimisticLockException e) {
            error = e.getMessage();
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Ошибка публикации области", e);
            error = "Ошибка публикации: " + e.getMessage();
        }
    }
}
