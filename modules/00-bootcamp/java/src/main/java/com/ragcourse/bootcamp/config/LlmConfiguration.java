package com.ragcourse.bootcamp.config;

import com.ragcourse.bootcamp.domain.port.LlmClient;
import com.ragcourse.bootcamp.infrastructure.llm.FakeLlmClient;
import com.ragcourse.bootcamp.infrastructure.llm.SpringAiLlmClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Chooses the LLM adapter from {@code bootcamp.llm.provider} (env: BOOTCAMP_LLM_PROVIDER). */
@Configuration(proxyBeanMethods = false)
public class LlmConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "bootcamp.llm", name = "provider", havingValue = "fake", matchIfMissing = true)
    LlmClient fakeLlmClient() {
        return new FakeLlmClient();
    }

    @Bean
    @ConditionalOnProperty(prefix = "bootcamp.llm", name = "provider", havingValue = "openai")
    LlmClient springAiLlmClient(ChatClient.Builder chatClientBuilder, BootcampProperties properties) {
        return new SpringAiLlmClient(chatClientBuilder.build(), "openai", properties.llm().model());
    }
}
