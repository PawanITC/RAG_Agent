package com.ragcourse.bootcamp.domain.port;

import com.ragcourse.bootcamp.domain.model.ChatPrompt;
import java.util.stream.Stream;

/**
 * Port: a chat-completion capable language model.
 *
 * <p>The domain depends only on this interface. Adapters in {@code infrastructure.llm}
 * implement it, so business logic is testable without a network or a vendor SDK.
 */
public interface LlmClient {

    String provider();

    String model();

    /**
     * Returns the full reply.
     *
     * @throws com.ragcourse.bootcamp.domain.error.TransientLlmException if retrying may help
     * @throws com.ragcourse.bootcamp.domain.error.LlmException for non-retryable failures
     */
    String complete(ChatPrompt prompt);

    /** Returns the reply in chunks as the model produces them. Callers must close the stream. */
    Stream<String> stream(ChatPrompt prompt);
}
