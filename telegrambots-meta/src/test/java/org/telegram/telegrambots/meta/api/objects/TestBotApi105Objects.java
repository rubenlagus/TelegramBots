package org.telegram.telegrambots.meta.api.objects;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.message.InaccessibleMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestBotApi105Objects {
    private final JsonMapper mapper = new JsonMapper();

    @Test
    void testWriteAccessAllowedInviterDeserializesOnMessage() {
        String json = "{\"message_id\":1,\"date\":1700000000,\"chat\":{\"id\":7,\"type\":\"private\"},"
                + "\"write_access_allowed\":{\"inviter\":{\"id\":99,\"is_bot\":false,\"first_name\":\"Owner\"}}}";

        Message message = mapper.readValue(json, Message.class);

        assertTrue(message.hasWriteAccessAllowed());
        assertEquals(99L, message.getWriteAccessAllowed().getInviter().getId());
        assertEquals("Owner", message.getWriteAccessAllowed().getInviter().getFirstName());
    }

    @Test
    void testWriteAccessAllowedInviterIsOptional() {
        WriteAccessAllowed writeAccessAllowed = mapper.readValue("{\"from_request\":true}", WriteAccessAllowed.class);

        assertTrue(writeAccessAllowed.getFromRequest());
        assertNull(writeAccessAllowed.getInviter());
    }

    @Test
    void testWriteAccessAllowedInviterRoundTrips() throws Exception {
        WriteAccessAllowed original = mapper.readValue("{\"from_request\":true,\"inviter\":{"
                + "\"id\":4503599627370495,\"is_bot\":false,\"first_name\":\"Owner\"}}",
                WriteAccessAllowed.class);

        WriteAccessAllowed roundTrip = mapper.readValue(mapper.writeValueAsString(original), WriteAccessAllowed.class);

        assertTrue(roundTrip.getFromRequest());
        assertEquals(4503599627370495L, roundTrip.getInviter().getId());
        assertEquals("Owner", roundTrip.getInviter().getFirstName());
    }

    @Test
    void testCallbackQueryCanContainAccessibleMessage() {
        Update update = deserializeCallbackUpdate("{\"id\":\"query\",\"from\":{\"id\":42,\"is_bot\":false,"
                + "\"first_name\":\"User\"},\"message\":{\"message_id\":3,\"date\":1700000000,"
                + "\"chat\":{\"id\":42,\"type\":\"private\"}},\"data\":\"button\"}");

        assertInstanceOf(Message.class, update.getCallbackQuery().getMessage());
        assertNull(update.getCallbackQuery().getInlineMessageId());
    }

    @Test
    void testCallbackQueryCanContainInaccessibleMessage() {
        Update update = deserializeCallbackUpdate("{\"id\":\"query\",\"from\":{\"id\":42,\"is_bot\":false,"
                + "\"first_name\":\"User\"},\"message\":{\"message_id\":3,\"date\":0,"
                + "\"chat\":{\"id\":42,\"type\":\"private\"}},\"data\":\"button\"}");

        assertInstanceOf(InaccessibleMessage.class, update.getCallbackQuery().getMessage());
        assertNull(update.getCallbackQuery().getInlineMessageId());
    }

    @Test
    void testCallbackQueryCanUseInlineMessageIdInsteadOfMessage() {
        Update update = deserializeCallbackUpdate("{\"id\":\"query\",\"from\":{\"id\":42,\"is_bot\":false,"
                + "\"first_name\":\"User\"},\"inline_message_id\":\"inline-id\",\"data\":\"button\"}");

        assertNull(update.getCallbackQuery().getMessage());
        assertEquals("inline-id", update.getCallbackQuery().getInlineMessageId());
    }

    private Update deserializeCallbackUpdate(String callbackQuery) {
        return mapper.readValue("{\"update_id\":1,\"callback_query\":" + callbackQuery + "}", Update.class);
    }
}