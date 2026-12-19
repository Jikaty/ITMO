package ru.itmo.lab3.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResultDto implements java.io.Serializable {

    private int x;
    private double y;
    private double r;
    private boolean hit;
    private String createdAt;
    private long durationMicros;
    private long areaVersionId;
    private int areaVersionNo;
}
