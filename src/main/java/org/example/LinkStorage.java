package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LinkStorage {

    private final Path file;

    public LinkStorage() {
        this(Path.of("links.txt"));
    }

    public LinkStorage(Path file) {
        this.file = file;
    }

    public void saveLinks(Collection<ShortLink> links) throws IOException {
        String content = links.stream()
                .map(this::serialize)
                .collect(Collectors.joining(System.lineSeparator()));

        Files.writeString(file, content);
    }

    private String serialize(ShortLink link) {
        return String.join("\t",
                link.getOriginalUrl(),
                link.getShortCode(),
                link.getOwnerId().toString(),
                String.valueOf(link.getClickLimit()),
                String.valueOf(link.getClickCount()),
                link.getCreatedAt().toString(),
                String.valueOf(link.getTtlSeconds())
        );
    }


    public List<ShortLink> loadLinks() throws IOException {
        List<ShortLink> links = new ArrayList<>();

        if (Files.notExists(file)) {
            return links;
        }

        for (String line : Files.readAllLines(file)) {
            if (line.isBlank()) {
                continue;
            }

            links.add(deserialize(line));
        }

        return links;
    }

    private ShortLink deserialize(String line) {
        String[] data = line.split("\t", -1);

        if (data.length != 7) {
            throw new IllegalArgumentException(
                    "Некорректная запись ссылки в файле"
            );
        }

        return new ShortLink(
                data[0],
                data[1],
                UUID.fromString(data[2]),
                Integer.parseInt(data[3]),
                Integer.parseInt(data[4]),
                LocalDateTime.parse(data[5]),
                Long.parseLong(data[6])
        );
    }

}