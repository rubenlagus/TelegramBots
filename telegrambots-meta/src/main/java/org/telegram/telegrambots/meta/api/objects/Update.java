package org.telegram.telegrambots.meta.api.objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.telegram.telegrambots.meta.api.interfaces.BotApiObject;
import org.telegram.telegrambots.meta.api.objects.boost.ChatBoostRemoved;
import org.telegram.telegrambots.meta.api.objects.boost.ChatBoostUpdated;
import org.telegram.telegrambots.meta.api.objects.business.BusinessConnection;
import org.telegram.telegrambots.meta.api.objects.business.BusinessMessagesDeleted;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberUpdated;
import org.telegram.telegrambots.meta.api.objects.inlinequery.ChosenInlineQuery;
import org.telegram.telegrambots.meta.api.objects.inlinequery.InlineQuery;
import org.telegram.telegrambots.meta.api.objects.managed.ManagedBotUpdated;
import org.telegram.telegrambots.meta.api.objects.message.MessageGenerationStopped;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.payments.BotSubscriptionUpdated;
import org.telegram.telegrambots.meta.api.objects.payments.PaidMediaPurchased;
import org.telegram.telegrambots.meta.api.objects.payments.PreCheckoutQuery;
import org.telegram.telegrambots.meta.api.objects.payments.ShippingQuery;
import org.telegram.telegrambots.meta.api.objects.polls.Poll;
import org.telegram.telegrambots.meta.api.objects.polls.PollAnswer;
import org.telegram.telegrambots.meta.api.objects.reactions.MessageReactionCountUpdated;
import org.telegram.telegrambots.meta.api.objects.reactions.MessageReactionUpdated;
import org.telegram.telegrambots.meta.api.objects.widget.WidgetQuery;
import org.telegram.telegrambots.meta.api.objects.widget.SharedWidgetQuery;

/**
 * This object represents an incoming update. Chosen inline results are sent only when inline feedback is enabled using
 * {@code inline_feedback_share_denominator} of {@code setMySettings}. Callback queries from messages sent by the bot may
 * identify their message using {@code message} or {@code inline_message_id}, depending on {@code callback_query_mode}.
 * @apiNote Only one of the optional parameters can be present in any given update.
 * @author Ruben Bermudez
 * @version 1.0
 */
