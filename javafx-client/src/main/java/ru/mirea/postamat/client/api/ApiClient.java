package ru.mirea.postamat.client.api;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;

public final class ApiClient {
    public static final String BASE_URL = System.getProperty("api.base", "http://localhost:8080");
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private static String token;

    public static void setToken(String t) { token = t; }
    public static String getToken() { return token; }
    public static ObjectMapper mapper() { return MAPPER; }

    public static <T> T get(String path, Class<T> type) {
        return send("GET", path, null, type);
    }
    public static <T> T post(String path, Object body, Class<T> type) {
        return send("POST", path, body, type);
    }
    public static <T> T put(String path, Object body, Class<T> type) {
        return send("PUT", path, body, type);
    }
    public static void delete(String path) {
        send("DELETE", path, null, Void.class);
    }

    public static String getRaw(String path) {
        try {
            HttpRequest.Builder rb = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + path))
                    .timeout(Duration.ofSeconds(30))
                    .header("Accept", "application/json");
            if (token != null) rb.header("Authorization", "Bearer " + token);
            HttpResponse<String> resp = HTTP.send(rb.GET().build(), HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) throw new ApiException(resp.statusCode(), resp.body());
            return resp.body();
        } catch (ApiException e) { throw e; }
        catch (Exception e) { throw new ApiException(0, e.getMessage()); }
    }

    private static <T> T send(String method, String path, Object body, Class<T> type) {
        try {
            HttpRequest.Builder rb = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + path))
                    .timeout(Duration.ofSeconds(30))
                    .header("Accept", "application/json");
            if (token != null) rb.header("Authorization", "Bearer " + token);
            if (body != null) {
                rb.header("Content-Type", "application/json");
                rb.method(method, HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body)));
            } else {
                rb.method(method, HttpRequest.BodyPublishers.noBody());
            }
            HttpResponse<String> resp = HTTP.send(rb.build(), HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                String msg = resp.body();
                try {
                    var node = MAPPER.readTree(msg);
                    if (node.has("error")) msg = node.get("error").asText();
                } catch (Exception ignored) {}
                throw new ApiException(resp.statusCode(), msg);
            }
            if (type == Void.class || resp.body() == null || resp.body().isBlank()) return null;
            return MAPPER.readValue(resp.body(), type);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(0, "Ошибка соединения с сервером: " + e.getMessage());
        }
    }

    private ApiClient() {}
}