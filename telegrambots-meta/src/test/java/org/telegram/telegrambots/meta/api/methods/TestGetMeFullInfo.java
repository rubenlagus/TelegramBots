package org.telegram.telegrambots.meta.api.methods;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.BotFullInfo;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.exceptions.TelegramApiRequestException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("removal")
class TestGetMeFullInfo {
    private static final String GET_ME_RESPONSE = "{\"ok\":true,\"result\":{\"id\":42,\"is_bot\":true,\"first_name\":\"Bot\",\"username\":\"sample_bot\",\"active_usernames\":[\"sample_bot\",\"sample\"],\"can_join_groups\":true,\"can_read_all_group_messages\":false,\"supports_guest_queries\":true,\"supports_inline_queries\":true,\"inline_query_placeholder\":\"Search\",\"needs_inline_query_location\":true,\"can_connect_to_business\":true,\"has_main_web_app\":false,\"has_topics_enabled\":true,\"allows_users_to_create_topics\":false,\"has_topic_sidebar\":true,\"can_manage_bots\":true,\"supports_join_request_queries\":true}}";

    @Test
    void testTypedAndLegacyRequestsDeserializeBotFullInfo() throws Exception {
        GetMeFullInfo typedRequest = new GetMeFullInfo();
        BotFullInfo typedResult = typedRequest.deserializeResponse(GET_ME_RESPONSE);
        GetMe legacyRequest = new GetMe();
        User legacyResult = legacyRequest.deserializeResponse(GET_ME_RESPONSE);

        assertEquals(GetMe.PATH, typedRequest.getMethod());
        assertInstanceOf(BotFullInfo.class, legacyResult);
        assertBotFields(typedResult);
        assertBotFields((BotFullInfo) legacyResult);
    }

    @Test
    void testTypedAndLegacyRequestsPreserveErrorResponses() {
        String errorResponse = "{\"ok\":false,\"error_code\":401,\"description\":\"Unauthorized\"}";

        TelegramApiRequestException typedException = assertThrows(TelegramApiRequestException.class,
                () -> new GetMeFullInfo().deserializeResponse(errorResponse));
        TelegramApiRequestException legacyException = assertThrows(TelegramApiRequestException.class,
                () -> new GetMe().deserializeResponse(errorResponse));

        assertEquals(401, typedException.getErrorCode());
        assertEquals(401, legacyException.getErrorCode());
    }

    private void assertBotFields(BotFullInfo botFullInfo) {
        assertEquals(42L, botFullInfo.getId());
        assertTrue(botFullInfo.getIsBot());
        assertEquals("Bot", botFullInfo.getFirstName());
        assertEquals("sample_bot", botFullInfo.getUserName());
        assertEquals(2, botFullInfo.getActiveUsernames().size());
        assertTrue(botFullInfo.getCanJoinGroups());
        assertEquals(false, botFullInfo.getCanReadAllGroupMessages());
        assertTrue(botFullInfo.getSupportsGuestQueries());
        assertTrue(botFullInfo.getSupportInlineQueries());
        assertEquals("Search", botFullInfo.getInlineQueryPlaceholder());
        assertTrue(botFullInfo.getNeedsInlineQueryLocation());
        assertTrue(botFullInfo.getCanConnectToBusiness());
        assertEquals(false, botFullInfo.getHasMainWebApp());
        assertTrue(botFullInfo.getHasTopicsEnabled());
        assertEquals(false, botFullInfo.getAllowsUsersToCreateTopics());
        assertTrue(botFullInfo.getHasTopicSidebar());
        assertTrue(botFullInfo.getCanManageBots());
        assertTrue(botFullInfo.getSupportsJoinRequestQueries());
    }
}