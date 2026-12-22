package com.ragcourse.bootcamp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Module 0 bootcamp service - Java track (Spring Boot + Spring AI).
 *
 * <p>Package layout follows a ports-and-adapters (hexagonal) architecture:
 * <ul>
 *   <li>{@code domain} - pure business logic: models, ports, services. No Spring, no HTTP.</li>
 *   <li>{@code infrastructure} - adapters implementing the ports (fake LLM, Spring AI LLM).</li>
 *   <li>{@code api} - the HTTP adapter: controllers, DTOs, error mapping, filters.</li>
 *   <li>{@code config} - typed configuration and the composition root (bean wiring).</li>
 * </ul>
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class BootcampApplication {

    public static void main(String[] args) {
        SpringApplication.run(BootcampApplication.class, args);
    }
}
