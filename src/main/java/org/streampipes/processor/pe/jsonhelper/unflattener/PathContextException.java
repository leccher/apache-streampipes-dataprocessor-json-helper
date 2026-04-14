package org.streampipes.processor.pe.jsonhelper.unflattener;

public class PathContextException extends RuntimeException {

    private String fullPath;
    private String segment;
    private Object value;
    private String phase;   // FLATTEN / UNFLATTEN / VALIDATION
    private String snapshot;

    public PathContextException(
            String phase,
            String message
    ) {
        super(message);
        this.phase = phase;
    }

    public PathContextException(
            String phase,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.phase = phase;
    }

    public PathContextException(
            String phase,
            String message,
            String snapshot
    ) {
        super(message);
        this.phase = phase;
        this.snapshot = snapshot;
    }

    public PathContextException(
            String phase,
            String message,
            String snapshot,
            Throwable cause
    ) {
        super(message, cause);
        this.phase = phase;
        this.snapshot = snapshot;
    }

    private PathContextException(Builder builder) {
        super(builder.buildMessage(), builder.cause);
        this.fullPath = builder.fullPath;
        this.segment = builder.segment;
        this.value = builder.value;
        this.phase = builder.phase;
        this.snapshot = builder.snapshot;
    }

    /* ===== Getters (per log o test) ===== */

    public String getFullPath() {
        return fullPath;
    }

    public String getSegment() {
        return segment;
    }

    public Object getValue() {
        return value;
    }

    public String getPhase() {
        return phase;
    }

    public String getSnapshot() {
        return snapshot;
    }

    /* ===== Messaggi ===== */

    /**
     * Messaggio compatto (per log standard)
     */
    public String shortMessage() {
        return "[" + phase + "] error at '" + fullPath + "'";
    }

    /**
     * Messaggio diagnostico completo
     */
    public String detailedMessage() {
        StringBuilder sb = new StringBuilder(256);

        sb.append('\n')
          .append("—— PathContextException ——\n")
          .append("Phase        : ").append(phase).append('\n')
          .append("Path         : ").append(fullPath).append('\n')
          .append("Segment      : ").append(segment).append('\n')
          .append("Value        : ").append(value).append('\n');

        if (snapshot != null) {
            sb.append("Partial tree : ").append(snapshot).append('\n');
        }

        Throwable cause = getCause();
        if (cause != null) {
            sb.append("Cause        : ").append(cause.getClass().getSimpleName())
              .append(" - ").append(cause.getMessage()).append('\n');
        }

        sb.append("——————————————\n");
        return sb.toString();
    }

    /**
     * Usato internamente per super(message).
     */
    private static String defaultMessage(String phase, String path, String reason) {
        return "[" + phase + "] " + reason + " at path '" + path + "'";
    }

    /* ===== Builder ===== */

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String fullPath;
        private String segment;
        private Object value;
        private String phase = "UNDEFINED";
        private String snapshot;
        private String reason = "Invalid structure";
        private Throwable cause;

        public Builder phase(String phase) {
            this.phase = phase;
            return this;
        }

        public Builder path(String fullPath) {
            this.fullPath = fullPath;
            return this;
        }

        public Builder segment(String segment) {
            this.segment = segment;
            return this;
        }

        public Builder value(Object value) {
            this.value = value;
            return this;
        }

        public Builder snapshot(String snapshot) {
            this.snapshot = snapshot;
            return this;
        }

        public Builder reason(String reason) {
            this.reason = reason;
            return this;
        }

        public Builder cause(Throwable cause) {
            this.cause = cause;
            return this;
        }

        private String buildMessage() {
            return defaultMessage(phase, fullPath, reason);
        }

        public PathContextException build() {
            if (fullPath == null) {
                throw new IllegalStateException("PathContextException requires fullPath");
            }
            return new PathContextException(this);
        }
    }
}