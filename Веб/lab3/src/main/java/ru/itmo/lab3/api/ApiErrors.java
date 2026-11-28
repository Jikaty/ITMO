package ru.itmo.lab3.api;

import ru.itmo.lab3.dto.ApiError;
import ru.itmo.lab3.util.Json;


import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

final class ApiErrors {

    private ApiErrors() {
    }

    static void write(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        Json.write(new ApiError(message), response.getWriter());
    }
}
