package com.cristovantamayo.shared.messaging;

public final class MessagingHeaders {

    public static final String TRACE_ID = "traceId";
    public static final String EVENT_TYPE = "eventType";
    public static final String EVENT_VERSION = "eventVersion";
    public static final String IDEMPOTENCY_KEY = "idempotencyKey";
    public static final String CURRENT_VERSION = "1";

    private MessagingHeaders() {
    }
}
