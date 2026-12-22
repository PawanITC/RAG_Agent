package com.ragcourse.bootcamp.bdd.support;

/** State shared between the steps of one scenario (and only that scenario). */
public class ScenarioContext {

    private ApiClient.ApiResponse response;
    private SseParser.Result stream;

    public ApiClient.ApiResponse response() {
        if (response == null) {
            throw new IllegalStateException("no request has been sent in this scenario");
        }
        return response;
    }

    public void response(ApiClient.ApiResponse response) {
        this.response = response;
    }

    public SseParser.Result stream() {
        if (stream == null) {
            throw new IllegalStateException("no stream has been received in this scenario");
        }
        return stream;
    }

    public void stream(SseParser.Result stream) {
        this.stream = stream;
    }
}
