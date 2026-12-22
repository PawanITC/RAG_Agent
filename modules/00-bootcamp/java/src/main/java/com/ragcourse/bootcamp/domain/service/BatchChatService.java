package com.ragcourse.bootcamp.domain.service;

import com.ragcourse.bootcamp.domain.error.LlmException;
import com.ragcourse.bootcamp.domain.error.RetryExhaustedException;
import com.ragcourse.bootcamp.domain.model.BatchItemResult;
import com.ragcourse.bootcamp.domain.model.ChatPrompt;
import com.ragcourse.bootcamp.domain.port.LlmClient;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;

/**
 * Use case: send many messages concurrently with a concurrency limit and retries.
 *
 * <p>Each message runs on its own <b>virtual thread</b> (cheap, so one per task is fine).
 * A {@link Semaphore} bounds how many requests are in flight at once, which protects the
 * provider's rate limit. Results keep the input order even though tasks finish out of order.
 */
public final class BatchChatService {

    private final LlmClient llm;
    private final Retrier retrier;
    private final int defaultMaxConcurrency;

    public BatchChatService(LlmClient llm, Retrier retrier, int defaultMaxConcurrency) {
        this.llm = llm;
        this.retrier = retrier;
        this.defaultMaxConcurrency = defaultMaxConcurrency;
    }

    public List<BatchItemResult> run(List<String> messages, Integer maxConcurrency) {
        Semaphore permits = new Semaphore(maxConcurrency != null ? maxConcurrency : defaultMaxConcurrency);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<BatchItemResult>> futures = new ArrayList<>(messages.size());
            for (int i = 0; i < messages.size(); i++) {
                int index = i;
                String message = messages.get(i);
                futures.add(executor.submit(withPermit(permits, () -> process(index, message))));
            }
            return futures.stream().map(BatchChatService::await).toList();
        }
    }

    private BatchItemResult process(int index, String message) {
        try {
            Retrier.Attempted<String> result = retrier.execute(() -> llm.complete(ChatPrompt.of(message)));
            return BatchItemResult.ok(index, result.value(), result.attempts());
        } catch (RetryExhaustedException e) {
            return BatchItemResult.failed(index, e.attempts(), e.getMessage());
        } catch (LlmException e) {
            return BatchItemResult.failed(index, 1, e.getMessage());
        }
    }

    private static <T> Callable<T> withPermit(Semaphore permits, Callable<T> task) {
        return () -> {
            permits.acquire();
            try {
                return task.call();
            } finally {
                permits.release();
            }
        };
    }

    private static <T> T await(Future<T> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while waiting for batch results", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("batch task failed unexpectedly", e.getCause());
        }
    }
}
