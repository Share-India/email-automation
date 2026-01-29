package com.automation.email.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Properties properties = new Properties();

    static {
        // 1. Load from Classpath (Defaults inside JAR)
        try (InputStream is = Config.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (is != null) {
                properties.load(is);
                System.out.println("Loaded configuration from internal classpath resource.");
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load internal application.properties");
        }

        // 2. Load from External File (Current Directory Override)
        File externalFile = new File("application.properties");
        if (externalFile.exists()) {
            try (FileInputStream fis = new FileInputStream(externalFile)) {
                properties.load(fis);
                System.out.println("Loaded configuration from external application.properties");
            } catch (IOException e) {
                System.err.println("Warning: Found external application.properties but failed to load it.");
            }
        }
    }

    public static String get(String key) {
        // 3. Environment Variables (Highest Priority, e.g., SMTP_PASSWORD)
        String envKey = key.toUpperCase().replace('.', '_');
        String envValue = System.getenv(envKey);
        if (envValue != null) {
            return envValue;
        }
        return properties.getProperty(key);
    }

    public static int getInt(String key) {
        String val = get(key);
        if (val == null)
            throw new RuntimeException("Missing configuration for key: " + key);
        return Integer.parseInt(val);
    }
}
