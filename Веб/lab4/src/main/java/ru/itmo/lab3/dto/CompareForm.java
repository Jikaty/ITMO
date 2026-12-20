package ru.itmo.lab3.dto;


import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import ru.itmo.lab3.validation.AllowedR;

@Getter
@Setter
public class CompareForm {

    @NotNull
    private Long versionAId;

    @NotNull
    private Long versionBId;

    @NotNull
    @AllowedR
    private Double radius;

}
