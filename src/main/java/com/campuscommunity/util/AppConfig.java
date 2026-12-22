package com.campuscommunity.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads settings from db.properties on the classpath. */
public final class AppConfig {

    private static final String FILE_NAME = "db.properties";
    private static final Properties PROPERTIES = load();

    private AppConfig() {
    }

    /**
     * Returns a setting, for example {@code AppConfig.get("upload.dir")}.
     *
     * @throws IllegalStateException if the file or the setting is missing
     */
    public static String get(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Setting '" + key + "' not found. Copy "
                    + "src/main/resources/db.properties.example to db.properties, fill it in and rebuild.");
        }
        return value.trim();
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
            // A missing file is reported by get(), so the application can still start without it.
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + FILE_NAME, e);
        }
        return properties;
    }
}
