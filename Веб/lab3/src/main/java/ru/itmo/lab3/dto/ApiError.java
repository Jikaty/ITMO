package ru.itmo.lab3.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
public class ApiError implements Serializable {

    private boolean ok = false;
    private String error;

    public ApiError(String error) {
        this.error = error;
    }
}

