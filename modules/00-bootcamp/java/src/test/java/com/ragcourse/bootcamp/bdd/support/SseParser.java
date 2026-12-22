package com.ragcourse.bootcamp.bdd.support;

import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Minimal Server-Sent Events parser (accepts {@code data:} with or without a space). */
public final class SseParser {

    public record Result(List<String> deltas, boolean done, String error) {
    }

    private SseParser() {
    }

    public static Result parseChatStream(List<String> lines, JsonMapper mapper) {
        List<String> deltas = new ArrayList<>();
        boolean done = false;
        String error = null;
        String event = "message";
        StringBuilder data = new StringBuilder();
        List<String> withTerminator = new ArrayList<>(lines);
        withTerminator.add("");
        for (String line : withTerminator) {
            if (line.isEmpty()) {
                if (!data.isEmpty()) {
                    JsonNode payload = mapper.readTree(data.toString());
                    switch (event) {
                        case "message" -> deltas.add(payload.get("delta").asString());
                        case "done" -> done = true;
                        case "error" -> error = payload.get("detail").asString();
                        default -> { }
                    }
                }
                event = "message";
                data.setLength(0);
            } else if (line.startsWith("event:")) {
                event = value(line, "event:");
            } else if (line.startsWith("data:")) {
                data.append(value(line, "data:"));
            }
        }
        return new Result(List.copyOf(deltas), done, error);
    }

    private static String value(String line, String prefix) {
        String rest = line.substring(prefix.length());
        return rest.startsWith(" ") ? rest.substring(1) : rest;
    }
}
