package org.telegram.telegrambots.abilitybots.api.util;

import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.abilitybots.api.objects.Flag;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.boost.ChatBoost;
import org.telegram.telegrambots.meta.api.objects.boost.ChatBoostSourcePremium;
import org.telegram.telegrambots.meta.api.objects.boost.ChatBoostUpdated;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.message.MessageGenerationStopped;
import org.telegram.telegrambots.meta.api.objects.payments.BotSubscriptionUpdated;
import org.telegram.telegrambots.meta.api.objects.reactions.MessageReactionCountUpdated;
import org.telegram.telegrambots.meta.api.objects.reactions.MessageReactionUpdated;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AbilityUtilsTest {

    @Test
    void testWidgetQueryRouting() throws Exception {
        JsonMapper mapper = new JsonMapper();
        String query = "\"id\":\"q\",\"from\":{\"id\":123,\"first_name\":\"A\",\"is_bot\":false},"
                + "\"chat_instance\":\"i\",\"type\":{\"type\":\"data\"},\"data\":\"a\"";
        Update inGroup = mapper.readValue("{\"update_id\":1,\"widget_query\":{" + query
                + ",\"chat\":{\"id\":456,\"type\":\"group\"}}}", Update.class);
        assertTrue(Flag.WIDGET_QUERY.test(inGroup));
        assertEquals(123L, AbilityUtils.getUser(inGroup).getId());
        assertEquals(456L, AbilityUtils.getChatId(inGroup));
        assertTrue(AbilityUtils.isGroupUpdate(inGroup));
        assertEquals(456L, AbilityUtils.getReplyFlowKey(inGroup));
        Update inline = mapper.readValue("{\"update_id\":2,\"widget_query\":{" + query
                + ",\"chat_type\":\"group\"}}", Update.class);
        assertEquals(null, AbilityUtils.getChatId(inline));
        assertTrue(AbilityUtils.isGroupUpdate(inline));
        assertEquals(Boolean.FALSE, AbilityUtils.isWidgetQueryFromUserChat(inline));
        assertEquals("widget-chat-instance:i", AbilityUtils.getReplyFlowKey(inline));
        Update supergroup = mapper.readValue("{\"update_id\":7,\"widget_query\":{" + query
                + ",\"chat_type\":\"supergroup\"}}", Update.class);
        assertEquals(Boolean.FALSE, AbilityUtils.isWidgetQueryFromUserChat(supergroup));
        Update channel = mapper.readValue("{\"update_id\":8,\"widget_query\":{" + query
                + ",\"chat_type\":\"channel\"}}", Update.class);
        assertEquals(null, AbilityUtils.isWidgetQueryFromUserChat(channel));
        Update shared = mapper.readValue("{\"update_id\":3,\"shared_widget_query\":{" + query
                + ",\"widget_id\":\"w\"}}", Update.class);
        assertTrue(Flag.SHARED_WIDGET_QUERY.test(shared));
        assertEquals(123L, AbilityUtils.getUser(shared).getId());
        assertEquals(null, AbilityUtils.getChatId(shared));
        assertEquals(null, AbilityUtils.getReplyFlowKey(shared));
        assertEquals(null, AbilityUtils.isWidgetQueryFromUserChat(shared));
        assertFalse(AbilityUtils.isUserMessage(shared));
        Update privateInline = mapper.readValue("{\"update_id\":4,\"widget_query\":{" + query
                + ",\"chat_type\":\"private\"}}", Update.class);
        assertEquals(Boolean.TRUE, AbilityUtils.isWidgetQueryFromUserChat(privateInline));
        Update senderInline = mapper.readValue("{\"update_id\":6,\"widget_query\":{" + query
                + ",\"chat_type\":\"sender\"}}", Update.class);
        assertEquals(Boolean.TRUE, AbilityUtils.isWidgetQueryFromUserChat(senderInline));
        Update unknown = mapper.readValue("{\"update_id\":5,\"widget_query\":{" + query + "}}", Update.class);
        assertEquals(null, AbilityUtils.isWidgetQueryFromUserChat(unknown));
    }

    @Test
    void testInlineCallbackQueryWithoutMessageUsesChatInstanceSafely() throws Exception {
        JsonMapper mapper = new JsonMapper();
        Update update = mapper.readValue("{\"update_id\":9,\"callback_query\":{\"id\":\"query\","
                + "\"from\":{\"id\":123,\"first_name\":\"A\",\"is_bot\":false},"
                + "\"inline_message_id\":\"inline-id\",\"chat_instance\":\"instance\",\"data\":\"x\"}}",
                Update.class);

        assertTrue(Flag.CALLBACK_QUERY.test(update));
        assertEquals(123L, AbilityUtils.getUser(update).getId());
        assertEquals(null, AbilityUtils.getChatId(update));
        assertFalse(AbilityUtils.isGroupUpdate(update));
        assertFalse(AbilityUtils.isSuperGroupUpdate(update));
        assertFalse(AbilityUtils.isUserMessage(update));
        assertEquals("callback-chat-instance:instance", AbilityUtils.getReplyFlowKey(update));
    }

    @Test
    void testGetUserFromGuestMessage() {
        User user = User.builder().id(123L).firstName("Guest").isBot(false).build();
        Update update = new Update();
        update.setGuestMessage(Message.builder().from(user).build());
        assertEquals(user, AbilityUtils.getUser(update));
    }

    @Test
    void testGetChatIdFromGuestMessage() {
        User user = User.builder().id(123L).firstName("Guest").isBot(false).build();
        Update update = new Update();
        update.setGuestMessage(Message.builder()
                .from(user)
                .chat(Chat.builder().id(123L).type("private").build())
                .build());
        assertEquals(123L, AbilityUtils.getChatId(update));
    }

    @Test
    void testIsGroupUpdateFromGuestMessage() {
        Update update = new Update();
        update.setGuestMessage(Message.builder().chat(Chat.builder().id(456L).type("group").build()).build());
        assertTrue(AbilityUtils.isGroupUpdate(update));
    }

    @Test
    void testIsSuperGroupUpdateFromGuestMessage() {
        Update update = new Update();
        update.setGuestMessage(Message.builder().chat(Chat.builder().id(456L).type("supergroup").build()).build());
        assertTrue(AbilityUtils.isSuperGroupUpdate(update));
    }

    @Test
    void testGetUserFromMessageReaction() {
        User user = User.builder().id(123L).firstName("John").isBot(false).build();
        Update update = new Update();
        update.setMessageReaction(MessageReactionUpdated.builder().user(user).build());
        assertEquals(user, AbilityUtils.getUser(update));
    }

    @Test
    void testGetChatIdFromMessageReaction() {
        Chat chat = Chat.builder().id(456L).type("private").build();
        Update update = new Update();
        update.setMessageReaction(MessageReactionUpdated.builder().chat(chat).build());
        assertEquals(456L, AbilityUtils.getChatId(update));
    }

    @Test
    void testGetChatIdFromMessageReactionCount() {
        Chat chat = Chat.builder().id(456L).type("private").build();
        Update update = new Update();
        update.setMessageReactionCount(MessageReactionCountUpdated.builder().chat(chat).build());
        assertEquals(456L, AbilityUtils.getChatId(update));
    }

    @Test
    void testGetUserFromChatBoost() {
        User user = User.builder().id(123L).firstName("John").isBot(false).build();
        Update update = new Update();
        update.setChatBoost(ChatBoostUpdated.builder()
                .boost(ChatBoost.builder()
                        .source(ChatBoostSourcePremium.builder().user(user).build())
                        .build())
                .build());
        assertEquals(user, AbilityUtils.getUser(update));
    }

    @Test
    void testGetChatIdFromChatBoost() {
        Chat chat = Chat.builder().id(456L).type("private").build();
        Update update = new Update();
        update.setChatBoost(ChatBoostUpdated.builder().chat(chat).build());
        assertEquals(456L, AbilityUtils.getChatId(update));
    }

    @Test
    void testGetUserFromSubscription() {
        User user = User.builder().id(123L).firstName("John").isBot(false).build();
        Update update = new Update();
        update.setSubscription(BotSubscriptionUpdated.builder()
                .user(user)
                .invoicePayload("monthly-plan")
                .state("canceled")
                .build());
        assertEquals(user, AbilityUtils.getUser(update));
    }

    @Test
    void testGetChatIdFromSubscription() {
        User user = User.builder().id(123L).firstName("John").isBot(false).build();
        Update update = new Update();
        update.setSubscription(BotSubscriptionUpdated.builder()
                .user(user)
                .invoicePayload("monthly-plan")
                .state("active")
                .build());
        assertEquals(123L, AbilityUtils.getChatId(update));
    }

    @Test
    void testGetChatIdFromStoppedMessageGeneration() {
        Update update = new Update();
        update.setStoppedMessageGeneration(MessageGenerationStopped.builder()
                .chat(Chat.builder().id(456L).type("private").build())
                .draftId(7)
                .build());
        assertEquals(456L, AbilityUtils.getChatId(update));
    }

    /**
     * A stopped-generation update carries no originating user, so getUser must fall through to
     * EMPTY_USER rather than throwing IllegalStateException.
     */
    @Test
    void testGetUserFromStoppedMessageGenerationIsEmptyUser() {
        Update update = new Update();
        update.setStoppedMessageGeneration(MessageGenerationStopped.builder()
                .chat(Chat.builder().id(456L).type("private").build())
                .draftId(7)
                .build());
        assertEquals(AbilityUtils.EMPTY_USER, AbilityUtils.getUser(update));
    }
}
