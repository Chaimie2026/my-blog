package com.chaimie.desktop;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Reads the build version from the single VERSION file bundled by the build script. */
public final class Version {
    private static final String VALUE = load();

    private Version() {
    }

    public static String value() {
        return VALUE;
    }

    private static String load() {
        try (InputStream in = Version.class.getResourceAsStream("/version.txt")) {
            if (in != null) {
                String value = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
                if (!value.isEmpty()) return value;
            }
        } catch (Exception ignored) {
        }
        return "0.0.0-dev";
    }
}
