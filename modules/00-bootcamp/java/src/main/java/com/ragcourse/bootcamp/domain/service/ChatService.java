package com.ragcourse.bootcamp.domain.service;

import com.ragcourse.bootcamp.domain.model.ChatPrompt;
import com.ragcourse.bootcamp.domain.model.ChatReply;
import com.ragcourse.bootcamp.domain.port.LlmClient;
import java.util.stream.Stream;

/** Use case: single-message chat, blocking or streaming. */
public final class ChatService {

    private final LlmClient llm;

    public ChatService(LlmClient llm) {
        this.llm = llm;
    }

    public ChatReply chat(ChatPrompt prompt) {
        return new ChatReply(llm.complete(prompt), llm.provider(), llm.model());
    }

    public Stream<String> stream(ChatPrompt prompt) {
        return llm.stream(prompt);
    }
}
