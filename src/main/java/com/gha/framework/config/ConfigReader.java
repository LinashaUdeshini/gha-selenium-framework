package com.gha.framework.config;

import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static Properties properties = new Properties();

    static {
        try {
            InputStream file = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties");
            properties.load(file);
        } catch (Exception e) {
            throw new RuntimeException("Could not read config.properties", e);
        }
    }

    // Normal settings: -Dkey=value first, then config.properties
    public static String get(String key) {
        String value = System.getProperty(key);
        if (value == null) {
            value = properties.getProperty(key);
        }
        if (value == null) {
            throw new RuntimeException("Missing setting: " + key);
        }
        return value.trim();
    }

    // Private values: -Dkey=value first, then an environment variable, then config.properties
    public static String getSecret(String key) {
        String value = System.getProperty(key);
        if (value == null) {
            value = System.getenv(key.toUpperCase().replace(".", "_"));
        }
        if (value == null) {
            value = properties.getProperty(key);
        }
        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException("Missing private setting: " + key + " (enter it in config.properties, or set it as an environment variable or -D option)");
        }
        return value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
