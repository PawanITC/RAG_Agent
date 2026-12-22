package com.ragcourse.bootcamp.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.ragcourse.bootcamp.bdd.support.ApiClient;
import com.ragcourse.bootcamp.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class VectorSteps {

    private final ApiClient api;
    private final ScenarioContext context;

    public VectorSteps(ApiClient api, ScenarioContext context) {
        this.api = api;
        this.context = context;
    }

    static List<Double> parseVector(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).map(Double::valueOf).toList();
    }

    @When("I compare vectors {string} and {string} using {string}")
    public void iCompareVectors(String a, String b, String metric) {
        context.response(api.postJson("/vectors/similarity",
                Map.of("a", parseVector(a), "b", parseVector(b), "metric", metric)));
    }

    @Then("the similarity value is approximately {double}")
    public void theSimilarityValueIsApproximately(double value) {
        assertThat(context.response().status()).as(context.response().body()).isEqualTo(200);
        assertThat(context.response().json().get("value").asDouble()).isCloseTo(value, within(1e-9));
    }
}
