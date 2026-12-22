package com.ragcourse.bootcamp.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ragcourse.bootcamp.domain.model.BatchItemResult;
import com.ragcourse.bootcamp.domain.model.ChatPrompt;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Request/response bodies for the chat endpoints (the shared OpenAPI contract). */
public final class ChatDtos {

    private ChatDtos() {
    }

    public record ChatRequest(@NotBlank @Size(max = 8000) String message, @Size(max = 4000) String system) {
        public ChatPrompt toPrompt() {
            return new ChatPrompt(message, system);
        }
    }

    public record ChatResponse(String reply, String provider, String model) {
    }

    public record StreamChunk(String delta) {
    }

    public record BatchChatRequest(
            @NotEmpty @Size(max = 100) List<@NotBlank @Size(max = 8000) String> messages,
            @JsonProperty("max_concurrency") @Min(1) @Max(64) Integer maxConcurrency) {
    }

    public record BatchItem(int index, String status, String reply, int attempts, String error) {
        public static BatchItem from(BatchItemResult result) {
            return new BatchItem(result.index(), result.status().wireValue(), result.reply(),
                    result.attempts(), result.error());
        }
    }

    public record BatchChatResponse(List<BatchItem> results) {
    }
}
