package com.beautysalon.client.api;

import com.beautysalon.client.model.UserInfo;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ApiClient {

    private final HttpClient httpClient;
    private final Gson gson;
    private final String baseUrl;

    private String authorizationHeader;

    public ApiClient() {
        String url = System.getenv("BEAUTY_API_URL");

        if (url == null || url.isBlank()) {
            url = "http://localhost:8080";
        }

        this.baseUrl = url.replaceAll("/+$", "");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();
    }

    // Authenticate user through Spring Security.
    public UserInfo login(String username, char[] password)
            throws IOException, InterruptedException {

        byte[] credentials = (username + ":" + new String(password))
                .getBytes(StandardCharsets.UTF_8);

        String auth = "Basic " + Base64.getEncoder().encodeToString(credentials);
        Arrays.fill(credentials, (byte) 0);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/auth/me"))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", auth)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        if (response.statusCode() == 401) {
            authorizationHeader = null;
            throw new SecurityException("Неверный логин или пароль.");
        }

        if (response.statusCode() == 403) {
            authorizationHeader = null;
            throw new SecurityException("Доступ запрещён.");
        }

        checkResponse(response);

        UserInfo user = gson.fromJson(response.body(), UserInfo.class);
        if (user == null || user.getRoles() == null) {
            throw new IOException("Сервер вернул некорректные данные пользователя.");
        }

        authorizationHeader = auth;
        return user;
    }

    // Register a new client without requiring authentication.
    public void register(
            String login,
            char[] password,
            String fullName,
            String phone) throws IOException, InterruptedException {

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("login", login);
        data.put("password", new String(password));
        data.put("fullName", fullName);
        data.put("phone", phone == null || phone.isBlank() ? null : phone);

        sendRequest("POST", "/api/auth/register", data, false);
    }

    // Get a list of objects from the server.
    public List<Map<String, Object>> getList(String path)
            throws IOException, InterruptedException {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .GET();

        addAuthorization(builder);

        HttpResponse<String> response = httpClient.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        checkResponse(response);

        Type type = new TypeToken<List<Map<String, Object>>>() {}.getType();
        List<Map<String, Object>> result = gson.fromJson(response.body(), type);
        return result == null ? List.of() : result;
    }

    // Create an object.
    public void post(String path, Object data)
            throws IOException, InterruptedException {
        sendRequest("POST", path, data, true);
    }

    // Update an object.
    public void put(String path, Object data)
            throws IOException, InterruptedException {
        sendRequest("PUT", path, data, true);
    }

    // Delete or deactivate an object.
    public void delete(String path)
            throws IOException, InterruptedException {
        sendRequest("DELETE", path, null, true);
    }

    private void sendRequest(
            String method,
            String path,
            Object data,
            boolean useAuthorization)
            throws IOException, InterruptedException {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json");

        if (data != null) {
            builder.header("Content-Type", "application/json; charset=UTF-8")
                    .method(method, HttpRequest.BodyPublishers.ofString(
                            gson.toJson(data), StandardCharsets.UTF_8
                    ));
        } else {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        }

        if (useAuthorization) {
            addAuthorization(builder);
        }

        HttpResponse<String> response = httpClient.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        checkResponse(response);
    }

    private void addAuthorization(HttpRequest.Builder builder) {
        if (authorizationHeader != null && !authorizationHeader.isBlank()) {
            builder.header("Authorization", authorizationHeader);
        }
    }

    private void checkResponse(HttpResponse<String> response) throws IOException {
        int status = response.statusCode();

        if (status == 401) {
            throw new SecurityException("Необходимо войти в аккаунт.");
        }

        if (status == 403) {
            throw new SecurityException("Недостаточно прав доступа.");
        }

        if (status < 200 || status >= 300) {
            String message = extractError(response.body());
            throw new IOException("Ошибка сервера (" + status + "): " + message);
        }
    }

    private String extractError(String body) {
        if (body == null || body.isBlank()) {
            return "Сервер не вернул описание ошибки.";
        }

        try {
            JsonObject json = gson.fromJson(body, JsonObject.class);
            if (json != null && json.has("error") && !json.get("error").isJsonNull()) {
                return json.get("error").getAsString();
            }
            if (json != null && json.has("message") && !json.get("message").isJsonNull()) {
                return json.get("message").getAsString();
            }
        } catch (Exception ignored) {
            // Return the original response when it is not JSON.
        }

        return body.length() > 300 ? body.substring(0, 300) : body;
    }

    public String getAuthorizationHeader() {
        return authorizationHeader;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void logout() {
        authorizationHeader = null;
    }
}
