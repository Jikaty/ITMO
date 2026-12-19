package ru.itmo.lab3.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AreaDto implements java.io.Serializable {

    private long id;
    private int versionNo;
    private double offsetX;
    private double offsetY;
    private double rotationDeg;
}
