package com.ragcourse.bootcamp.domain.model;

public enum BatchStatus {
    OK,
    FAILED;

    /** Wire value used by the shared API contract ("ok" / "failed"). */
    public String wireValue() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
