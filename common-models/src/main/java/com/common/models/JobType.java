package com.common.models;

/**
 * Enumeration of supported job types.
 */
public enum JobType {
    SEND_EMAIL("send_email"),
    GENERATE_REPORT("generate_report"),
    CLEANUP_LOGS("cleanup_logs"),
    DATA_SYNC("data_sync"),
    BACKUP("backup"),
    CUSTOM("custom");

    private final String value;

    JobType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static JobType fromValue(String value) {
        for (JobType type : JobType.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown job type: " + value);
    }
}
