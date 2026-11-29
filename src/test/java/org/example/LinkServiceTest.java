package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.time.LocalDateTime;
import java.util.List;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LinkServiceTest {

    @TempDir
    Path tempDir;

    private LinkService service;
    private UUID userId;

    @BeforeEach
    void setUp() {
        LinkStorage storage = new LinkStorage(
                tempDir.resolve("links.txt")
        );

        service = new LinkService(new AppConfig(), storage);
        userId = UUID.randomUUID();
    }

    @Test
    void canCreateLink() {
        ShortLink link = service.createLink(
                "https://example.com", userId, 5
        );

        assertNotNull(link);
        assertEquals("https://example.com", link.getOriginalUrl());
        assertEquals(userId, link.getOwnerId());
        assertEquals(5, link.getClickLimit());
        assertEquals(1, service.getLinksCount());
    }


    @Test
    void canFindCreatedLink() {
        ShortLink link = service.createLink(
                "https://example.com", userId, 5
        );

        ShortLink found = service.findLink(link.getShortUrl());

        assertEquals(link, found);
    }


    @Test
    void differentUsersGetDifferentShortLinks() {
        ShortLink first = service.createLink(
                "https://example.com", userId, 5
        );

        ShortLink second = service.createLink(
                "https://example.com", UUID.randomUUID(), 5
        );

        assertNotEquals(first.getShortUrl(), second.getShortUrl());
        assertEquals(2, service.getLinksCount());
    }


    @Test
    void ownerCanDeleteLink() {
        ShortLink link = service.createLink(
                "https://example.com", userId, 5
        );

        service.deleteLink(link.getShortUrl(), userId);

        assertNull(service.findLink(link.getShortUrl()));
        assertEquals(0, service.getLinksCount());
    }


    @Test
    void anotherUserCannotDeleteLink() {
        ShortLink link = service.createLink(
                "https://example.com", userId, 5
        );

        UUID anotherUser = UUID.randomUUID();

        service.deleteLink(link.getShortUrl(), anotherUser);

        assertNotNull(service.findLink(link.getShortUrl()));
        assertEquals(1, service.getLinksCount());
    }


    @Test
    void ownerCanUpdateClickLimit() {
        ShortLink link = service.createLink(
                "https://example.com", userId, 5
        );

        service.updateClickLimit(
                link.getShortUrl(), userId, 10
        );

        assertEquals(10, link.getClickLimit());
    }


    @Test
    void anotherUserCannotUpdateClickLimit() {
        ShortLink link = service.createLink(
                "https://example.com", userId, 5
        );

        UUID anotherUser = UUID.randomUUID();

        service.updateClickLimit(
                link.getShortUrl(), anotherUser, 10
        );

        assertEquals(5, link.getClickLimit());
    }


    @Test
    void cannotCreateLinkWithInvalidUrl() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.createLink("hello", userId, 5)
        );

        assertEquals(0, service.getLinksCount());
    }


    @Test
    void cannotCreateLinkWithEmptyUrl() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.createLink("", userId, 5)
        );

        assertEquals(0, service.getLinksCount());
    }


    @Test
    void cannotCreateLinkWithoutHost() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.createLink("https://", userId, 5)
        );

        assertEquals(0, service.getLinksCount());
    }


    @Test
    void cannotCreateLinkWithNegativeLimit() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.createLink(
                        "https://example.com", userId, -5
                )
        );

        assertEquals(0, service.getLinksCount());
    }

    @Test
    void canOpenShortLink() {
        ShortLink link = service.createLink(
                "https://example.com", userId, 5
        );

        String result = service.openLink(link.getShortUrl());

        assertEquals("https://example.com", result);
        assertEquals(1, link.getClickCount());
    }


    @Test
    void cannotOpenLinkAfterLimitReached() {
        ShortLink link = service.createLink(
                "https://example.com", userId, 1
        );

        service.openLink(link.getShortUrl());

        String result = service.openLink(link.getShortUrl());

        assertEquals("Лимит переходов исчерпан", result);
        assertEquals(1, link.getClickCount());
    }

    @Test
    void cannotOpenNonExistingLink() {
        String result = service.openLink("short.ly/notfound");

        assertEquals("Ссылка не найдена", result);
    }


    @Test
    void expiredLinkIsNotLoadedFromStorage() throws Exception {
        ShortLink expiredLink = new ShortLink(
                "https://example.com",
                "expired1",
                userId,
                5,
                0,
                LocalDateTime.now().minusHours(2),
                3600
        );

        LinkStorage storage = new LinkStorage(
                tempDir.resolve("links.txt")
        );

        storage.saveLinks(List.of(expiredLink));

        LinkService restoredService =
                new LinkService(new AppConfig(), storage);

        assertEquals(0, restoredService.getLinksCount());
        assertNull(restoredService.findLink(expiredLink.getShortUrl()));
    }


    @Test
    void cleanupDoesNotRemoveActiveLink() {
        ShortLink link = service.createLink(
                "https://example.com", userId, 5
        );

        service.removeExpiredLinks();

        assertNotNull(service.findLink(link.getShortUrl()));
        assertEquals(1, service.getLinksCount());
    }


}
