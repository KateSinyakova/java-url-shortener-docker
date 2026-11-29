package org.example;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;


class ShortLinkTest {

    @Test
    void newLinkHasZeroClicks() {
        ShortLink link = new ShortLink(
                "https://example.com",
                UUID.randomUUID(),
                5,
                3600
        );

        assertEquals(0, link.getClickCount());
    }


    @Test
    void clickIncreasesCounter() {
        ShortLink link = new ShortLink(
                "https://example.com",
                UUID.randomUUID(),
                5,
                3600
        );

        assertTrue(link.registerClick());
        assertEquals(1, link.getClickCount());
    }

    @Test
    void cannotExceedClickLimit() {
        ShortLink link = new ShortLink(
                "https://example.com",
                UUID.randomUUID(),
                2,
                3600
        );

        assertTrue(link.registerClick());
        assertTrue(link.registerClick());
        assertFalse(link.registerClick());

        assertEquals(2, link.getClickCount());
    }


    @Test
    void newLinkIsNotExpired() {
        ShortLink link = new ShortLink(
                "https://example.com",
                UUID.randomUUID(),
                5,
                3600
        );

        assertFalse(link.isExpired());
    }


    @Test
    void expiredLinkIsDetected() {
        ShortLink link = new ShortLink(
                "https://example.com",
                "test1234",
                UUID.randomUUID(),
                5,
                0,
                LocalDateTime.now().minusHours(2),
                3600
        );

        assertTrue(link.isExpired());
    }


    @Test
    void clickLimitCanBeChanged() {
        ShortLink link = new ShortLink(
                "https://example.com",
                UUID.randomUUID(),
                5,
                3600
        );

        link.setClickLimit(10);

        assertEquals(10, link.getClickLimit());
    }


    @Test
    void cannotSetZeroClickLimit() {
        ShortLink link = new ShortLink(
                "https://example.com",
                UUID.randomUUID(),
                5,
                3600
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> link.setClickLimit(0)
        );

        assertEquals(5, link.getClickLimit());
    }

    @Test
    void cannotSetLimitBelowClickCount() {
        ShortLink link = new ShortLink(
                "https://example.com",
                UUID.randomUUID(),
                5,
                3600
        );

        link.registerClick();
        link.registerClick();
        link.registerClick();

        assertThrows(
                IllegalArgumentException.class,
                () -> link.setClickLimit(2)
        );

        assertEquals(5, link.getClickLimit());
    }

}
