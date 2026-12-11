package com.packwise.web;

import java.nio.file.Path;

/**
 * Minimal entry point: instantiates PackWiseApplication as an object and starts it.
 */
public class Main {
    public static final int PORT = 8080;
    /** Set -Dpackwise.dataFile=/some/path.json to save the trip somewhere else. */
    public static final String DATA_FILE_PROPERTY = "packwise.dataFile";

    public static void main(String[] args) {
        PackWiseApplication application = new PackWiseApplication(PORT, resolveDataFile());
        application.start();
    }

    /** Convenience factory used by tests to build the full application object graph without starting HTTP. */
    public static ApiController buildApplication(Path dataFile) {
        return new PackWiseApplication(PORT, dataFile).build();
    }

    private static Path resolveDataFile() {
        String custom = System.getProperty(DATA_FILE_PROPERTY);
        if (custom != null && !custom.isBlank()) {
            return Path.of(custom);
        }
        return Path.of(System.getProperty("user.home"), ".packwise", "trip.json");
    }
}
