package org.telegram.telegrambots.meta.util;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.TelegramUrl;

import java.security.InvalidParameterException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TelegramUrlUtilsTest {
    private static final String TOKEN = "123456:AAbbCC";
    private static final String FILE_PATH = "photos/file_0.jpg";

    @Test
    void testDefaultUrlIsUsed() {
        assertEquals("https://api.telegram.org/file/bot" + TOKEN + "/photos/file_0.jpg",
                TelegramUrlUtils.getFileUrl(TelegramUrl.DEFAULT_URL, TOKEN, FILE_PATH));
    }

    @Test
    void testNullUrlFallsBackToDefault() {
        assertEquals("https://api.telegram.org/file/bot" + TOKEN + "/photos/file_0.jpg",
                TelegramUrlUtils.getFileUrl(null, TOKEN, FILE_PATH));
    }

    @Test
    void testCustomUrlWithPortIsUsed() {
        TelegramUrl telegramUrl = new TelegramUrl("http", "localhost", 8081, false);

        assertEquals("http://localhost:8081/file/bot" + TOKEN + "/photos/file_0.jpg",
                TelegramUrlUtils.getFileUrl(telegramUrl, TOKEN, FILE_PATH));
    }

    @Test
    void testDefaultPortIsOmitted() {
        TelegramUrl telegramUrl = new TelegramUrl("https", "api.telegram.org", 443, false);

        assertEquals("https://api.telegram.org/file/bot" + TOKEN + "/photos/file_0.jpg",
                TelegramUrlUtils.getFileUrl(telegramUrl, TOKEN, FILE_PATH));
    }

    @Test
    void testTestServerIsUsed() {
        TelegramUrl telegramUrl = new TelegramUrl("https", "api.telegram.org", 443, true);

        assertEquals("https://api.telegram.org/file/bot" + TOKEN + "/test/photos/file_0.jpg",
                TelegramUrlUtils.getFileUrl(telegramUrl, TOKEN, FILE_PATH));
    }

    @Test
    void testLeadingSlashInFilePathIsRemoved() {
        TelegramUrl telegramUrl = new TelegramUrl("http", "localhost", 8081, false);

        assertEquals("http://localhost:8081/file/bot" + TOKEN + "/photos/file_0.jpg",
                TelegramUrlUtils.getFileUrl(telegramUrl, TOKEN, "/" + FILE_PATH));
    }

    @Test
    void testMissingSchemaAndHostFallBackToDefault() {
        TelegramUrl telegramUrl = new TelegramUrl(null, null, 443, false);

        assertEquals("https://api.telegram.org/file/bot" + TOKEN + "/photos/file_0.jpg",
                TelegramUrlUtils.getFileUrl(telegramUrl, TOKEN, FILE_PATH));
    }

    @Test
    void testEmptyFilePathIsRejected() {
        assertThrows(InvalidParameterException.class,
                () -> TelegramUrlUtils.getFileUrl(TelegramUrl.DEFAULT_URL, TOKEN, ""));
    }

    @Test
    void testNullFilePathIsRejected() {
        assertThrows(InvalidParameterException.class,
                () -> TelegramUrlUtils.getFileUrl(TelegramUrl.DEFAULT_URL, TOKEN, null));
    }

    @Test
    void testEmptyBotTokenIsRejected() {
        assertThrows(InvalidParameterException.class,
                () -> TelegramUrlUtils.getFileUrl(TelegramUrl.DEFAULT_URL, "", FILE_PATH));
    }
}
