package ru.itmo.lab3.service;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PageResult<T> {

    private final List<T> content;
    private final long total;
    private final int page;
    private final int size;

    public int getTotalPages() {
        if (total == 0) {
            return 1;
        }
        return (int) ((total + size - 1) / size);
    }
}
