package ru.itmo.lab3.api;

import jakarta.inject.Inject;
import jakarta.json.bind.JsonbException;
import jakarta.persistence.EntityExistsException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itmo.lab3.auth.Security;
import ru.itmo.lab3.dto.CheckRequest;
import ru.itmo.lab3.dto.CheckResponse;
import ru.itmo.lab3.service.CheckService;
import ru.itmo.lab3.util.Json;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;


@WebServlet("/internal/check")
public class AreaCheckServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AreaCheckServlet.class.getName());
    private static final long MAX_BODY_BYTES = 5L * 1024 * 1024;

    @Inject
    private CheckService checkService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!Boolean.TRUE.equals(request.getAttribute(ControllerServlet.INTERNAL_ATTRIBUTE))) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Long userId = Security.userId(request);
        if (userId == null) {
            ApiErrors.write(response, HttpServletResponse.SC_UNAUTHORIZED, "Требуется аутентификация");
            return;
        }

        long contentLength = request.getContentLengthLong();
        if (contentLength > MAX_BODY_BYTES) {
            ApiErrors.write(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "Тело запроса слишком большое");
            return;
        }

        try {
            byte[] raw = request.getInputStream().readNBytes((int) MAX_BODY_BYTES + 1);
            if (raw.length > MAX_BODY_BYTES) {
                ApiErrors.write(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                        "Тело запроса слишком большое");
                return;
            }
            CheckRequest body = Json.read(new ByteArrayInputStream(raw), CheckRequest.class);
            if (body == null) {
                throw new IllegalArgumentException("Пустое тело запроса");
            }
            CheckResponse result = checkService.check(
                    userId, body, request.getHeader("Idempotency-Key"));

            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json;charset=UTF-8");
            Json.write(result, response.getWriter());
        } catch (IllegalArgumentException e) {
            ApiErrors.write(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (EntityExistsException e) {
            ApiErrors.write(response, HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (JsonbException e) {
            ApiErrors.write(response, HttpServletResponse.SC_BAD_REQUEST, "Некорректный JSON");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Ошибка проверки точки", e);
            ApiErrors.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Внутренняя ошибка сервера");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Boolean.TRUE.equals(request.getAttribute(ControllerServlet.INTERNAL_ATTRIBUTE))) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setHeader("Allow", "POST");
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }
}
