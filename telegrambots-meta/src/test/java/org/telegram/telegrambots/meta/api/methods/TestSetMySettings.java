package org.telegram.telegrambots.meta.api.methods;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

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
    void testRejectedFeedbackDenominatorsAndCallbackModes() {
        SetMySettings invalidDenominator = SetMySettings.builder()
                .inlineFeedbackShareDenominator(2)
                .build();
        SetMySettings invalidCallbackQueryMode = SetMySettings.builder()
                .callbackQueryMode("AUTO")
                .build();

        assertThrows(TelegramApiValidationException.class, invalidDenominator::validate);
        assertThrows(TelegramApiValidationException.class, invalidCallbackQueryMode::validate);
    }

    @Test
    void testBooleanResponsesDeserialize() throws Exception {
        SetMySettings method = new SetMySettings();

        assertTrue(method.deserializeResponse("{\"ok\":true,\"result\":true}"));
        assertFalse(method.deserializeResponse("{\"ok\":true,\"result\":false}"));
    }
}