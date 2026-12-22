package com.ragcourse.bootcamp.infrastructure.llm;

import com.ragcourse.bootcamp.domain.error.TransientLlmException;
import com.ragcourse.bootcamp.domain.model.ChatPrompt;
import com.ragcourse.bootcamp.domain.port.LlmClient;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * A deterministic, offline LLM used by tests, CI and local development.
 *
 * <p>Behaviour (identical in the Python track):
 * <ul>
 *   <li>replies {@code "Echo: <message>"}</li>
 *   <li>{@code "fail: ..."} always throws {@link TransientLlmException}</li>
 *   <li>{@code "flaky: ..."} throws on every odd-numbered call for that message,
 *       so the first attempt fails and the retry succeeds</li>
 * </ul>
 */
public final class FakeLlmClient implements LlmClient {

    private final ConcurrentHashMap<String, AtomicInteger> calls = new ConcurrentHashMap<>();

    @Override
    public String provider() {
        return "fake";
    }

    @Override
    public String model() {
        return "fake-echo";
    }

    @Override
    public String complete(ChatPrompt prompt) {
        simulateFailures(prompt.message());
        return reply(prompt);
    }

    @Override
    public Stream<String> stream(ChatPrompt prompt) {
        simulateFailures(prompt.message());
        String[] words = reply(prompt).split(" ", -1);
        int last = words.length - 1;
        return IntStream.rangeClosed(0, last).mapToObj(i -> i == last ? words[i] : words[i] + " ");
    }

    private static String reply(ChatPrompt prompt) {
        return "Echo: " + prompt.message();
    }

    private void simulateFailures(String message) {
        if (message.startsWith("fail:")) {
            throw new TransientLlmException("simulated persistent outage");
        }
        if (message.startsWith("flaky:")) {
            int call = calls.computeIfAbsent(message, k -> new AtomicInteger()).incrementAndGet();
            if (call % 2 == 1) {
                throw new TransientLlmException("simulated transient failure");
            }
        }
    }
}
