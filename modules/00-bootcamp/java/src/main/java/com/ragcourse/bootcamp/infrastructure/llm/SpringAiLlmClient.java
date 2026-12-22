package com.ragcourse.bootcamp.infrastructure.llm;

import com.openai.errors.OpenAIIoException;
import com.openai.errors.OpenAIRetryableException;
import com.openai.errors.OpenAIServiceException;
import com.ragcourse.bootcamp.domain.error.LlmException;
import com.ragcourse.bootcamp.domain.error.TransientLlmException;
import com.ragcourse.bootcamp.domain.model.ChatPrompt;
import com.ragcourse.bootcamp.domain.port.LlmClient;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;
import org.springframework.ai.chat.client.ChatClient;

/**
 * Adapter: implements the {@link LlmClient} port with Spring AI's {@link ChatClient}.
 *
 * <p>Spring AI's OpenAI module works with any OpenAI-compatible endpoint (OpenAI, Ollama,
 * vLLM, ...). Vendor exceptions are translated into domain exceptions here, so nothing
 * outside this class knows which SDK is used.
 */
public final class SpringAiLlmClient implements LlmClient {

    private static final Set<Integer> TRANSIENT_STATUS = Set.of(408, 409, 429, 500, 502, 503, 504);

    private final ChatClient chatClient;
    private final String provider;
    private final String model;

    public SpringAiLlmClient(ChatClient chatClient, String provider, String model) {
        this.chatClient = chatClient;
        this.provider = provider;
        this.model = model;
    }

    @Override
    public String provider() {
        return provider;
    }

    @Override
    public String model() {
        return model;
    }

    @Override
    public String complete(ChatPrompt prompt) {
        try {
            String content = request(prompt).call().content();
            return content == null ? "" : content;
        } catch (RuntimeException e) {
            throw translate(e);
        }
    }

    @Override
    public Stream<String> stream(ChatPrompt prompt) {
        try {
            return request(prompt).stream().content().onErrorMap(SpringAiLlmClient::translate).toStream();
        } catch (RuntimeException e) {
            throw translate(e);
        }
    }

    private ChatClient.ChatClientRequestSpec request(ChatPrompt prompt) {
        ChatClient.ChatClientRequestSpec spec = chatClient.prompt().user(prompt.message());
        if (prompt.system() != null && !prompt.system().isBlank()) {
            spec = spec.system(prompt.system());
        }
        return spec;
    }

    /** Walks the cause chain and maps vendor errors to domain errors. */
    static LlmException translate(Throwable error) {
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t instanceof LlmException domainError) {
                return domainError;
            }
            if (t instanceof OpenAIServiceException http) {
                String message = "provider returned HTTP " + http.statusCode();
                return TRANSIENT_STATUS.contains(http.statusCode())
                        ? new TransientLlmException(message, error)
                        : new LlmException(message, error);
            }
            if (t instanceof OpenAIIoException || t instanceof OpenAIRetryableException
                    || t instanceof IOException || t instanceof TimeoutException) {
                return new TransientLlmException("provider unreachable: " + t.getMessage(), error);
            }
        }
        return new LlmException("provider error: " + error.getMessage(), error);
    }
}
