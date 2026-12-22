package com.ragcourse.bootcamp.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.ragcourse.bootcamp.bdd.support.ApiClient;
import com.ragcourse.bootcamp.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class HealthSteps {

    private final ApiClient api;
    private final ScenarioContext context;

    public HealthSteps(ApiClient api, ScenarioContext context) {
        this.api = api;
        this.context = context;
    }

    @When("I check the service health")
    public void iCheckTheServiceHealth() {
        context.response(api.get("/health"));
    }

    @Then("the service reports status {string}")
    public void theServiceReportsStatus(String status) {
        assertThat(context.response().status()).isEqualTo(200);
        assertThat(context.response().json().get("status").asString()).isEqualTo(status);
    }

    @Then("the response carries a request id")
    public void theResponseCarriesARequestId() {
        assertThat(context.response().headers().firstValue("x-request-id")).isPresent().get().asString().isNotBlank();
    }
}
