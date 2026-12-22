package com.ragcourse.bootcamp.bdd.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import org.springframework.core.env.Environment;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * A small black-box HTTP client for the scenarios. It talks real HTTP, so the same steps
 * work against this JVM's server or against any container named by {@code BOOTCAMP_BASE_URL}.
 */
public class ApiClient {

    /** A captured response plus the request body that produced it. */
    public record ApiResponse(int status, java.net.http.HttpHeaders headers, String body, String requestBody,
            JsonMapper mapper) {

        public JsonNode json() {
            return mapper.readTree(body);
        }

        public JsonNode requestJson() {
            return mapper.readTree(requestBody);
        }

        public String contentType() {
            return headers.firstValue("content-type").orElse("");
        }
    }

    /*
     * HTTP/1.1 on purpose: the JDK client defaults to HTTP/2 and, over plain http://, tries an
     * "Upgrade: h2c" handshake. Some servers (e.g. uvicorn) reject or mishandle that upgrade on
     * requests with a body, so black-box tests against other stacks would fail spuriously.
     */
    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final Environment environment;
    private final JsonMapper mapper;

    public ApiClient(Environment environment, JsonMapper mapper) {
        this.environment = environment;
        this.mapper = mapper;
    }

    public String baseUrl() {
        String external = System.getenv("BOOTCAMP_BASE_URL");
        if (external != null && !external.isBlank()) {
            return external.replaceAll("/+$", "");
        }
        return "http://localhost:" + environment.getRequiredProperty("local.server.port");
    }

    public ApiResponse get(String path) {
        return send(HttpRequest.newBuilder(uri(path)).GET().build(), "");
    }

    public ApiResponse postJson(String path, Object body) {
        String json = mapper.writeValueAsString(body);
        return send(jsonPost(path, json).build(), json);
    }

    /** POSTs and returns the raw response lines of a text/event-stream body. */
    public HttpResponse<java.util.stream.Stream<String>> postForEventStream(String path, Object body) {
        HttpRequest request = jsonPost(path, mapper.writeValueAsString(body)).header("Accept", "text/event-stream").build();
        try {
            return http.send(request, HttpResponse.BodyHandlers.ofLines());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    public List<String> eventStreamLines(String path, Object body) {
        HttpResponse<java.util.stream.Stream<String>> response = postForEventStream(path, body);
        if (response.statusCode() != 200) {
            throw new AssertionError("expected 200 from " + path + " but got " + response.statusCode());
        }
        try (java.util.stream.Stream<String> lines = response.body()) {
            return lines.toList();
        }
    }

    private HttpRequest.Builder jsonPost(String path, String json) {
        return HttpRequest.newBuilder(uri(path)).timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
    }

    private URI uri(String path) {
        return URI.create(baseUrl() + path);
    }

    private ApiResponse send(HttpRequest request, String requestBody) {
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            return new ApiResponse(response.statusCode(), response.headers(), response.body(), requestBody, mapper);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
