package com.ragcourse.bootcamp.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.ragcourse.bootcamp.bdd.support.ApiClient.ApiResponse;
import com.ragcourse.bootcamp.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;

public class CommonSteps {

    private final ScenarioContext context;

    public CommonSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("the request is rejected as invalid")
    public void theRequestIsRejectedAsInvalid() {
        ApiResponse response = context.response();
        assertThat(response.status()).as(response.body()).isEqualTo(422);
        assertThat(response.contentType()).startsWith("application/problem+json");
        assertThat(response.json().get("status").asInt()).isEqualTo(422);
    }
}
