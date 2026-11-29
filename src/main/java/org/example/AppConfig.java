package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {

    private final Properties properties = new Properties();

    public AppConfig() {
        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Файл config.properties не найден"
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Ошибка чтения конфигурации", e
            );
        }
    }

    public long getTtlSeconds() {
        return Long.parseLong(
                properties.getProperty("link.ttl.seconds")
        );
    }

    public long getCleanupIntervalSeconds() {
        return Long.parseLong(
                properties.getProperty("cleanup.interval.seconds")
        );
    }
}
