package com.ragcourse.bootcamp.infrastructure.llm;

import static org.assertj.core.api.Assertions.assertThat;

import com.ragcourse.bootcamp.domain.error.LlmException;
import com.ragcourse.bootcamp.domain.error.TransientLlmException;
import java.io.UncheckedIOException;
import java.net.ConnectException;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.Test;

/** Error translation is the adapter's main responsibility; it is tested without a network. */
class SpringAiLlmClientTest {

    @Test
    void networkFailuresAnywhereInTheCauseChainAreTransient() {
        RuntimeException wrapped = new RuntimeException("call failed",
                new UncheckedIOException(new ConnectException("connection refused")));
        assertThat(SpringAiLlmClient.translate(wrapped)).isInstanceOf(TransientLlmException.class)
                .hasMessageContaining("unreachable");
        assertThat(SpringAiLlmClient.translate(new RuntimeException(new TimeoutException("slow"))))
                .isInstanceOf(TransientLlmException.class);
    }

    @Test
    void domainExceptionsPassThroughUnchanged() {
        TransientLlmException original = new TransientLlmException("already translated");
        assertThat(SpringAiLlmClient.translate(new RuntimeException(original))).isSameAs(original);
    }

    @Test
    void unknownErrorsAreNonRetryableProviderErrors() {
        LlmException translated = SpringAiLlmClient.translate(new IllegalArgumentException("bad model"));
        assertThat(translated).isExactlyInstanceOf(LlmException.class).hasMessageContaining("bad model");
    }
}
