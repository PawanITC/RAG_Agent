package com.ragcourse.bootcamp.bdd;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Runs the shared Gherkin features (copied to the test classpath from ../shared/features).
 *
 * <p>By default the scenarios hit this service on a random local port. Set
 * {@code BOOTCAMP_BASE_URL} (e.g. http://localhost:8000) to run them against any running
 * container instead - including the Python service.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.ragcourse.bootcamp.bdd")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, summary, html:target/cucumber-report.html")
class CucumberAcceptanceTest {
}
