package com.ragcourse.bootcamp.api;

import com.ragcourse.bootcamp.api.dto.ChatDtos.BatchChatRequest;
import com.ragcourse.bootcamp.api.dto.ChatDtos.BatchChatResponse;
import com.ragcourse.bootcamp.api.dto.ChatDtos.BatchItem;
import com.ragcourse.bootcamp.api.dto.ChatDtos.ChatRequest;
import com.ragcourse.bootcamp.api.dto.ChatDtos.ChatResponse;
import com.ragcourse.bootcamp.api.dto.ChatDtos.StreamChunk;
import com.ragcourse.bootcamp.config.ServiceConfiguration;
import com.ragcourse.bootcamp.domain.error.LlmException;
import com.ragcourse.bootcamp.domain.model.ChatReply;
import com.ragcourse.bootcamp.domain.service.BatchChatService;
import com.ragcourse.bootcamp.domain.service.ChatService;
import jakarta.validation.Valid;
import java.io.IOException;
import java.time.Duration;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);
    private static final Duration STREAM_TIMEOUT = Duration.ofMinutes(5);

    private final ChatService chatService;
    private final BatchChatService batchChatService;
    private final ExecutorService streamingExecutor;

    public ChatController(ChatService chatService, BatchChatService batchChatService,
            @Qualifier(ServiceConfiguration.STREAMING_EXECUTOR) ExecutorService streamingExecutor) {
        this.chatService = chatService;
        this.batchChatService = batchChatService;
        this.streamingExecutor = streamingExecutor;
    }

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        ChatReply reply = chatService.chat(request.toPrompt());
        return new ChatResponse(reply.reply(), reply.provider(), reply.model());
    }

    /**
     * Server-Sent Events: one {@code message} event per chunk ({@code {"delta": "..."}}),
     * then a {@code done} event, or an {@code error} event if the provider fails mid-stream.
     */
    @PostMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@Valid @RequestBody ChatRequest request) {
        SseEmitter emitter = new SseEmitter(STREAM_TIMEOUT.toMillis());
        streamingExecutor.execute(() -> {
            try (Stream<String> chunks = chatService.stream(request.toPrompt())) {
                Iterator<String> iterator = chunks.iterator();
                while (iterator.hasNext()) {
                    emitter.send(SseEmitter.event().data(new StreamChunk(iterator.next()), MediaType.APPLICATION_JSON));
                }
                emitter.send(SseEmitter.event().name("done").data(Map.of(), MediaType.APPLICATION_JSON));
                emitter.complete();
            } catch (LlmException e) {
                // Headers are already sent, so report the error in-band.
                sendError(emitter, e);
            } catch (IOException | IllegalStateException e) {
                log.debug("client disconnected from stream", e);
                emitter.completeWithError(e);
            }
        });
        return emitter;
    }

    @PostMapping("/batch")
    public BatchChatResponse batch(@Valid @RequestBody BatchChatRequest request) {
        return new BatchChatResponse(batchChatService.run(request.messages(), request.maxConcurrency())
                .stream().map(BatchItem::from).toList());
    }

    private static void sendError(SseEmitter emitter, LlmException error) {
        try {
            emitter.send(SseEmitter.event().name("error")
                    .data(Map.of("detail", String.valueOf(error.getMessage())), MediaType.APPLICATION_JSON));
            emitter.complete();
        } catch (IOException | IllegalStateException e) {
            emitter.completeWithError(e);
        }
    }
}
