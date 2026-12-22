package com.ragcourse.bootcamp.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ragcourse.bootcamp.domain.error.LlmException;
import com.ragcourse.bootcamp.domain.error.TransientLlmException;
import com.ragcourse.bootcamp.domain.port.LlmClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Provider failures map to gateway statuses: transient -> 503, permanent -> 502. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProviderErrorMappingTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private LlmClient llm;

    @Test
    void transientProviderErrorsReturn503() {
        when(llm.complete(any())).thenThrow(new TransientLlmException("slow"));
        ApiTest.assertProblem(chat(), 503);
    }

    @Test
    void permanentProviderErrorsReturn502() {
        when(llm.complete(any())).thenThrow(new LlmException("bad key"));
        ApiTest.assertProblem(chat(), 502);
    }

    private org.springframework.test.web.servlet.assertj.MvcTestResult chat() {
        return mvc.post().uri("/chat").contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"x\"}").exchange();
    }
}
