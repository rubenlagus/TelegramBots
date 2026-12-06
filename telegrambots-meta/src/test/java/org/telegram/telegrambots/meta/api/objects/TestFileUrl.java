package org.telegram.telegrambots.meta.api.objects;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.TelegramUrl;

import java.security.InvalidParameterException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TestFileUrl {

    private static final String TOKEN = "123456:AAbbCC";
    private static final String FILE_PATH = "photos/file_0.jpg";

    @Test
    public void testDefaultUrlIsUsed() {
        File file = fileWithPath(FILE_PATH);

        assertEquals("https://api.telegram.org/file/bot" + TOKEN + "/photos/file_0.jpg", file.getFileUrl(TOKEN));
    }

    @Test
    public void testCustomUrlWithPortIsUsed() {
        File file = fileWithPath(FILE_PATH);
        TelegramUrl telegramUrl = new TelegramUrl("http", "localhost", 8081, false);

        assertEquals("http://localhost:8081/file/bot" + TOKEN + "/photos/file_0.jpg",
                file.getFileUrl(telegramUrl, TOKEN));
    }

    @Test
    public void testDefaultPortIsOmitted() {
        File file = fileWithPath(FILE_PATH);
        TelegramUrl telegramUrl = new TelegramUrl("https", "api.telegram.org", 443, false);

        assertEquals("https://api.telegram.org/file/bot" + TOKEN + "/photos/file_0.jpg",
                file.getFileUrl(telegramUrl, TOKEN));
    }

    @Test
    public void testTestServerIsUsed() {
        File file = fileWithPath(FILE_PATH);
        TelegramUrl telegramUrl = new TelegramUrl("https", "api.telegram.org", 443, true);

        assertEquals("https://api.telegram.org/file/bot" + TOKEN + "/test/photos/file_0.jpg",
                file.getFileUrl(telegramUrl, TOKEN));
    }

    @Test
    public void testLeadingSlashInFilePathIsRemoved() {
        File file = fileWithPath("/" + FILE_PATH);
        TelegramUrl telegramUrl = new TelegramUrl("http", "localhost", 8081, false);

        assertEquals("http://localhost:8081/file/bot" + TOKEN + "/photos/file_0.jpg",
                file.getFileUrl(telegramUrl, TOKEN));
    }

    @Test
    public void testNullTelegramUrlFallsBackToDefault() {
        File file = fileWithPath(FILE_PATH);

        assertEquals("https://api.telegram.org/file/bot" + TOKEN + "/photos/file_0.jpg",
                file.getFileUrl((TelegramUrl) null, TOKEN));
    }

    @Test
    public void testEmptyFilePathIsRejected() {
        File file = fileWithPath("");

        assertThrows(InvalidParameterException.class, () -> file.getFileUrl(TOKEN));
    }

    @Test
    public void testEmptyBotTokenIsRejected() {
        File file = fileWithPath(FILE_PATH);

        assertThrows(InvalidParameterException.class, () -> file.getFileUrl(""));
    }

    private static File fileWithPath(String filePath) {
        File file = new File();
        file.setFilePath(filePath);
        return file;
    }
}
