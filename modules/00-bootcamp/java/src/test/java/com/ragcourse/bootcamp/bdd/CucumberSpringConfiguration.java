package com.ragcourse.bootcamp.bdd;

import com.ragcourse.bootcamp.bdd.support.BddTestConfiguration;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Starts the real application on a random port once for all scenarios. */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(BddTestConfiguration.class)
public class CucumberSpringConfiguration {
}
