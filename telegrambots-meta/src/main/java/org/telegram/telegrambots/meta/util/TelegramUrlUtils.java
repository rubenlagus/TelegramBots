package org.telegram.telegrambots.meta.util;

import org.telegram.telegrambots.meta.TelegramUrl;

import java.security.InvalidParameterException;

public final class TelegramUrlUtils {
    private TelegramUrlUtils() { }

    /**
     * Builds the url used to download a file from the given Bot API server.
     *
     * @param telegramUrl Bot API server to download the file from, {@link TelegramUrl#DEFAULT_URL} if null
     * @param botToken token of the bot the file belongs to
     * @param filePath path of the file as returned by the Bot API
     * @return url to download the file
     */
    public static String getFileUrl(TelegramUrl telegramUrl, String botToken, String filePath) {
        if (botToken == null || botToken.isEmpty()) {
            throw new InvalidParameterException("Bot token can't be empty");
        }

        if (filePath == null || filePath.isEmpty()) {
            throw new InvalidParameterException("File path can't be empty");
        }

        TelegramUrl target = telegramUrl != null ? telegramUrl : TelegramUrl.DEFAULT_URL;
        String schema = target.getSchema() != null ? target.getSchema() : TelegramUrl.DEFAULT_URL.getSchema();
        String host = target.getHost() != null ? target.getHost() : TelegramUrl.DEFAULT_URL.getHost();

        String portPart = isDefaultPort(schema, target.getPort()) ? "" : ":" + target.getPort();
        String testPart = target.isTestServer() ? "/test" : "";
        String normalizedPath = filePath.startsWith("/") ? filePath.substring(1) : filePath;

        return String.format("%s://%s%s/file/bot%s%s/%s", schema, host, portPart, botToken, testPart, normalizedPath);
    }

    private static boolean isDefaultPort(String schema, int port) {
        if ("https".equalsIgnoreCase(schema)) {
            return port <= 0 || port == 443;
        }

        if ("http".equalsIgnoreCase(schema)) {
            return port <= 0 || port == 80;
        }

        return false;
    }
}