@EqualsAndHashCode(callSuper = false)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Update implements BotApiObject {
    private static final long serialVersionUID = 8960651857740058161L;
    private static final String UPDATEID_FIELD = "update_id";
    private static final String MESSAGE_FIELD = "message";
    private static final String INLINEQUERY_FIELD = "inline_query";
    private static final String CHOSENINLINEQUERY_FIELD = "chosen_inline_result";
    private static final String CALLBACKQUERY_FIELD = "callback_query";
    private static final String EDITEDMESSAGE_FIELD = "edited_message";
    private static final String CHANNELPOST_FIELD = "channel_post";
    private static final String EDITEDCHANNELPOST_FIELD = "edited_channel_post";
    private static final String SHIPPING_QUERY_FIELD = "shipping_query";
    private static final String PRE_CHECKOUT_QUERY_FIELD = "pre_checkout_query";
    private static final String POLL_FIELD = "poll";
    private static final String POLLANSWER_FIELD = "poll_answer";
    private static final String MYCHATMEMBER_FIELD = "my_chat_member";
    private static final String CHATMEMBER_FIELD = "chat_member";
    private static final String CHATJOINREQUEST_FIELD = "chat_join_request";
    private static final String MESSAGE_REACTION_FIELD = "message_reaction";
    private static final String MESSAGE_REACTION_COUNT_FIELD = "message_reaction_count";
    private static final String CHAT_BOOST_FIELD = "chat_boost";
    private static final String REMOVED_CHAT_BOOST_FIELD = "removed_chat_boost";
    private static final String GUEST_MESSAGE_FIELD = "guest_message";
    private static final String BUSINESS_CONNECTION_FIELD = "business_connection";
    private static final String BUSINESS_MESSAGE_FIELD = "business_message";
    private static final String EDITED_BUSINESS_MESSAGE_FIELD = "edited_business_message";
    private static final String DELETED_BUSINESS_MESSAGES_FIELD = "deleted_business_messages";
    private static final String PURCHASED_PAID_MEDIA_FIELD = "purchased_paid_media";
    private static final String MANAGED_BOT_FIELD = "managed_bot";
    private static final String SUBSCRIPTION_FIELD = "subscription";
    private static final String STOPPED_MESSAGE_GENERATION_FIELD = "stopped_message_generation";

    @JsonProperty(UPDATEID_FIELD)
    private Integer updateId;
    /**
     * Optional.
     * New incoming message of any kind — text, photo, sticker, etc.
     */
    @JsonProperty(MESSAGE_FIELD)
    private Message message;
    /**
     * Optional.
     * New incoming inline query. Its location is included when the bot requests it using
     * {@code needs_inline_query_location} in {@code setMySettings}.
     */
    @JsonProperty(INLINEQUERY_FIELD)
    private InlineQuery inlineQuery;
    /**
     * Optional.
     * The result of an inline query that was chosen by a user and sent to their chat partner. To receive these updates,
     * enable inline feedback using {@code inline_feedback_share_denominator} in {@code setMySettings}.
     */
    @JsonProperty(CHOSENINLINEQUERY_FIELD)
    private ChosenInlineQuery chosenInlineQuery;
    /**
     * Optional.
     * New incoming callback query. For buttons in messages sent by the bot, the message representation follows
     * {@code callback_query_mode} in {@code setMySettings}; buttons sent via inline mode use {@code inline_message_id}.
     */
    @JsonProperty(CALLBACKQUERY_FIELD)
    private CallbackQuery callbackQuery;
    /**
     * Optional.
     * New version of a message that is known to the bot and was edited
     */
    @JsonProperty(EDITEDMESSAGE_FIELD)
    private Message editedMessage;
    /**
     * Optional.
     * New incoming channel post of any kind — text, photo, sticker, etc.
     */
    @JsonProperty(CHANNELPOST_FIELD)
    private Message channelPost;
    /**
     * Optional.
     * New version of a channel post that is known to the bot and was edited
     */
    @JsonProperty(EDITEDCHANNELPOST_FIELD)
    private Message editedChannelPost;
    /**
     * Optional.
     * New incoming shipping query. Only for invoices with flexible price
     */
    @JsonProperty(SHIPPING_QUERY_FIELD)
    private ShippingQuery shippingQuery;
    /**
     * Optional.
     * New incoming pre-checkout query. Contains full information about checkout
     */
    @JsonProperty(PRE_CHECKOUT_QUERY_FIELD)
    private PreCheckoutQuery preCheckoutQuery;
    /**
     * Optional.
     * New poll state. Bots receive only updates about polls, which are sent by the bot.
     */
    @JsonProperty(POLL_FIELD)
    private Poll poll;
    /**
     * Optional.
     * A user changed their answer in a non-anonymous poll.
     *
     * @apiNote Bots receive new votes only in polls that were sent by the bot itself.
     */
    @JsonProperty(POLLANSWER_FIELD)
    private PollAnswer pollAnswer;
    /**
     * Optional.
     * The bot's chat member status was updated in a chat.
     * For private chats, this update is received only when the bot is blocked or unblocked by the user.
     */
    @JsonProperty(MYCHATMEMBER_FIELD)
    private ChatMemberUpdated myChatMember;
    /**
     * Optional.
     * A chat member's status was updated in a chat.
     * The bot must be an administrator in the chat and must explicitly specify “chat_member” in the list of allowed_updates to receive these updates.
     */
    @JsonProperty(CHATMEMBER_FIELD)
    private ChatMemberUpdated chatMember;
    @JsonProperty(CHATJOINREQUEST_FIELD)
    private ChatJoinRequest chatJoinRequest;
    /**
     * Optional.
     * A reaction to a message was changed by a user.
     * The bot must be an administrator in the chat and must explicitly specify "message_reaction" in the list of
     * allowed_updates to receive these updates.
     * The update isn't received for reactions set by bots.
     */
    @JsonProperty(MESSAGE_REACTION_FIELD)
    private MessageReactionUpdated messageReaction;
    /**
     * Optional.
     * Reactions to a message with anonymous reactions were changed.
     * The bot must be an administrator in the chat and must explicitly specify "message_reaction_count" in the
     * list of allowed_updates to receive these updates.
     */
    @JsonProperty(MESSAGE_REACTION_COUNT_FIELD)
    private MessageReactionCountUpdated messageReactionCount;
    /**
     * Optional.
     * A chat boost was added or changed.
     * The bot must be an administrator in the chat to receive these updates.
     */
    @JsonProperty(CHAT_BOOST_FIELD)
    private ChatBoostUpdated chatBoost;
    /**
     * Optional.
     * A boost was removed from a chat.
     * The bot must be an administrator in the chat to receive these updates.
     */
    @JsonProperty(REMOVED_CHAT_BOOST_FIELD)
    private ChatBoostRemoved removedChatBoost;
    /**
     * Optional. New guest message.
     * The bot can use the field Message.guest_query_id and the method answerGuestQuery to send a message in response.
     */
    @JsonProperty(GUEST_MESSAGE_FIELD)
    private Message guestMessage;
    /**
     * Optional.
     * The bot was connected to or disconnected from a business account, or a user edited an existing connection with the bot
     */
    @JsonProperty(BUSINESS_CONNECTION_FIELD)
    private BusinessConnection businessConnection;
    /**
     * Optional.
     * New non-service message from a connected business account
     */
    @JsonProperty(BUSINESS_MESSAGE_FIELD)
    private Message businessMessage;
    /**
     * Optional.
     * New version of a message from a connected business account
     */
    @JsonProperty(EDITED_BUSINESS_MESSAGE_FIELD)
    private Message editedBuinessMessage;
    /**
     * Optional.
     * Messages were deleted from a connected business account
     */
    @JsonProperty(DELETED_BUSINESS_MESSAGES_FIELD)
    private BusinessMessagesDeleted deletedBusinessMessages;
    /**
     * Optional.
     * A user purchased paid media with a non-empty payload sent by the bot in a non-channel chat
     */
    @JsonProperty(PURCHASED_PAID_MEDIA_FIELD)
    private PaidMediaPurchased paidMediaPurchased;
    /**
     * Optional.
     * A new bot was created to be managed by the bot or token of a bot was changed
     */
    @JsonProperty(MANAGED_BOT_FIELD)
    private ManagedBotUpdated managedBot;
    /**
     * Optional.
     * User payment subscription has changed
     */
    @JsonProperty(SUBSCRIPTION_FIELD)
    private BotSubscriptionUpdated subscription;
    /**
     * Optional.
     * A user asked the bot to stop the generation of a message
     */
    @JsonProperty(STOPPED_MESSAGE_GENERATION_FIELD)
    private MessageGenerationStopped stoppedMessageGeneration;

    /** Optional. Query from a widget in a message sent by or via the bot. */
    @JsonProperty("widget_query")
    private WidgetQuery widgetQuery;
    /** Optional. Query from a forwarded shared widget. */
    @JsonProperty("shared_widget_query")
    private SharedWidgetQuery sharedWidgetQuery;

    /** Preserves the 10.3 all-arguments constructor signature. */
    public Update(Integer updateId, Message message, InlineQuery inlineQuery, ChosenInlineQuery chosenInlineQuery,
                  CallbackQuery callbackQuery, Message editedMessage, Message channelPost, Message editedChannelPost,
                  ShippingQuery shippingQuery, PreCheckoutQuery preCheckoutQuery, Poll poll, PollAnswer pollAnswer,
                  ChatMemberUpdated myChatMember, ChatMemberUpdated chatMember, ChatJoinRequest chatJoinRequest,
                  MessageReactionUpdated messageReaction, MessageReactionCountUpdated messageReactionCount,
                  ChatBoostUpdated chatBoost, ChatBoostRemoved removedChatBoost, Message guestMessage,
                  BusinessConnection businessConnection, Message businessMessage, Message editedBuinessMessage,
                  BusinessMessagesDeleted deletedBusinessMessages, PaidMediaPurchased paidMediaPurchased,
                  ManagedBotUpdated managedBot, BotSubscriptionUpdated subscription,
                  MessageGenerationStopped stoppedMessageGeneration) {
        this(updateId, message, inlineQuery, chosenInlineQuery, callbackQuery, editedMessage, channelPost, editedChannelPost,
                shippingQuery, preCheckoutQuery, poll, pollAnswer, myChatMember, chatMember, chatJoinRequest, messageReaction,
                messageReactionCount, chatBoost, removedChatBoost, guestMessage, businessConnection, businessMessage,
                editedBuinessMessage, deletedBusinessMessages, paidMediaPurchased, managedBot, subscription,
                stoppedMessageGeneration, null, null);
    }

    public boolean hasWidgetQuery() {
        return widgetQuery != null;
    }

    public boolean hasSharedWidgetQuery() {
        return sharedWidgetQuery != null;
    }

    public boolean hasMessage() {
        return message != null;
    }

    public boolean hasInlineQuery() {
        return inlineQuery != null;
    }

    public boolean hasChosenInlineQuery() {
        return chosenInlineQuery != null;
    }

    public boolean hasCallbackQuery() {
        return callbackQuery != null;
    }

    public boolean hasEditedMessage() {
        return editedMessage != null;
    }

    public boolean hasChannelPost() {
        return channelPost != null;
    }

    public boolean hasEditedChannelPost() {
        return editedChannelPost != null;
    }

    public boolean hasShippingQuery() {
        return shippingQuery != null;
    }

    public boolean hasPreCheckoutQuery() {
        return preCheckoutQuery != null;
    }

    public boolean hasPoll() {
        return poll != null;
    }

    public boolean hasPollAnswer() {
        return pollAnswer != null;
    }

    public boolean hasMyChatMember() {
        return myChatMember != null;
    }

    public boolean hasChatMember() {
        return chatMember != null;
    }

    public boolean hasChatJoinRequest() {
        return chatJoinRequest != null;
    }

    public boolean hasBusinessConnection() {
        return businessConnection != null;
    }

    public boolean hasBusinessMessage() {
        return businessMessage != null;
    }

    public boolean hasEditedBusinessMessage() {
        return editedBuinessMessage != null;
    }

    public boolean hasDeletedBusinessMessage() {
        return deletedBusinessMessages != null;
    }

    public boolean hasPaidMediaPurchased() {
        return paidMediaPurchased != null;
    }

    public boolean hasManagedBot() {
        return managedBot != null;
    }

    public boolean hasMessageReaction() {
        return messageReaction != null;
    }

    public boolean hasMessageReactionCount() {
        return messageReactionCount != null;
    }

    public boolean hasChatBoost() {
        return chatBoost != null;
    }

    public boolean hasRemovedChatBoost() {
        return removedChatBoost != null;
    }

    public boolean hasGuestMessage() {
        return guestMessage != null;
    }

    public boolean hasSubscription() {
        return subscription != null;
    }

    public boolean hasStoppedMessageGeneration() {
        return stoppedMessageGeneration != null;
    }
}
