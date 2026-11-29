package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class UserStorage {

    private final Path file = Path.of("users.txt");

    public Set<UUID> loadUsers() throws IOException {
        Set<UUID> users = new HashSet<>();

        if (Files.notExists(file)) {
            return users;
        }

        for (String line : Files.readAllLines(file)) {
            String value = line.trim();

            if (value.isEmpty()) {
                continue;
            }

            users.add(UUID.fromString(value));
        }

        return users;
    }

    public void saveUser(UUID userId) throws IOException {
        Files.writeString(
                file,
                userId + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }
}
