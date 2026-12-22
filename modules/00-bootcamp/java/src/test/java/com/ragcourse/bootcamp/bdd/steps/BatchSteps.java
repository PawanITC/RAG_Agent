package com.ragcourse.bootcamp.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.ragcourse.bootcamp.bdd.support.ApiClient;
import com.ragcourse.bootcamp.bdd.support.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import tools.jackson.databind.JsonNode;

public class BatchSteps {

    private final ApiClient api;
    private final ScenarioContext context;

    public BatchSteps(ApiClient api, ScenarioContext context) {
        this.api = api;
        this.context = context;
    }

    @When("I send a batch of chat messages with concurrency {int}:")
    public void iSendABatch(int concurrency, DataTable table) {
        List<String> messages = table.asMaps().stream().map(row -> row.get("message")).toList();
        context.response(api.postJson("/chat/batch", Map.of("messages", messages, "max_concurrency", concurrency)));
    }

    @Then("the batch results are:")
    public void theBatchResultsAre(DataTable table) {
        assertThat(context.response().status()).as(context.response().body()).isEqualTo(200);
        List<Map<String, String>> expected = table.asMaps();
        JsonNode actual = context.response().json().get("results");
        assertThat(actual.size()).isEqualTo(expected.size());
        for (int i = 0; i < expected.size(); i++) {
            Map<String, String> want = expected.get(i);
            JsonNode got = actual.get(i);
            assertThat(got.get("index").asInt()).isEqualTo(Integer.parseInt(want.get("index")));
            assertThat(got.get("status").asString()).isEqualTo(want.get("status"));
            // Empty Gherkin cells arrive as null; a failed item has a null reply.
            String reply = got.get("reply").isNull() ? "" : got.get("reply").asString();
            assertThat(reply).isEqualTo(Objects.requireNonNullElse(want.get("reply"), ""));
            assertThat(got.get("attempts").asInt()).isEqualTo(Integer.parseInt(want.get("attempts")));
        }
    }
}
