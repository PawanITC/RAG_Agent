package com.ragcourse.bootcamp.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.ragcourse.bootcamp.domain.error.LlmException;
import com.ragcourse.bootcamp.domain.model.BatchItemResult;
import com.ragcourse.bootcamp.domain.model.BatchStatus;
import com.ragcourse.bootcamp.domain.model.ChatPrompt;
import com.ragcourse.bootcamp.domain.port.LlmClient;
import com.ragcourse.bootcamp.infrastructure.llm.FakeLlmClient;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class BatchChatServiceTest {

    private static final Retrier NO_WAIT = new Retrier(RetryPolicy.defaults(), d -> { }, SplittableRandom::new);

    /** Records the maximum number of overlapping complete() calls. */
    static final class ConcurrencyTrackingLlm implements LlmClient {
        private final FakeLlmClient delegate = new FakeLlmClient();
        final AtomicInteger inFlight = new AtomicInteger();
        final AtomicInteger maxInFlight = new AtomicInteger();

        @Override public String provider() { return delegate.provider(); }
        @Override public String model() { return delegate.model(); }
        @Override public Stream<String> stream(ChatPrompt prompt) { return delegate.stream(prompt); }

        @Override
        public String complete(ChatPrompt prompt) {
            maxInFlight.accumulateAndGet(inFlight.incrementAndGet(), Math::max);
            try {
                Thread.sleep(10);
                return delegate.complete(prompt);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            } finally {
                inFlight.decrementAndGet();
            }
        }
    }

    @Test
    void keepsInputOrder() {
        List<BatchItemResult> results = new BatchChatService(new FakeLlmClient(), NO_WAIT, 4)
                .run(List.of("a", "b", "c", "d", "e"), null);
        assertThat(results).extracting(BatchItemResult::index).containsExactly(0, 1, 2, 3, 4);
        assertThat(results).extracting(BatchItemResult::reply)
                .containsExactly("Echo: a", "Echo: b", "Echo: c", "Echo: d", "Echo: e");
    }

    @Test
    void neverExceedsTheConcurrencyLimit() {
        ConcurrencyTrackingLlm llm = new ConcurrencyTrackingLlm();
        List<String> messages = IntStream.range(0, 20).mapToObj(i -> "m" + i).toList();
        new BatchChatService(llm, NO_WAIT, 10).run(messages, 3);
        assertThat(llm.maxInFlight).hasValue(3);
    }

    @Test
    void usesDefaultConcurrencyWhenNotGiven() {
        ConcurrencyTrackingLlm llm = new ConcurrencyTrackingLlm();
        new BatchChatService(llm, NO_WAIT, 2).run(List.of("a", "b", "c", "d"), null);
        assertThat(llm.maxInFlight).hasValue(2);
    }

    @Test
    void retriesAndIsolatesFailures() {
        List<BatchItemResult> results = new BatchChatService(new FakeLlmClient(), NO_WAIT, 2)
                .run(List.of("flaky: x", "fail: y", "z"), null);
        assertThat(results.get(0)).extracting(BatchItemResult::status, BatchItemResult::attempts)
                .containsExactly(BatchStatus.OK, 2);
        assertThat(results.get(1)).extracting(BatchItemResult::status, BatchItemResult::attempts, BatchItemResult::reply)
                .containsExactly(BatchStatus.FAILED, 3, null);
        assertThat(results.get(1).error()).contains("3 attempts");
        assertThat(results.get(2)).extracting(BatchItemResult::status, BatchItemResult::attempts)
                .containsExactly(BatchStatus.OK, 1);
    }

    @Test
    void reportsNonRetryableErrorsAfterOneAttempt() {
        LlmClient broken = new LlmClient() {
            @Override public String provider() { return "broken"; }
            @Override public String model() { return "none"; }
            @Override public String complete(ChatPrompt prompt) { throw new LlmException("invalid api key"); }
            @Override public Stream<String> stream(ChatPrompt prompt) { throw new LlmException("invalid api key"); }
        };
        BatchItemResult result = new BatchChatService(broken, NO_WAIT, 2).run(List.of("x"), null).getFirst();
        assertThat(result).isEqualTo(BatchItemResult.failed(0, 1, "invalid api key"));
    }
}
