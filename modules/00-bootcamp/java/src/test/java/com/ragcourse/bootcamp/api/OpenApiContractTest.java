package com.ragcourse.bootcamp.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.yaml.snakeyaml.Yaml;

/**
 * Black-box check that every operation in the shared OpenAPI contract
 * (modules/00-bootcamp/shared/openapi.yaml) is routed by this service.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiContractTest {

    private static final Path SPEC = Path.of("..", "shared", "openapi.yaml");
    private static final Set<String> METHODS = Set.of("get", "post", "put", "patch", "delete");

    @Autowired
    private MockMvcTester mvc;

    @SuppressWarnings("unchecked")
    static Stream<Arguments> contractOperations() throws IOException {
        Map<String, Object> spec = new Yaml().load(Files.readString(SPEC));
        Map<String, Map<String, Object>> paths = (Map<String, Map<String, Object>>) spec.get("paths");
        List<Arguments> operations = new ArrayList<>();
        paths.forEach((path, ops) -> ops.keySet().stream().filter(METHODS::contains)
                .forEach(method -> operations.add(Arguments.of(method.toUpperCase(), path))));
        return operations.stream();
    }

    @ParameterizedTest(name = "{0} {1}")
    @MethodSource("contractOperations")
    void operationIsImplemented(String method, String path) {
        MvcTestResult result = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .request(HttpMethod.valueOf(method), path).contentType(MediaType.APPLICATION_JSON).content("{}"));
        // An empty body may be invalid (422) - but the route must exist and accept the method.
        assertThat(result.getResponse().getStatus()).as("%s %s", method, path).isNotIn(404, 405);
    }
}
