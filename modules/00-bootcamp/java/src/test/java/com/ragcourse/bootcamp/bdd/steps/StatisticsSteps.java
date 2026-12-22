package com.ragcourse.bootcamp.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.ragcourse.bootcamp.bdd.support.ApiClient;
import com.ragcourse.bootcamp.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.DoubleSummaryStatistics;
import java.util.Map;
import java.util.stream.StreamSupport;
import tools.jackson.databind.JsonNode;

public class StatisticsSteps {

    private final ApiClient api;
    private final ScenarioContext context;

    public StatisticsSteps(ApiClient api, ScenarioContext context) {
        this.api = api;
        this.context = context;
    }

    @When("I request a {int}% bootstrap confidence interval for {string}")
    public void iRequestABootstrapInterval(int confidence, String values) {
        context.response(api.postJson("/statistics/bootstrap-ci", Map.of(
                "values", VectorSteps.parseVector(values),
                "confidence", confidence / 100.0,
                "resamples", 2000,
                "seed", 7)));
    }

    private JsonNode interval() {
        assertThat(context.response().status()).as(context.response().body()).isEqualTo(200);
        return context.response().json();
    }

    @Then("the reported mean is approximately {double}")
    public void theReportedMeanIsApproximately(double mean) {
        assertThat(interval().get("mean").asDouble()).isCloseTo(mean, within(1e-9));
    }

    @Then("the interval contains the mean")
    public void theIntervalContainsTheMean() {
        JsonNode ci = interval();
        assertThat(ci.get("mean").asDouble()).isBetween(ci.get("lower").asDouble(), ci.get("upper").asDouble());
    }

    @Then("the interval lies within the range of the data")
    public void theIntervalLiesWithinTheRangeOfTheData() {
        DoubleSummaryStatistics data = StreamSupport
                .stream(context.response().requestJson().get("values").spliterator(), false)
                .mapToDouble(JsonNode::asDouble).summaryStatistics();
        JsonNode ci = interval();
        assertThat(ci.get("lower").asDouble()).isGreaterThanOrEqualTo(data.getMin());
        assertThat(ci.get("upper").asDouble()).isLessThanOrEqualTo(data.getMax());
        assertThat(ci.get("lower").asDouble()).isLessThanOrEqualTo(ci.get("upper").asDouble());
    }

    @Then("the interval bounds are both {double}")
    public void theIntervalBoundsAreBoth(double bound) {
        JsonNode ci = interval();
        assertThat(ci.get("lower").asDouble()).isCloseTo(bound, within(1e-12));
        assertThat(ci.get("upper").asDouble()).isCloseTo(bound, within(1e-12));
    }
}
