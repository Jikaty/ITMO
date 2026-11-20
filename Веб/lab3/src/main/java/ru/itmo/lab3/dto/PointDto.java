package ru.itmo.lab3.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.itmo.lab3.validation.AllowedR;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PointDto implements java.io.Serializable {

    @NotNull(message = "x обязателен")
    @Min(value = -4, message = "x должен быть не меньше -4")
    @Max(value = 4, message = "x должен быть не больше 4")
    private Integer x;

    @NotNull(message = "y обязателен")
    @DecimalMin(value = "-3", inclusive = false, message = "y должен быть больше -3")
    @DecimalMax(value = "5", inclusive = false, message = "y должен быть меньше 5")
    private Double y;

    @NotNull(message = "r обязателен")
    @AllowedR
    private Double r;
}
