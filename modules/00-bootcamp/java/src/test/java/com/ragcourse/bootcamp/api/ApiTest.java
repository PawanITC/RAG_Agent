package com.ragcourse.bootcamp.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** API-level tests: status codes, problem details, headers. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiTest {

    @Autowired
    private MockMvcTester mvc;

    private MvcTestResult post(String path, String json) {
        return mvc.post().uri(path).contentType(MediaType.APPLICATION_JSON).content(json).exchange();
    }

    static void assertProblem(MvcTestResult result, int status) {
        assertThat(result).hasStatus(status);
        assertThat(result).hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(result).bodyJson().extractingPath("$.status").asNumber().isEqualTo(status);
        // Spring omits "type" when it is "about:blank"; RFC 9457 defines absence to mean exactly that.
        assertThat(result).bodyJson().doesNotHavePath("$.type");
        assertThat(result).bodyJson().hasPath("$.title");
    }

    @Test
    void healthReportsUp() {
        MvcTestResult result = mvc.get().uri("/health").exchange();
        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.status").asString().isEqualTo("UP");
    }

    @Test
    void requestIdIsGeneratedOrEchoed() {
        assertThat(mvc.get().uri("/health").exchange()).headers().hasHeaderSatisfying("X-Request-ID",
                values -> assertThat(values.getFirst()).hasSize(32));
        assertThat(mvc.get().uri("/health").header("X-Request-ID", "abc-123").exchange())
                .headers().hasValue("X-Request-ID", "abc-123");
        assertThat(mvc.get().uri("/health").header("X-Request-ID", "bad id").exchange())
                .headers().hasHeaderSatisfying("X-Request-ID", v -> assertThat(v.getFirst()).isNotEqualTo("bad id"));
    }

    @Test
    void chatReturnsReply() {
        MvcTestResult result = post("/chat", "{\"message\": \"hi\", \"system\": \"be nice\"}");
        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().isLenientlyEqualTo("{\"reply\":\"Echo: hi\",\"provider\":\"fake\",\"model\":\"fake-echo\"}");
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"message\": \"   \"}", "{\"message\": \"\"}", "{}"})
    void invalidChatRequestsReturnProblemDetails(String body) {
        MvcTestResult result = post("/chat", body);
        assertProblem(result, 422);
        assertThat(result).bodyJson().extractingPath("$.instance").asString().isEqualTo("/chat");
        assertThat(result).bodyJson().extractingPath("$.errors").asArray().isNotEmpty();
    }

    @Test
    void malformedJsonIsRejected() {
        assertProblem(post("/chat", "{not json"), 422);
    }

    @Test
    void batchValidation() {
        assertProblem(post("/chat/batch", "{\"messages\": []}"), 422);
        assertProblem(post("/chat/batch", "{\"messages\": [\"a\"], \"max_concurrency\": 0}"), 422);
        assertProblem(post("/chat/batch", "{\"messages\": [\"\"]}"), 422);
    }

    @Test
    void similarityAndDomainValidation() {
        assertThat(post("/vectors/similarity", "{\"a\":[1,2,3],\"b\":[4,5,6],\"metric\":\"dot\"}"))
                .bodyJson().isLenientlyEqualTo("{\"metric\":\"dot\",\"value\":32.0}");
        assertThat(post("/vectors/similarity", "{\"a\":[1,0],\"b\":[1,0]}"))
                .bodyJson().extractingPath("$.metric").asString().isEqualTo("cosine");
        assertProblem(post("/vectors/similarity", "{\"a\":[1],\"b\":[1],\"metric\":\"manhattan\"}"), 422);
        MvcTestResult mismatch = post("/vectors/similarity", "{\"a\":[1],\"b\":[1,2]}");
        assertProblem(mismatch, 422);
        assertThat(mismatch).bodyJson().extractingPath("$.detail").asString().contains("same dimension");
    }

    @Test
    void bootstrapEndpoint() {
        MvcTestResult result = post("/statistics/bootstrap-ci", "{\"values\":[1,2,3,4],\"seed\":1,\"resamples\":500}");
        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.mean").asNumber().isEqualTo(2.5);
        assertThat(result).bodyJson().extractingPath("$.confidence").asNumber().isEqualTo(0.95);
        assertThat(result).bodyJson().extractingPath("$.resamples").asNumber().isEqualTo(500);
    }
}
