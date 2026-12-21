package shelter.web;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import shelter.database.Json;
import shelter.model.User;

// Wraps one HTTP exchange with the helpers the route handlers need:
// JSON body parsing, path/query parameters, the logged-in user, and
// JSON responses with cookies and CORS headers.
public class Ctx {
    private final HttpExchange exchange;
    private final Sessions sessions;
    private final Map<String, String> pathParams = new HashMap<>();

    Ctx(HttpExchange exchange, Sessions sessions) {
        this.exchange = exchange;
        this.sessions = sessions;
    }

    Ctx pathParam(String name, String value) {
        pathParams.put(name, value);
        return this;
    }

    public String path(String name) {
        return pathParams.get(name);
    }

    public String method() {
        return exchange.getRequestMethod().toUpperCase();
    }

    public String path() {
        return exchange.getRequestURI().getPath();
    }

    public int pathInt(String name) {
        try {
            return Integer.parseInt(pathParams.get(name));
        } catch (NumberFormatException exception) {
            throw ApiError.notFound("Not found.");
        }
    }

    public String query(String name) {
        String rawQuery = exchange.getRequestURI().getRawQuery();
        if (rawQuery == null) {
            return "";
        }
        for (String pair : rawQuery.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts[0].equals(name) && parts.length > 1) {
                return urlDecode(parts[1]);
            }
        }
        return "";
    }

    private static String urlDecode(String value) {
        return java.net.URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    // Parses the JSON request body into a Map. An empty body gives an empty Map.
    @SuppressWarnings("unchecked")
    public Map<String, Object> body() {
        String text = readBody();
        if (text.isBlank()) {
            return new LinkedHashMap<>();
        }
        try {
            Object parsed = Json.parse(text);
            if (parsed instanceof Map) {
                return (Map<String, Object>) parsed;
            }
        } catch (RuntimeException exception) {
            throw new ApiError(400, "Request body must be valid JSON.");
        }
        throw new ApiError(400, "Request body must be a JSON object.");
    }

    private String readBody() {
        try {
            return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new ApiError(400, "Could not read the request body.");
        }
    }

    public String cookie(String name) {
        String header = exchange.getRequestHeaders().getFirst("Cookie");
        if (header == null) {
            return null;
        }
        for (String pair : header.split(";")) {
            String[] parts = pair.trim().split("=", 2);
            if (parts[0].equals(name) && parts.length > 1) {
                return parts[1];
            }
        }
        return null;
    }

    // The logged-in user, or null for public endpoints.
    public User userOrNull() {
        return sessions.find(cookie(Sessions.COOKIE_NAME));
    }

    // The logged-in user; every authenticated endpoint must call this.
    public User user() {
        User user = userOrNull();
        if (user == null) {
            throw ApiError.unauthorized("Please log in.");
        }
        return user;
    }

    public void requireAdmin() {
        if (!"Admin".equals(user().getRole())) {
            throw ApiError.forbidden("Admin access required.");
        }
    }

    public void json(int status, Object data) {
        try {
            String body = Json.write(data);
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            WebServer.cors(exchange);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        } catch (IOException exception) {
            // The client went away; nothing useful can be sent anymore.
        }
    }

    public void ok(Object data) {
        json(200, data);
    }

    public void created(Object data) {
        json(201, data);
    }

    public void error(int status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", message);
        json(status, body);
    }

    public void cookieValue(String name, String value, long maxAgeSeconds) {
        String cookie = name + "=" + value + "; Path=/; HttpOnly; SameSite=Lax; Max-Age=" + maxAgeSeconds;
        exchange.getResponseHeaders().add("Set-Cookie", cookie);
    }
}
