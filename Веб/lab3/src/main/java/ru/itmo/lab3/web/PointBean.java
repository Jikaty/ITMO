package ru.itmo.lab3.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import ru.itmo.lab3.auth.CurrentUser;
import ru.itmo.lab3.dto.CheckRequest;
import ru.itmo.lab3.dto.CheckResponse;
import ru.itmo.lab3.dto.ResultDto;
import ru.itmo.lab3.entity.AreaVersion;
import ru.itmo.lab3.service.AreaService;
import ru.itmo.lab3.service.CheckService;
import ru.itmo.lab3.validation.AllowedR;

import java.io.Serializable;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Getter
@Setter
@Named("pointBean")
@ViewScoped
public class PointBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(PointBean.class.getName());

    @Inject
    private CheckService checkService;

    @Inject
    private AreaService areaService;

    @Inject
    private CurrentUser currentUser;

    @NotNull(message = "Выберите X")
    @Min(value = -4, message = "X должен быть от -4 до 4")
    @Max(value = 4, message = "X должен быть от -4 до 4")
    private Integer x = 0;

    @NotNull(message = "Введите Y")
    @DecimalMin(value = "-3", inclusive = false, message = "Y должен быть больше -3")
    @DecimalMax(value = "5", inclusive = false, message = "Y должен быть меньше 5")
    private Double y = 0.0;

    @NotNull(message = "Выберите R")
    @AllowedR
    private Double r = 1.0;

    private AreaVersion area;
    private ResultDto lastResult;
    private String message;
    private String error;

    @PostConstruct
    public void init() {
        try {
            area = areaService.getCurrentVersion();
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Не удалось загрузить версию области", e);
            error = "Не удалось загрузить область: " + e.getMessage();
        }
    }

    public void check() {
        error = null;
        message = null;
        try {
            if (currentUser.getId() <= 0) {
                error = "Сессия истекла, войдите заново";
                return;
            }
            CheckResponse response = checkService.check(
                    currentUser.getId(),
                    new CheckRequest(x, y, r),
                    null
            );
            area = areaService.getCurrentVersion();
            if (response.getResults() != null && !response.getResults().isEmpty()) {
                lastResult = response.getResults().get(0);
                message = lastResult.isHit()
                        ? "Точка попала в область"
                        : "Точка не попала в область";
            }
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Ошибка проверки точки", e);
            error = "Ошибка проверки: " + e.getMessage();
        }
    }

    public void checkFromCanvas() {
        check();
    }

    public List<Integer> getXValues() {
        return List.of(-4, -3, -2, -1, 0, 1, 2, 3, 4);
    }

    public List<Double> getRValues() {
        return List.of(1.0, 1.5, 2.0, 2.5, 3.0);
    }

}
