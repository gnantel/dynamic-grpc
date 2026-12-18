package com.gerardnantel.grpc.schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects schema mismatches and reports them under a feature-specific heading.
 */
public final class SchemaValidation {
    private final String heading;
    private final List<String> mismatches = new ArrayList<>();

    public SchemaValidation(String heading) {
        this.heading = heading;
    }

    public void addMismatch(String mismatch) {
        mismatches.add(mismatch);
    }

    public void throwIfInvalid() {
        if (mismatches.isEmpty()) {
            return;
        }
        throw new IllegalArgumentException(heading + ":\n - " + String.join("\n - ", mismatches));
    }
}
