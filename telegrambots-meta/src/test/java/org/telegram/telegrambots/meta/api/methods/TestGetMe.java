package org.telegram.telegrambots.meta.api.methods;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.BotFullInfo;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.exceptions.TelegramApiRequestException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.ObjectStreamClass;
import java.lang.reflect.ParameterizedType;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("removal")
class TestGetMe {
    private static final String GET_ME_RESPONSE = "{\"ok\":true,\"result\":{\"id\":42,\"is_bot\":true,\"first_name\":\"Bot\",\"username\":\"sample_bot\",\"active_usernames\":[\"sample_bot\",\"sample\"],\"can_join_groups\":true,\"can_read_all_group_messages\":false,\"supports_guest_queries\":true,\"supports_inline_queries\":true,\"inline_query_placeholder\":\"Search\",\"needs_inline_query_location\":true,\"can_connect_to_business\":true,\"has_main_web_app\":false,\"has_topics_enabled\":true,\"allows_users_to_create_topics\":false,\"has_topic_sidebar\":true,\"can_manage_bots\":true,\"supports_join_request_queries\":true}}";
    private final JsonMapper mapper = new JsonMapper();

    @Test
    void testGetMeDeserializesFullBotInfo() throws Exception {
        GetMe request = new GetMe();
        BotFullInfo result = request.deserializeResponse(GET_ME_RESPONSE);

        assertEquals(GetMe.PATH, request.getMethod());
        assertEquals(BotFullInfo.class, GetMe.class.getMethod("deserializeResponse", String.class).getReturnType());
        assertEquals(BotFullInfo.class, ((ParameterizedType) GetMe.class.getGenericSuperclass()).getActualTypeArguments()[0]);
        assertInstanceOf(User.class, result);
        assertBotFields(result);
        JsonNode json = mapper.readTree(mapper.writeValueAsString(result));
        assertTrue(json.has("active_usernames"));
        assertTrue(json.has("inline_query_placeholder"));
        assertTrue(json.has("needs_inline_query_location"));
        assertTrue(json.has("has_topic_sidebar"));
    }

    @Test
    void getMeContinuesCallingOverridableTwoArgumentDeserializer() throws Exception {
        BotFullInfo sentinel = BotFullInfo.builder().id(7L).firstName("Override").isBot(true).build();
        GetMe request = new GetMe() {
            @Override
            public BotFullInfo deserializeResponse(String answer, Class<BotFullInfo> returnClass) {
                assertEquals(BotFullInfo.class, returnClass);
                return sentinel;
            }
        };

        assertEquals(sentinel, request.deserializeResponse("not json"));
    }

    @Test
    void testGetMeReturnsBotFullInfoCompatibleWithUserAndBotFullInfoHasStableSerialVersionUid() throws Exception {
        String response = "{\"ok\":true,\"result\":{\"id\":42,\"is_bot\":true,\"first_name\":\"Bot\"}}";
        BotFullInfo fullInfo = new GetMe().deserializeResponse(response);
        User user = fullInfo;

        assertEquals(BotFullInfo.class, fullInfo.getClass());
        assertEquals(42L, user.getId());
        assertEquals("Bot", user.getFirstName());
        assertTrue(user.getIsBot());
        assertEquals(1L, ObjectStreamClass.lookup(BotFullInfo.class).getSerialVersionUID());
    }

    @Test
    void botFullInfoEqualityIncludesEveryNewSetting() throws Exception {
        BotFullInfo baseline = new GetMe().deserializeResponse(GET_ME_RESPONSE);
        List<String> changedResponses = List.of(
                GET_ME_RESPONSE.replace("\"sample\"", "\"changed\""),
                GET_ME_RESPONSE.replace("\"inline_query_placeholder\":\"Search\"", "\"inline_query_placeholder\":\"Different\""),
                GET_ME_RESPONSE.replace("\"needs_inline_query_location\":true", "\"needs_inline_query_location\":false"),
                GET_ME_RESPONSE.replace("\"has_topic_sidebar\":true", "\"has_topic_sidebar\":false"));

        for (String changedResponse : changedResponses) {
            BotFullInfo changed = new GetMe().deserializeResponse(changedResponse);
            assertNotEquals(baseline, changed);
            assertEquals(2, new java.util.HashSet<>(List.of(baseline, changed)).size());
        }
    }

    @Test
    void testBotFullInfoJsonRoundTripPreservesAllSettings() throws Exception {
        BotFullInfo original = new GetMe().deserializeResponse(GET_ME_RESPONSE);

        JsonNode json = mapper.readTree(mapper.writeValueAsString(original));
        BotFullInfo roundTrip = mapper.readValue(json.toString(), BotFullInfo.class);

        assertEquals(2, json.get("active_usernames").size());
        assertEquals("Search", json.get("inline_query_placeholder").stringValue());
        assertTrue(json.get("needs_inline_query_location").booleanValue());
        assertTrue(json.get("has_topic_sidebar").booleanValue());
        assertBotFields(roundTrip);
    }

    @Test
    void testOptionalBotFieldsCanBeFalseOrOmittedAndLargeIdsArePreserved() throws Exception {
        String response = "{\"ok\":true,\"result\":" + "{"
                + "\"id\":4503599627370495,\"is_bot\":true,\"first_name\":\"Bot\","
                + "\"needs_inline_query_location\":false,\"has_topic_sidebar\":false}}";
        BotFullInfo bot = new GetMe().deserializeResponse(response);
        JsonNode json = mapper.readTree(mapper.writeValueAsString(bot));

        assertEquals(4503599627370495L, bot.getId());
        assertEquals(false, bot.getNeedsInlineQueryLocation());
        assertEquals(false, bot.getHasTopicSidebar());
        assertNull(bot.getActiveUsernames());
        assertNull(bot.getInlineQueryPlaceholder());
        assertFalse(json.has("active_usernames"));
        assertFalse(json.has("inline_query_placeholder"));
    }

    @Test
    void testGetMePreservesErrorResponses() {
        String errorResponse = "{\"ok\":false,\"error_code\":401,\"description\":\"Unauthorized\"}";

        TelegramApiRequestException exception = assertThrows(TelegramApiRequestException.class,
                () -> new GetMe().deserializeResponse(errorResponse));

        assertEquals(401, exception.getErrorCode());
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