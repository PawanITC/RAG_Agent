package com.ragcourse.bootcamp.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.ragcourse.bootcamp.bdd.support.ApiClient;
import com.ragcourse.bootcamp.bdd.support.ScenarioContext;
import com.ragcourse.bootcamp.bdd.support.SseParser;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;
import tools.jackson.databind.json.JsonMapper;

public class ChatSteps {

    private final ApiClient api;
    private final ScenarioContext context;
    private final JsonMapper mapper;

    public ChatSteps(ApiClient api, ScenarioContext context, JsonMapper mapper) {
        this.api = api;
        this.context = context;
        this.mapper = mapper;
    }

    @When("I send the chat message {string}")
    public void iSendTheChatMessage(String message) {
        context.response(api.postJson("/chat", Map.of("message", message)));
    }

    @When("I send an empty chat message")
    public void iSendAnEmptyChatMessage() {
        iSendTheChatMessage("");
    }

    @Then("the reply is {string}")
    public void theReplyIs(String reply) {
        assertThat(context.response().status()).as(context.response().body()).isEqualTo(200);
        assertThat(context.response().json().get("reply").asString()).isEqualTo(reply);
    }

    @Then("the reply comes from provider {string}")
    public void theReplyComesFromProvider(String provider) {
        assertThat(context.response().json().get("provider").asString()).isEqualTo(provider);
    }

    @When("I stream the chat message {string}")
    public void iStreamTheChatMessage(String message) {
        SseParser.Result result = SseParser.parseChatStream(
                api.eventStreamLines("/chat/stream", Map.of("message", message)), mapper);
        assertThat(result.done()).as("stream finished cleanly (error=%s)", result.error()).isTrue();
        context.stream(result);
    }

    @Then("I receive more than {int} chunk")
    public void iReceiveMoreThanChunk(int count) {
        assertThat(context.stream().deltas()).hasSizeGreaterThan(count);
    }

    @Then("the chunks join to {string}")
    public void theChunksJoinTo(String text) {
        assertThat(String.join("", context.stream().deltas())).isEqualTo(text);
    }
}
