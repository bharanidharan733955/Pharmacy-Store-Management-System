package com.toolkit.io;

import java.util.List;

/**
 * Custom AutoCloseable resource demonstrating LIFO (reverse declaration) close order
 * inside Java try-with-resources blocks and suppressed exception behavior.
 */
public class ManagedResource implements AutoCloseable {

    private final String name;
    private final List<String> eventLog;
    private final boolean failOnClose;
    private boolean closed = false;

    public ManagedResource(String name, List<String> eventLog) {
        this(name, eventLog, false);
    }

    public ManagedResource(String name, List<String> eventLog, boolean failOnClose) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Resource name must not be blank.");
        }
        this.name = name.trim();
        this.eventLog = eventLog;
        this.failOnClose = failOnClose;
        recordEvent("OPEN:" + this.name);
    }

    public void use(String action) {
        if (closed) {
            throw new IllegalStateException("Resource '" + name + "' is already closed.");
        }
        recordEvent("USE:" + name + ":" + action);
    }

    public String getName() {
        return name;
    }

    public boolean isClosed() {
        return closed;
    }

    @Override
    public void close() throws Exception {
        if (!closed) {
            closed = true;
            recordEvent("CLOSE:" + name);
            if (failOnClose) {
                throw new Exception("Close failure in resource: " + name);
            }
        }
    }

    private void recordEvent(String event) {
        if (eventLog != null) {
            eventLog.add(event);
        }
    }
}
