package com.ragcourse.bootcamp.infrastructure.llm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ragcourse.bootcamp.domain.error.TransientLlmException;
import com.ragcourse.bootcamp.domain.model.ChatPrompt;
import java.util.List;
import org.junit.jupiter.api.Test;

class FakeLlmClientTest {

    private final FakeLlmClient llm = new FakeLlmClient();

    @Test
    void echoesTheMessage() {
        assertThat(llm.complete(ChatPrompt.of("hello"))).isEqualTo("Echo: hello");
    }

    @Test
    void streamChunksJoinToTheFullReply() {
        List<String> chunks = llm.stream(ChatPrompt.of("one two three")).toList();
        assertThat(chunks).containsExactly("Echo: ", "one ", "two ", "three");
        assertThat(String.join("", chunks)).isEqualTo("Echo: one two three");
    }

    @Test
    void flakyMessagesFailOnOddCallsOnly() {
        assertThatThrownBy(() -> llm.complete(ChatPrompt.of("flaky: x"))).isInstanceOf(TransientLlmException.class);
        assertThat(llm.complete(ChatPrompt.of("flaky: x"))).isEqualTo("Echo: flaky: x");
        assertThatThrownBy(() -> llm.complete(ChatPrompt.of("flaky: x"))).isInstanceOf(TransientLlmException.class);
    }

    @Test
    void failMessagesAlwaysFail() {
        for (int i = 0; i < 3; i++) {
            assertThatThrownBy(() -> llm.complete(ChatPrompt.of("fail: x"))).isInstanceOf(TransientLlmException.class);
        }
    }
}
