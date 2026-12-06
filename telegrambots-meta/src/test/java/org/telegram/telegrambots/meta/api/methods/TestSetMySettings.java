package org.telegram.telegrambots.meta.api.methods;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.exceptions.TelegramApiRequestException;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestSetMySettings {
    private final JsonMapper jsonMapper = new JsonMapper();

    @Test
    void testAllSettingsSerializationPreservesFalseZeroAndEmptyString() throws Exception {
        SetMySettings settings = SetMySettings.builder()
                .supportsInlineQueries(false)
                .inlineQueryPlaceholder("")
                .needsInlineQueryLocation(false)
                .inlineFeedbackShareDenominator(0)
                .canJoinGroups(false)
                .canReadAllGroupMessages(false)
                .canConnectToBusiness(false)
                .canManageBots(false)
                .supportsGuestQueries(false)
                .supportsJoinRequestQueries(false)
                .hasTopicsEnabled(false)
                .allowsUsersToCreateTopics(false)
                .hasTopicSidebar(false)
                .canCommunicateWithBots(false)
                .callbackQueryMode("inline")
                .build();

        JsonNode json = jsonMapper.readTree(jsonMapper.writeValueAsString(settings));

        assertEquals(SetMySettings.PATH, json.get("method").stringValue());
        assertEquals("setMySettings", json.get("method").stringValue());
        for (String field : List.of("supports_inline_queries", "needs_inline_query_location", "can_join_groups",
                "can_read_all_group_messages", "can_connect_to_business", "can_manage_bots", "supports_guest_queries",
                "supports_join_request_queries", "has_topics_enabled", "allows_users_to_create_topics",
                "has_topic_sidebar", "can_communicate_with_bots")) {
            assertTrue(json.get(field).isBoolean(), field + " should be serialized as a JSON boolean");
        }
        assertTrue(json.get("inline_feedback_share_denominator").isIntegralNumber());
        assertFalse(json.get("supports_inline_queries").booleanValue());
        assertEquals("", json.get("inline_query_placeholder").stringValue());
        assertFalse(json.get("needs_inline_query_location").booleanValue());
        assertEquals(0, json.get("inline_feedback_share_denominator").intValue());
        assertFalse(json.get("can_join_groups").booleanValue());
        assertFalse(json.get("can_read_all_group_messages").booleanValue());
        assertFalse(json.get("can_connect_to_business").booleanValue());
        assertFalse(json.get("can_manage_bots").booleanValue());
        assertFalse(json.get("supports_guest_queries").booleanValue());
        assertFalse(json.get("supports_join_request_queries").booleanValue());
        assertFalse(json.get("has_topics_enabled").booleanValue());
        assertFalse(json.get("allows_users_to_create_topics").booleanValue());
        assertFalse(json.get("has_topic_sidebar").booleanValue());
        assertFalse(json.get("can_communicate_with_bots").booleanValue());
        assertEquals("inline", json.get("callback_query_mode").stringValue());
    }

    @Test
    void testSettingsDeserializeAllWireValuesIncludingExplicitDefaults() throws Exception {
        String json = "{\"supports_inline_queries\":false,\"inline_query_placeholder\":\"\","
                + "\"needs_inline_query_location\":false,\"inline_feedback_share_denominator\":0,"
                + "\"can_join_groups\":false,\"can_read_all_group_messages\":false,"
                + "\"can_connect_to_business\":false,\"can_manage_bots\":false,"
                + "\"supports_guest_queries\":false,\"supports_join_request_queries\":false,"
                + "\"has_topics_enabled\":false,\"allows_users_to_create_topics\":false,"
                + "\"has_topic_sidebar\":false,\"can_communicate_with_bots\":false,"
                + "\"callback_query_mode\":\"default\"}";

        SetMySettings settings = jsonMapper.readValue(json, SetMySettings.class);

        assertFalse(settings.getSupportsInlineQueries());
        assertEquals("", settings.getInlineQueryPlaceholder());
        assertFalse(settings.getNeedsInlineQueryLocation());
        assertEquals(0, settings.getInlineFeedbackShareDenominator());
        assertFalse(settings.getCanJoinGroups());
        assertFalse(settings.getCanReadAllGroupMessages());
        assertFalse(settings.getCanConnectToBusiness());
        assertFalse(settings.getCanManageBots());
        assertFalse(settings.getSupportsGuestQueries());
        assertFalse(settings.getSupportsJoinRequestQueries());
        assertFalse(settings.getHasTopicsEnabled());
        assertFalse(settings.getAllowsUsersToCreateTopics());
        assertFalse(settings.getHasTopicSidebar());
        assertFalse(settings.getCanCommunicateWithBots());
        assertEquals("default", settings.getCallbackQueryMode());
    }

    @Test
    void testNullSettingsAreOmitted() throws Exception {
        JsonNode json = jsonMapper.readTree(jsonMapper.writeValueAsString(SetMySettings.builder()
                .supportsInlineQueries(false)
                .build()));

        assertFalse(json.has("inline_query_placeholder"));
        assertFalse(json.has("inline_feedback_share_denominator"));
        assertFalse(json.has("can_join_groups"));
        assertFalse(json.has("callback_query_mode"));
        assertFalse(json.get("supports_inline_queries").booleanValue());
    }

    @Test
    void testEveryUnsetSettingIsOmittedFromEmptyRequest() throws Exception {
        JsonNode json = jsonMapper.readTree(jsonMapper.writeValueAsString(SetMySettings.builder().build()));
        List<String> settingFields = List.of("supports_inline_queries", "inline_query_placeholder",
                "needs_inline_query_location", "inline_feedback_share_denominator", "can_join_groups",
                "can_read_all_group_messages", "can_connect_to_business", "can_manage_bots",
                "supports_guest_queries", "supports_join_request_queries", "has_topics_enabled",
                "allows_users_to_create_topics", "has_topic_sidebar", "can_communicate_with_bots",
                "callback_query_mode");

        for (String field : settingFields) {
            assertFalse(json.has(field), field + " should be omitted when unset");
        }
        assertDoesNotThrow(() -> new SetMySettings().validate());
    }

    @Test
    void testTrueSettingsAndNonemptyPlaceholderAreSerialized() throws Exception {
        SetMySettings settings = SetMySettings.builder()
                .supportsInlineQueries(true)
                .inlineQueryPlaceholder("Search here")
                .needsInlineQueryLocation(true)
                .inlineFeedbackShareDenominator(1000)
                .canJoinGroups(true)
                .canReadAllGroupMessages(true)
                .canConnectToBusiness(true)
                .canManageBots(true)
                .supportsGuestQueries(true)
                .supportsJoinRequestQueries(true)
                .hasTopicsEnabled(true)
                .allowsUsersToCreateTopics(true)
                .hasTopicSidebar(true)
                .canCommunicateWithBots(true)
                .callbackQueryMode("auto")
                .build();
        JsonNode json = jsonMapper.readTree(jsonMapper.writeValueAsString(settings));

        assertTrue(json.get("supports_inline_queries").booleanValue());
        assertEquals("Search here", json.get("inline_query_placeholder").stringValue());
        assertTrue(json.get("needs_inline_query_location").booleanValue());
        assertEquals(1000, json.get("inline_feedback_share_denominator").intValue());
        assertTrue(json.get("can_join_groups").booleanValue());
        assertTrue(json.get("can_read_all_group_messages").booleanValue());
        assertTrue(json.get("can_connect_to_business").booleanValue());
        assertTrue(json.get("can_manage_bots").booleanValue());
        assertTrue(json.get("supports_guest_queries").booleanValue());
        assertTrue(json.get("supports_join_request_queries").booleanValue());
        assertTrue(json.get("has_topics_enabled").booleanValue());
        assertTrue(json.get("allows_users_to_create_topics").booleanValue());
        assertTrue(json.get("has_topic_sidebar").booleanValue());
        assertTrue(json.get("can_communicate_with_bots").booleanValue());
        assertEquals("auto", json.get("callback_query_mode").stringValue());
    }

    @Test
    void testBooleanSettingsAreMappedToTheirOwnJsonFields() throws Exception {
        Map<String, SetMySettings> individualSettings = Map.ofEntries(
                Map.entry("supports_inline_queries", SetMySettings.builder().supportsInlineQueries(true).build()),
                Map.entry("needs_inline_query_location", SetMySettings.builder().needsInlineQueryLocation(true).build()),
                Map.entry("can_join_groups", SetMySettings.builder().canJoinGroups(true).build()),
                Map.entry("can_read_all_group_messages", SetMySettings.builder().canReadAllGroupMessages(true).build()),
                Map.entry("can_connect_to_business", SetMySettings.builder().canConnectToBusiness(true).build()),
                Map.entry("can_manage_bots", SetMySettings.builder().canManageBots(true).build()),
                Map.entry("supports_guest_queries", SetMySettings.builder().supportsGuestQueries(true).build()),
                Map.entry("supports_join_request_queries", SetMySettings.builder().supportsJoinRequestQueries(true).build()),
                Map.entry("has_topics_enabled", SetMySettings.builder().hasTopicsEnabled(true).build()),
                Map.entry("allows_users_to_create_topics", SetMySettings.builder().allowsUsersToCreateTopics(true).build()),
                Map.entry("has_topic_sidebar", SetMySettings.builder().hasTopicSidebar(true).build()),
                Map.entry("can_communicate_with_bots", SetMySettings.builder().canCommunicateWithBots(true).build()));

        for (Map.Entry<String, SetMySettings> entry : individualSettings.entrySet()) {
            JsonNode json = jsonMapper.readTree(jsonMapper.writeValueAsString(entry.getValue()));
            assertEquals(2, json.size(), "Only method and the selected setting should be serialized");
            for (String field : individualSettings.keySet()) {
                assertEquals(field.equals(entry.getKey()), json.has(field), field + " should only be set by its own option");
            }
            assertTrue(json.get(entry.getKey()).booleanValue(), entry.getKey());
        }
    }

    @Test
    void testAllowedFeedbackDenominatorsAndCallbackModes() {
        for (Integer denominator : List.of(0, 1, 10, 100, 1000)) {
            SetMySettings settings = SetMySettings.builder()
                    .inlineFeedbackShareDenominator(denominator)
                    .build();
            assertDoesNotThrow(settings::validate);
        }

        for (String callbackQueryMode : List.of("default", "auto", "inline")) {
            SetMySettings settings = SetMySettings.builder()
                    .callbackQueryMode(callbackQueryMode)
                    .build();
            assertDoesNotThrow(settings::validate);
        }
    }

    @Test
    void testDefaultModeCanBeSentWithSparseSettings() throws Exception {
        JsonNode json = jsonMapper.readTree(jsonMapper.writeValueAsString(SetMySettings.builder()
                .callbackQueryMode("default")
                .inlineFeedbackShareDenominator(0)
                .build()));

        assertEquals("default", json.get("callback_query_mode").stringValue());
        assertTrue(json.get("inline_feedback_share_denominator").isIntegralNumber());
        assertEquals(0, json.get("inline_feedback_share_denominator").intValue());
        assertFalse(json.has("supports_inline_queries"));
        assertFalse(json.has("can_join_groups"));
    }

    @Test
    void testRejectedFeedbackDenominatorsAndCallbackModes() {
        for (Integer denominator : List.of(-1, 2, 9, 11, 99, 101, 999, 1001)) {
            SetMySettings invalidDenominator = SetMySettings.builder()
                    .inlineFeedbackShareDenominator(denominator)
                    .build();
            assertThrows(TelegramApiValidationException.class, invalidDenominator::validate);
        }

        for (String mode : List.of("", " ", " default", "default ", "AUTO", "unknown")) {
            SetMySettings invalidCallbackQueryMode = SetMySettings.builder()
                    .callbackQueryMode(mode)
                    .build();
            assertThrows(TelegramApiValidationException.class, invalidCallbackQueryMode::validate);
        }
    }

    @Test
    void testBooleanResponsesDeserialize() throws Exception {
        SetMySettings method = new SetMySettings();

        assertTrue(method.deserializeResponse("{\"ok\":true,\"result\":true}"));
        assertFalse(method.deserializeResponse("{\"ok\":true,\"result\":false}"));
    }

    @Test
    void testApiErrorResponseIsPreserved() {
        TelegramApiRequestException exception = assertThrows(TelegramApiRequestException.class,
                () -> new SetMySettings().deserializeResponse(
                        "{\"ok\":false,\"error_code\":400,\"description\":\"Bad Request\"}"));

        assertEquals(400, exception.getErrorCode());
        assertEquals("Bad Request", exception.getApiResponse());
    }
}