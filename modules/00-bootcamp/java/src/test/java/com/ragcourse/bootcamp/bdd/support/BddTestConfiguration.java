package com.ragcourse.bootcamp.bdd.support;

import io.cucumber.spring.ScenarioScope;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import tools.jackson.databind.json.JsonMapper;

/** Test-only beans for the BDD glue. {@code @TestConfiguration} keeps them out of other tests. */
@TestConfiguration(proxyBeanMethods = false)
public class BddTestConfiguration {

    @Bean
    ApiClient apiClient(Environment environment, JsonMapper jsonMapper) {
        return new ApiClient(environment, jsonMapper);
    }

    /** A fresh context per scenario, so scenarios never share state. */
    @Bean
    @ScenarioScope
    ScenarioContext scenarioContext() {
        return new ScenarioContext();
    }
}
