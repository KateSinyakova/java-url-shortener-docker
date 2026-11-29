package org.example;

import java.util.Map;
import java.util.UUID;
import java.awt.Desktop;
import java.net.URI;
import java.util.concurrent.ConcurrentHashMap;
import java.io.IOException;
import java.net.URISyntaxException;

public class LinkService {
    private final AppConfig config;
    private final LinkStorage storage;


    public LinkService(AppConfig config) {
        this(config, new LinkStorage());
    }

    public LinkService(AppConfig config, LinkStorage storage) {
        this.config = config;
        this.storage = storage;

        try {
            for (ShortLink link : storage.loadLinks()) {
                if (!link.isExpired()) {
                    links.put(link.getShortUrl(), link);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Ошибка загрузки ссылок", e
            );
        }
    }


    private final Map<String, ShortLink> links =
            new ConcurrentHashMap<>();

    public synchronized ShortLink createLink(String originalUrl, UUID userId, int clickLimit) {


        if (originalUrl == null || originalUrl.isBlank()) {
            throw new IllegalArgumentException("URL не может быть пустым");
        }

        try {
            URI uri = new URI(originalUrl);

            String scheme = uri.getScheme();

            if (scheme == null ||
                    !(scheme.equalsIgnoreCase("http") ||
                            scheme.equalsIgnoreCase("https")) ||
                    uri.getHost() == null) {
                throw new IllegalArgumentException("Некорректный URL");
            }

        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Некорректный URL", e);
        }


        if (clickLimit <= 0) {
            throw new IllegalArgumentException("Лимит должен быть больше нуля");
        }

        ShortLink link;
        String shortUrl;

        do {
            link = new ShortLink(
                    originalUrl,
                    userId,
                    clickLimit,
                    config.getTtlSeconds()
            );
            shortUrl = link.getShortUrl();
        } while (links.containsKey(shortUrl));

        links.put(shortUrl, link);
        saveLinks();
        return link;
    }

    public ShortLink findLink(String shortUrl) {
        return links.get(shortUrl);
    }

    public void showAllLinks() {

        if (links.isEmpty()) {
            System.out.println("Ссылок пока нет");
            return;
        }

        for (ShortLink link : links.values()) {
            System.out.println(
                    link.getShortUrl() + " -> " + link.getOriginalUrl()
            );
        }
    }

    public int getLinksCount() {
        return links.size();
    }


    public synchronized String openLink(String shortUrl) {
        ShortLink link = links.get(shortUrl);

        if (link == null) {
            return "Ссылка не найдена";
        }

        if (link.isExpired()) {
            links.remove(shortUrl);
            saveLinks();
            return "Срок действия ссылки истёк";
        }

        if (!link.registerClick()) {
            return "Лимит переходов исчерпан";
        }

        saveLinks();

        if (link.getClickCount() == link.getClickLimit()) {
            System.out.println(
                    "\n[Уведомление] Лимит переходов исчерпан: "
                            + link.getShortUrl()
            );
        }

        return link.getOriginalUrl();
    }


    public void openInBrowser(String shortUrl) {
        String result = openLink(shortUrl);

        if (!result.startsWith("http://") &&
                !result.startsWith("https://")) {
            System.out.println(result);
            return;
        }

        try {
            Desktop.getDesktop().browse(URI.create(result));
            System.out.println("Ссылка открыта в браузере");
        } catch (Exception e) {
            System.out.println("Не удалось открыть браузер: " + e.getMessage());
        }
    }

    public synchronized void removeExpiredLinks() {
        links.entrySet().removeIf(entry -> {
            ShortLink link = entry.getValue();

            if (link.isExpired()) {
                System.out.println("\n\n[Уведомление] Срок действия ссылки истёк: "
                        + link.getShortUrl());
                System.out.print("Выберите действие: ");
                return true;
            }

            return false;
        });
        saveLinks();
    }


    public synchronized boolean deleteLink(String shortUrl, UUID userId) {
        ShortLink link = links.get(shortUrl);

        if (link == null) {
            System.out.println("Ссылка не найдена");
            return false;
        }

        if (!link.getOwnerId().equals(userId)) {
            System.out.println("Ошибка: вы не владелец ссылки");
            return false;
        }

        links.remove(shortUrl);
        saveLinks();
        System.out.println("Ссылка успешно удалена");

        return true;
    }


    public synchronized boolean updateClickLimit(
            String shortUrl,
            UUID userId,
            int newLimit
    ) {
        ShortLink link = links.get(shortUrl);

        if (link == null) {
            System.out.println("Ссылка не найдена");
            return false;
        }

        if (!link.getOwnerId().equals(userId)) {
            System.out.println("Ошибка: вы не владелец ссылки");
            return false;
        }

        try {
            link.setClickLimit(newLimit);
            saveLinks();
            System.out.println("Лимит успешно изменён");
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }


    public void showUserLinks(UUID userId) {
        boolean found = false;

        for (ShortLink link : links.values()) {
            if (link.getOwnerId().equals(userId)) {
                System.out.println(
                        link.getShortUrl() + " -> " + link.getOriginalUrl()
                                + " | Переходы: " + link.getClickCount()
                                + "/" + link.getClickLimit()
                );
                found = true;
            }
        }

        if (!found) {
            System.out.println("У вас пока нет ссылок");
        }
    }


    private void saveLinks() {
        try {
            storage.saveLinks(links.values());
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Не удалось сохранить ссылки", e
            );
        }
    }


}
