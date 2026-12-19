package ru.itmo.lab3.api;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/*")
public class ControllerServlet extends HttpServlet {

    public static final String INTERNAL_ATTRIBUTE = "lab3.internal";

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null || path.isEmpty()) {
            ApiErrors.write(response, HttpServletResponse.SC_NOT_FOUND, "Неизвестный API-метод");
            return;
        }
        while (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }

        switch (path) {
            case "/check" -> {
                if (!"POST".equalsIgnoreCase(request.getMethod())) {
                    methodNotAllowed(response, "POST");
                    return;
                }
                forward(request, response, "/internal/check");
            }
            case "/history/export" -> {
                if (!"GET".equalsIgnoreCase(request.getMethod())) {
                    methodNotAllowed(response, "GET");
                    return;
                }
                forward(request, response, "/internal/export");
            }
            default -> ApiErrors.write(response, HttpServletResponse.SC_NOT_FOUND,
                    "Неизвестный API-метод: " + path);
        }
    }

    private static void forward(HttpServletRequest request, HttpServletResponse response, String target)
            throws ServletException, IOException {
        request.setAttribute(INTERNAL_ATTRIBUTE, Boolean.TRUE);
        RequestDispatcher dispatcher = request.getRequestDispatcher(target);
        dispatcher.forward(request, response);
    }

    private static void methodNotAllowed(HttpServletResponse response, String allow) throws IOException {
        response.setHeader("Allow", allow);
        ApiErrors.write(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Метод не поддерживается, используйте " + allow);
    }
}
