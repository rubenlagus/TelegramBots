package org.telegram.telegrambots.client.jetty;

import okhttp3.HttpUrl;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.eclipse.jetty.client.HttpClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.TelegramUrl;
import org.telegram.telegrambots.meta.api.methods.send.SendPaidMedia;
import org.telegram.telegrambots.meta.api.objects.media.paid.InputPaidMediaPhoto;
import org.telegram.telegrambots.meta.api.objects.suggestedpost.SuggestedPostParameters;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JettySendPaidMediaTest {
    private MockWebServer server;
    private HttpClient httpClient;
    private JettyTelegramClient client;

    @BeforeEach
    void setUp() throws Exception {
        server = new MockWebServer();
        server.start();
        HttpUrl url = server.url("/");
        httpClient = new HttpClient();
        httpClient.start();
        client = new JettyTelegramClient(httpClient, "token",
                TelegramUrl.builder().schema(url.scheme()).host(url.host()).port(url.port()).build());
    }

    @AfterEach
    void tearDown() throws Exception {
        httpClient.stop();
        server.shutdown();
    }

    @Test
    void sendPaidMediaIncludesDirectMessagesTopicAndSuggestedPostParameters() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200)
                .setBody("{\"ok\":true,\"result\":{\"message_id\":42,\"date\":123,\"chat\":{\"id\":99,\"type\":\"private\"}}}"));
        SendPaidMedia method = SendPaidMedia.builder()
                .chatId("99")
                .directMessagesTopicId(7)
                .starCount(10)
                .media(List.of(new InputPaidMediaPhoto("file-id")))
                .suggestedPostParameters(SuggestedPostParameters.builder().sendDate(1700000000).build())
                .build();

        client.execute(method);

        String body = server.takeRequest().getBody().readUtf8();
        assertTrue(body.contains("direct_messages_topic_id"), body);
        assertTrue(body.contains("suggested_post_parameters"), body);
        assertTrue(body.contains("1700000000"), body);
    }
}
