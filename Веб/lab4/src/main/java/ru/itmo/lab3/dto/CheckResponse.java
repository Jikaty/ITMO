package ru.itmo.lab3.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CheckResponse implements java.io.Serializable {

    private boolean ok = true;
    private String batchId;
    private AreaDto area;
    private List<ResultDto> results;

    public CheckResponse(String batchId, AreaDto area, List<ResultDto> results) {
        this.batchId = batchId;
        this.area = area;
        this.results = results;
    }
}
