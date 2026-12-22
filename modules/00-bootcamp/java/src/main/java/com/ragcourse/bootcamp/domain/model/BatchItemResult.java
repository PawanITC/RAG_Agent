package com.ragcourse.bootcamp.domain.model;

public record BatchItemResult(int index, BatchStatus status, String reply, int attempts, String error) {

    public static BatchItemResult ok(int index, String reply, int attempts) {
        return new BatchItemResult(index, BatchStatus.OK, reply, attempts, null);
    }

    public static BatchItemResult failed(int index, int attempts, String error) {
        return new BatchItemResult(index, BatchStatus.FAILED, null, attempts, error);
    }
}
