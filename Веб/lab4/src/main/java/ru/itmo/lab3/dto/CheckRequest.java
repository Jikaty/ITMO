package ru.itmo.lab3.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CheckRequest implements java.io.Serializable {

    private Integer x;
    private Double y;
    private Double r;
    private List<PointDto> points;

    public CheckRequest(Integer x, Double y, Double r) {
        this.x = x;
        this.y = y;
        this.r = r;
    }

    public List<PointDto> toPointList() {
        if (points != null && !points.isEmpty()) {
            return points;
        }
        if (x != null || y != null || r != null) {
            return Collections.singletonList(new PointDto(x, y, r));
        }
        throw new IllegalArgumentException("Пустой запрос: укажите x, y, r или массив точек");
    }
}
