package com.ragcourse.bootcamp.config;

import com.ragcourse.bootcamp.domain.port.LlmClient;
import com.ragcourse.bootcamp.domain.service.BatchChatService;
import com.ragcourse.bootcamp.domain.service.ChatService;
import com.ragcourse.bootcamp.domain.service.Retrier;
import com.ragcourse.bootcamp.domain.service.RetryPolicy;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Composition root: the domain classes have no Spring annotations, so they are wired here.
 * Keeping Spring out of the domain makes it a plain-Java library that is trivial to unit test.
 */
@Configuration(proxyBeanMethods = false)
public class ServiceConfiguration {

    public static final String STREAMING_EXECUTOR = "streamingExecutor";

    @Bean
    ChatService chatService(LlmClient llm) {
        return new ChatService(llm);
    }

    @Bean
    BatchChatService batchChatService(LlmClient llm, BootcampProperties properties) {
        BootcampProperties.Retry retry = properties.retry();
        RetryPolicy policy = new RetryPolicy(retry.maxAttempts(), retry.baseDelay(), retry.maxDelay());
        return new BatchChatService(llm, new Retrier(policy), properties.batch().maxConcurrency());
    }

    /** One cheap virtual thread per streaming response. */
    @Bean(name = STREAMING_EXECUTOR, destroyMethod = "close")
    ExecutorService streamingExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}
