package org.telegram.telegrambots.meta.api.objects.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.apache.commons.lang3.math.NumberUtils;
import org.telegram.telegrambots.meta.api.objects.Audio;
import org.telegram.telegrambots.meta.api.objects.ChatShared;
import org.telegram.telegrambots.meta.api.objects.Contact;
import org.telegram.telegrambots.meta.api.objects.Dice;
import org.telegram.telegrambots.meta.api.objects.Document;
import org.telegram.telegrambots.meta.api.objects.EntityType;
import org.telegram.telegrambots.meta.api.objects.ExternalReplyInfo;
import org.telegram.telegrambots.meta.api.objects.LinkPreviewOptions;
import org.telegram.telegrambots.meta.api.objects.LivePhoto;
import org.telegram.telegrambots.meta.api.objects.MessageAutoDeleteTimerChanged;
import org.telegram.telegrambots.meta.api.objects.MessageEntity;
import org.telegram.telegrambots.meta.api.objects.ProximityAlertTriggered;
import org.telegram.telegrambots.meta.api.objects.TextQuote;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.UserShared;
import org.telegram.telegrambots.meta.api.objects.UsersShared;
import org.telegram.telegrambots.meta.api.objects.Venue;
import org.telegram.telegrambots.meta.api.objects.Video;
import org.telegram.telegrambots.meta.api.objects.VideoNote;
import org.telegram.telegrambots.meta.api.objects.Voice;
import org.telegram.telegrambots.meta.api.objects.WriteAccessAllowed;
import org.telegram.telegrambots.meta.api.objects.boost.ChatBoostAdded;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;
import org.telegram.telegrambots.meta.api.objects.community.CommunityChatAdded;
import org.telegram.telegrambots.meta.api.objects.community.CommunityChatJoined;
import org.telegram.telegrambots.meta.api.objects.community.CommunityChatRemoved;
import org.telegram.telegrambots.meta.api.objects.chat.ChatOwnerChanged;
import org.telegram.telegrambots.meta.api.objects.chat.ChatOwnerLeft;
import org.telegram.telegrambots.meta.api.objects.chat.background.ChatBackground;
import org.telegram.telegrambots.meta.api.objects.checklist.Checklist;
import org.telegram.telegrambots.meta.api.objects.checklist.ChecklistTasksAdded;
import org.telegram.telegrambots.meta.api.objects.checklist.ChecklistTasksDone;
import org.telegram.telegrambots.meta.api.objects.forum.ForumTopicClosed;
import org.telegram.telegrambots.meta.api.objects.forum.ForumTopicCreated;
import org.telegram.telegrambots.meta.api.objects.forum.ForumTopicEdited;
import org.telegram.telegrambots.meta.api.objects.forum.ForumTopicReopened;
import org.telegram.telegrambots.meta.api.objects.forum.GeneralForumTopicHidden;
import org.telegram.telegrambots.meta.api.objects.forum.GeneralForumTopicUnhidden;
import org.telegram.telegrambots.meta.api.objects.games.Animation;
import org.telegram.telegrambots.meta.api.objects.games.Game;
import org.telegram.telegrambots.meta.api.objects.gifts.GiftInfo;
import org.telegram.telegrambots.meta.api.objects.gifts.UniqueGiftInfo;
import org.telegram.telegrambots.meta.api.objects.giveaway.Giveaway;
import org.telegram.telegrambots.meta.api.objects.giveaway.GiveawayCompleted;
import org.telegram.telegrambots.meta.api.objects.giveaway.GiveawayCreated;
import org.telegram.telegrambots.meta.api.objects.giveaway.GiveawayWinners;
import org.telegram.telegrambots.meta.api.objects.location.Location;
import org.telegram.telegrambots.meta.api.objects.managed.ManagedBotCreated;
import org.telegram.telegrambots.meta.api.objects.richtext.RichMessage;
import org.telegram.telegrambots.meta.api.objects.messageorigin.MessageOrigin;
import org.telegram.telegrambots.meta.api.objects.passport.PassportData;
import org.telegram.telegrambots.meta.api.objects.payments.DirectMessagePriceChanged;
import org.telegram.telegrambots.meta.api.objects.payments.Invoice;
import org.telegram.telegrambots.meta.api.objects.payments.RefundedPayment;
import org.telegram.telegrambots.meta.api.objects.payments.SuccessfulPayment;
import org.telegram.telegrambots.meta.api.objects.payments.paidmedia.PaidMediaInfo;
import org.telegram.telegrambots.meta.api.objects.photo.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.paidmedia.PaidMessagesWaived;
import org.telegram.telegrambots.meta.api.objects.polls.Poll;
import org.telegram.telegrambots.meta.api.objects.polls.PollOptionAdded;
import org.telegram.telegrambots.meta.api.objects.polls.PollOptionDeleted;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.stickers.Sticker;
import org.telegram.telegrambots.meta.api.objects.stories.Story;
import org.telegram.telegrambots.meta.api.objects.ton.TonWalletTransfer;
import org.telegram.telegrambots.meta.api.objects.widget.Widget;
import org.telegram.telegrambots.meta.api.objects.suggestedpost.SuggestedPostApprovalFailed;
import org.telegram.telegrambots.meta.api.objects.suggestedpost.SuggestedPostApproved;
import org.telegram.telegrambots.meta.api.objects.suggestedpost.SuggestedPostDeclined;
import org.telegram.telegrambots.meta.api.objects.suggestedpost.SuggestedPostInfo;
import org.telegram.telegrambots.meta.api.objects.suggestedpost.SuggestedPostPaid;
import org.telegram.telegrambots.meta.api.objects.suggestedpost.SuggestedPostRefunded;
import org.telegram.telegrambots.meta.api.objects.videochat.VideoChatEnded;
import org.telegram.telegrambots.meta.api.objects.videochat.VideoChatParticipantsInvited;
import org.telegram.telegrambots.meta.api.objects.videochat.VideoChatScheduled;
import org.telegram.telegrambots.meta.api.objects.videochat.VideoChatStarted;
import org.telegram.telegrambots.meta.api.objects.webapp.WebAppData;

import java.util.ArrayList;
import java.util.List;

/**
 * This object represents a message.
 *
 * @author Ruben Bermudez
 * @version 1.0
 */
@EqualsAndHashCode(callSuper = false)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Message implements MaybeInaccessibleMessage {
    private static final long serialVersionUID = -6668707729671845680L;

    private static final String MESSAGE_ID_FIELD = "message_id";
    private static final String MESSAGE_THREAD_ID_FIELD = "message_thread_id";
    private static final String FROM_FIELD = "from";
    private static final String DATE_FIELD = "date";
    private static final String CHAT_FIELD = "chat";
    private static final String FORWARD_FROM_FIELD = "forward_from";
    private static final String FORWARD_FROM_CHAT_FIELD = "forward_from_chat";
    private static final String FORWARD_DATE_FIELD = "forward_date";
    private static final String TEXT_FIELD = "text";
    private static final String ENTITIES_FIELD = "entities";
    private static final String CAPTION_ENTITIES_FIELD = "caption_entities";
    private static final String AUDIO_FIELD = "audio";
    private static final String DOCUMENT_FIELD = "document";
    private static final String PHOTO_FIELD = "photo";
    private static final String STICKER_FIELD = "sticker";
    private static final String VIDEO_FIELD = "video";
    private static final String CONTACT_FIELD = "contact";
    private static final String LOCATION_FIELD = "location";
    private static final String VENUE_FIELD = "venue";
    private static final String ANIMATION_FIELD = "animation";
    private static final String PINNED_MESSAGE_FIELD = "pinned_message";
    private static final String NEW_CHAT_MEMBERS_FIELD = "new_chat_members";
    private static final String LEFT_CHAT_MEMBER_FIELD = "left_chat_member";
    private static final String NEW_CHAT_TITLE_FIELD = "new_chat_title";
    private static final String NEW_CHAT_PHOTO_FIELD = "new_chat_photo";
    private static final String DELETE_CHAT_PHOTO_FIELD = "delete_chat_photo";
    private static final String GROUP_CHAT_CREATED_FIELD = "group_chat_created";
    private static final String REPLY_TO_MESSAGE_FIELD = "reply_to_message";
    private static final String VOICE_FIELD = "voice";
    private static final String CAPTION_FIELD = "caption";
    private static final String SUPER_GROUP_CREATED_FIELD = "supergroup_chat_created";
    private static final String CHANNEL_CHAT_CREATED_FIELD = "channel_chat_created";
    private static final String MIGRATE_TO_CHAT_FIELD = "migrate_to_chat_id";
    private static final String MIGRATE_FROM_CHAT_FIELD = "migrate_from_chat_id";
    private static final String EDIT_DATE_FIELD = "edit_date";
    private static final String GAME_FIELD = "game";
    private static final String FORWARD_FROM_MESSAGE_ID_FIELD = "forward_from_message_id";
    private static final String INVOICE_FIELD = "invoice";
    private static final String SUCCESSFUL_PAYMENT_FIELD = "successful_payment";
    private static final String VIDEO_NOTE_FIELD = "video_note";
    private static final String AUTHOR_SIGNATURE_FIELD = "author_signature";
    private static final String FORWARD_SIGNATURE_FIELD = "forward_signature";
    private static final String MEDIA_GROUP_ID_FIELD = "media_group_id";
    private static final String CONNECTED_WEBSITE_FIELD = "connected_website";
    private static final String PASSPORT_DATA_FIELD = "passport_data";
    private static final String FORWARD_SENDER_NAME_FIELD = "forward_sender_name";
    private static final String POLL_FIELD = "poll";
    private static final String REPLY_MARKUP_FIELD = "reply_markup";
    private static final String DICE_FIELD = "dice";
    private static final String VIA_BOT_FIELD = "via_bot";
    private static final String SENDER_CHAT_FIELD = "sender_chat";
    private static final String PROXIMITY_ALERT_TRIGGERED_FIELD = "proximity_alert_triggered";
    private static final String MESSAGE_AUTO_DELETE_TIMER_CHANGED_FIELD = "message_auto_delete_timer_changed";
    private static final String IS_AUTOMATIC_FORWARD_FIELD = "is_automatic_forward";
    private static final String HAS_PROTECTED_CONTENT_FIELD = "has_protected_content";
    private static final String WEB_APP_DATA_FIELD = "web_app_data";
    private static final String VIDEO_CHAT_SCHEDULED_FIELD = "video_chat_scheduled";
    private static final String VIDEO_CHAT_STARTED_FIELD = "video_chat_started";
    private static final String VIDEO_CHAT_ENDED_FIELD = "video_chat_ended";
    private static final String VIDEO_CHAT_PARTICIPANTS_INVITED_FIELD = "video_chat_participants_invited";
    private static final String IS_TOPIC_MESSAGE_FIELD = "is_topic_message";
    private static final String FORUM_TOPIC_CREATED_FIELD = "forum_topic_created";
    private static final String FORUM_TOPIC_CLOSED_FIELD = "forum_topic_closed";
    private static final String FORUM_TOPIC_REOPENED_FIELD = "forum_topic_reopened";
    private static final String FORUM_TOPIC_EDITED_FIELD = "forum_topic_edited";
    private static final String GENERAL_FORUM_TOPIC_HIDDEN_FIELD = "general_forum_topic_hidden";
    private static final String GENERAL_FORUM_TOPIC_UNHIDDEN_FIELD = "general_forum_topic_unhidden";
    private static final String WRITE_ACCESS_ALLOWED_FIELD = "write_access_allowed";
    private static final String HAS_MEDIA_SPOILER_FIELD = "has_media_spoiler";
    private static final String USER_SHARED_FIELD = "user_shared";
    private static final String CHAT_SHARED_FIELD = "chat_shared";
    private static final String STORY_FIELD = "story";
    private static final String EXTERNAL_REPLY_FIELD = "external_reply";
    private static final String FORWARD_ORIGIN_FIELD = "forward_origin";
    private static final String LINK_PREVIEW_OPTIONS_FIELD = "link_preview_options";
    private static final String QUOTE_FIELD = "quote";
    private static final String USERS_SHARED_FIELD = "users_shared";
    private static final String GIVEAWAY_CREATED_FIELD = "giveaway_created";
    private static final String GIVEAWAY_FIELD = "giveaway";
    private static final String GIVEAWAY_WINNERS_FIELD = "giveaway_winners";
    private static final String GIVEAWAY_COMPLETED_FIELD = "giveaway_completed";
    private static final String REPLY_TO_STORY_FIELD = "reply_to_story";
    private static final String BOOST_ADDED_FIELD = "boost_added";
    private static final String SENDER_BOOST_COUNT_FIELD = "sender_boost_count";
    private static final String BUSINESS_CONNECTION_ID_FIELD = "business_connection_id";
    private static final String SENDER_BUSINESS_BOT_FIELD = "sender_business_bot";
    private static final String SENDER_TAG_FIELD = "sender_tag";
    private static final String GUEST_BOT_CALLER_USER_FIELD = "guest_bot_caller_user";
    private static final String GUEST_BOT_CALLER_CHAT_FIELD = "guest_bot_caller_chat";
    private static final String GUEST_QUERY_ID_FIELD = "guest_query_id";
    private static final String LIVE_PHOTO_FIELD = "live_photo";
    private static final String IS_FROM_OFFLINE_FIELD = "is_from_offline";
    private static final String CHAT_BACKGROUND_SET_FIELD = "chat_background_set";
    private static final String EFFECT_ID_FIELD = "effect_id";
    private static final String SHOW_CAPTION_ABOVE_MEDIA_FIELD = "show_caption_above_media";
    private static final String PAID_MEDIA_FIELD = "paid_media";
    private static final String REFUNDED_PAYMENT_FIELD = "refunded_payment";
    private static final String GIFT_FIELD = "gift";
    private static final String UNIQUE_GIFT_FIELD = "unique_gift";
    private static final String GIFT_UPGRADE_SENT_FIELD = "gift_upgrade_sent";
    private static final String PAID_MESSAGE_PRICE_CHANGED_FIELD = "paid_message_price_changed";
    private static final String PAID_STAR_COUNT_FIELD = "paid_star_count";
    private static final String DIRECT_MESSAGE_PRICE_CHANGED_FIELD = "direct_message_price_changed";
    private static final String CHECKLIST_FIELD = "checklist";
    private static final String CHECKLIST_TASKS_DONE_FIELD = "checklist_tasks_done";
    private static final String CHECKLIST_TASKS_ADDED_FIELD = "checklist_tasks_added";
    private static final String REPLY_TO_CHECKLIST_TASK_ID_FIELD = "reply_to_checklist_task_id";
    private static final String IS_PAID_POST_FIELD = "is_paid_post";
    private static final String DIRECT_MESSAGES_TOPIC_FIELD = "direct_messages_topic";
    private static final String SUGGESTED_POST_INFO_FIELD = "suggested_post_info";
    private static final String SUGGESTED_POST_APPROVED_FIELD = "suggested_post_approved";
    private static final String SUGGESTED_POST_APPROVAL_FAILED_FIELD = "suggested_post_approval_failed";
    private static final String SUGGESTED_POST_DECLINED_FIELD = "suggested_post_declined";
    private static final String SUGGESTED_POST_PAID_FIELD = "suggested_post_paid";
    private static final String SUGGESTED_POST_REFUNDED_FIELD = "suggested_post_refunded";
    private static final String CHAT_OWNER_LEFT_FIELD = "chat_owner_left";
    private static final String CHAT_OWNER_CHANGED_FIELD = "chat_owner_changed";
    private static final String REPLY_TO_POLL_OPTION_ID_FIELD = "reply_to_poll_option_id";
    private static final String MANAGED_BOT_CREATED_FIELD = "managed_bot_created";
    private static final String POLL_OPTION_ADDED_FIELD = "poll_option_added";
    private static final String POLL_OPTION_DELETED_FIELD = "poll_option_deleted";
    private static final String RICH_MESSAGE_FIELD = "rich_message";
    private static final String RECEIVER_USER_FIELD = "receiver_user";
    private static final String EPHEMERAL_MESSAGE_ID_FIELD = "ephemeral_message_id";
    private static final String COMMUNITY_CHAT_ADDED_FIELD = "community_chat_added";
    private static final String COMMUNITY_CHAT_REMOVED_FIELD = "community_chat_removed";
    private static final String COMMUNITY_CHAT_JOINED_FIELD = "community_chat_joined";

    /**
     * Unique message identifier inside this chat. In specific instances (e.g., message containing a video sent to a
     * big chat),
     * the server might automatically schedule a message instead of sending it immediately.
     * In such cases, this field will be 0 and the relevant message will be unusable until it is actually sent
     */
    @JsonProperty(MESSAGE_ID_FIELD)
    private Integer messageId;
    /**
     * Optional.
     * Unique identifier of a message thread or forum topic to which the message belongs;
     * for supergroups and private chats only
     */
    @JsonProperty(MESSAGE_THREAD_ID_FIELD)
    private Integer messageThreadId;
    /**
     * Optional.
     * Sender of the message; may be empty for messages sent to channels.
     * For backward compatibility, if the message was sent on behalf of a chat, the field contains a fake sender user
     * in non-channel chats
     */
    @JsonProperty(FROM_FIELD)
    private User from;
    /**
     * Date the message was sent in Unix time. It is always a positive number, representing a valid date.
     */
    @JsonProperty(DATE_FIELD)
    private Integer date;
    /**
     * Conversation the message belongs to
     */
    @JsonProperty(CHAT_FIELD)
    private Chat chat;
    /**
     * Optional.
     * For forwarded messages, sender of the original message
     */
    @JsonProperty(FORWARD_FROM_FIELD)
    private User forwardFrom;
    /**
     * Optional.
     * For messages forwarded from channels or from anonymous administrators, information about the original sender chat
     */
    @JsonProperty(FORWARD_FROM_CHAT_FIELD)
    private Chat forwardFromChat;
    /**
     * Optional.
     * For forwarded messages, date the original message was sent
     */
    @JsonProperty(FORWARD_DATE_FIELD)
    private Integer forwardDate;
    /**
     * Optional.
     * For text messages, the actual UTF-8 text of the message
     */
    @JsonProperty(TEXT_FIELD)
    private String text;
    /**
     * Optional.
     * For text messages, special entities like usernames, URLs,
     * bot commands, etc. that appear in the text
     */
    @JsonProperty(ENTITIES_FIELD)
    private List<MessageEntity> entities;
    /**
     * Optional.
     * For messages with a caption, special entities like usernames,
     * URLs, bot commands, etc. that appear in the caption
     */
    @JsonProperty(CAPTION_ENTITIES_FIELD)
    private List<MessageEntity> captionEntities;
    /**
     * Optional.
     * Message is an audio file, information about the file
     */
    @JsonProperty(AUDIO_FIELD)
    private Audio audio;
    /**
     * Optional.
     * Message is a general file, information about the file
     */
    @JsonProperty(DOCUMENT_FIELD)
    private Document document;
    /**
     * Optional.
     * Message is a photo, available sizes of the photo
     */
    @JsonProperty(PHOTO_FIELD)
    private List<PhotoSize> photo;
    /**
     * Optional.
     * Message is a sticker, information about the sticker
     */
    @JsonProperty(STICKER_FIELD)
    private Sticker sticker;
    /**
     * Optional.
     * Message is a video, information about the video
     */
    @JsonProperty(VIDEO_FIELD)
    private Video video;
    /**
     * Optional.
     * Message is a shared contact, information about the contact
     */
    @JsonProperty(CONTACT_FIELD)
    private Contact contact;
    /**
     * Optional.
     * Message is a shared location, information about the location
     */
    @JsonProperty(LOCATION_FIELD)
    private Location location;
    /**
     * Optional.
     * Message is a venue, information about the venue
     */
    @JsonProperty(VENUE_FIELD)
    private Venue venue;
    /**
     * Optional.
     * Message is an animation, information about the animation.
     * For backward compatibility, when this field is set, the document field will be also set
     */
    @JsonProperty(ANIMATION_FIELD)
    private Animation animation;
    /**
     * Optional.
     * Specified message was pinned. Note that the Message object in this field will not contain further
     * reply_to_message fields even if it is itself a reply.
     */
    @JsonProperty(PINNED_MESSAGE_FIELD)
    private MaybeInaccessibleMessage pinnedMessage;
    /**
     * Optional.
     * New members were added to the group or supergroup, information about them (the bot itself may be one of these
     * members)
     */
    @JsonProperty(NEW_CHAT_MEMBERS_FIELD)
    private List<User> newChatMembers;
    /**
     * Optional.
     * A member was removed from the group, information about them (this member may be bot itself)
     */
    @JsonProperty(LEFT_CHAT_MEMBER_FIELD)
    private User leftChatMember;
    /**
     * Optional.
     * A chat title was changed to this value
     */
    @JsonProperty(NEW_CHAT_TITLE_FIELD)
    private String newChatTitle;
    /**
     * Optional.
     * A chat photo was change to this value
     */
    @JsonProperty(NEW_CHAT_PHOTO_FIELD)
    private List<PhotoSize> newChatPhoto;
    /**
     * Optional.
     * Informs that the chat photo was deleted
     */
    @JsonProperty(DELETE_CHAT_PHOTO_FIELD)
    private Boolean deleteChatPhoto;
    /**
     * Optional.
     * Informs that the group has been created
     */
    @JsonProperty(GROUP_CHAT_CREATED_FIELD)
    private Boolean groupchatCreated;
    /**
     * Optional.
     * For replies in the same chat and message thread, the original message.
     * Note that the Message object in this field will not contain further reply_to_message fields even if it itself
     * is a reply.
     */
    @JsonProperty(REPLY_TO_MESSAGE_FIELD)
    private Message replyToMessage;
    /**
     * Optional.
     * Message is a voice message, information about the file
     */
    @JsonProperty(VOICE_FIELD)
    private Voice voice;
    /**
     * Optional.
     * Caption for the animation, audio, document, live photo, paid media, photo, video, voice, or widget
     */
    @JsonProperty(CAPTION_FIELD)
    private String caption;
    /**
     * Optional. Service message: the supergroup has been created.
     * This field can‘t be received in a message coming through updates,
     * because bot can’t be a member of a supergroup when it is created.
     * It can only be found in reply_to_message
     * if someone replies to a very first message in a directly created supergroup.
     */
    @JsonProperty(SUPER_GROUP_CREATED_FIELD)
    private Boolean superGroupCreated;
    /**
     * Optional. Service message: the channel has been created.
     * This field can‘t be received in a message coming through updates,
     * because bot can’t be a member of a channel when it is created.
     * It can only be found in reply_to_message if someone
     * replies to a very first message in a channel.
     */
    @JsonProperty(CHANNEL_CHAT_CREATED_FIELD)
    private Boolean channelChatCreated;
    /**
     * Optional. The group has been migrated to a supergroup with the specified identifier.
     * This number may be greater than 32 bits and some programming languages
     * may have difficulty/silent defects in interpreting it.
     * But it smaller than 52 bits, so a signed 64 bit integer or double-precision
     * float type are safe for storing this identifier.
     */
    @JsonProperty(MIGRATE_TO_CHAT_FIELD)
    private Long migrateToChatId;
    /**
     * Optional. The supergroup has been migrated from a group with the specified identifier.
     * This number may be greater than 32 bits and some programming languages
     * may have difficulty/silent defects in interpreting it.
     * But it smaller than 52 bits, so a signed 64 bit integer or double-precision
     * float type are safe for storing this identifier.
     */
    @JsonProperty(MIGRATE_FROM_CHAT_FIELD)
    private Long migrateFromChatId;
    /**
     * Optional.
     * Date the message was last edited in Unix time
     */
    @JsonProperty(EDIT_DATE_FIELD)
    private Integer editDate;
    /**
     * Optional.
     * Message is a game, information about the game
     */
    @JsonProperty(GAME_FIELD)
    private Game game;
    /**
     * Optional.
     * For forwarded channel posts, identifier of the original message in the channel
     */
    @JsonProperty(FORWARD_FROM_MESSAGE_ID_FIELD)
    private Integer forwardFromMessageId;
    /**
     * Optional.
     * Message is an invoice for a payment, information about the invoice.
     */
    @JsonProperty(INVOICE_FIELD)
    private Invoice invoice;
    /**
     * Optional.
     * Message is a service message about a successful payment, information about the payment.
     */
    @JsonProperty(SUCCESSFUL_PAYMENT_FIELD)
    private SuccessfulPayment successfulPayment;
    /**
     * Optional.
     * Message is a video note, information about the video message
     */
    @JsonProperty(VIDEO_NOTE_FIELD)
    private VideoNote videoNote;
    /**
     * Optional.
     * Signature of the post author for messages in channels, or the custom title of an anonymous group administrator
     */
    @JsonProperty(AUTHOR_SIGNATURE_FIELD)
    private String authorSignature;
    /**
     * Optional.
     * Post author signature for messages forwarded from channel chats
     */
    @JsonProperty(FORWARD_SIGNATURE_FIELD)
    private String forwardSignature;
    /**
     * Optional.
     * The unique identifier of a media message group this message belongs to
     */
    @JsonProperty(MEDIA_GROUP_ID_FIELD)
    private String mediaGroupId;
    /**
     * Optional.
     * The domain name of the website on which the user has logged in
     */
    @JsonProperty(CONNECTED_WEBSITE_FIELD)
    private String connectedWebsite;
    /**
     * Optional.
     * Telegram Passport data
     */
    @JsonProperty(PASSPORT_DATA_FIELD)
    private PassportData passportData;
    /**
     * Optional.
     * Sender's name for messages forwarded from users who disallow adding a link to their account in forwarded
     * messages.
     */
    @JsonProperty(FORWARD_SENDER_NAME_FIELD)
    private String forwardSenderName;
    /**
     * Optional.
     * Message is a native poll, information about the poll
     */
    @JsonProperty(POLL_FIELD)
    private Poll poll;
    /**
     * Inline keyboard attached to the message.
     *
     * @apiNote login_url buttons are represented as ordinary url buttons.
     */
    @JsonProperty(REPLY_MARKUP_FIELD)
    private InlineKeyboardMarkup replyMarkup;
    /**
     * Optional.
     * Message is a dice with random value from 1 to 6
     */
    @JsonProperty(DICE_FIELD)
    private Dice dice;
    /**
     * Optional.
     * Bot through which the message was sent
     */
    @JsonProperty(VIA_BOT_FIELD)
    private User viaBot;
    /**
     * Optional.
     * Sender of the message when sent on behalf of a chat.
     * For example, the supergroup itself for messages sent by its anonymous administrators or a linked channel
     * for messages automatically forwarded to the channel's discussion group.
     * For backward compatibility, if the message was sent on behalf of a chat,
     * the field from contains a fake sender user in non-channel chats.
     */
    @JsonProperty(SENDER_CHAT_FIELD)
    private Chat senderChat;
    /**
     * Optional.
     * Service message.
     * A user in the chat triggered another user's proximity alert while sharing Live Location.
     */
    @JsonProperty(PROXIMITY_ALERT_TRIGGERED_FIELD)
    private ProximityAlertTriggered proximityAlertTriggered;
    /**
     * Optional.
     * Service message: auto-delete timer settings changed in the chat
     */
    @JsonProperty(MESSAGE_AUTO_DELETE_TIMER_CHANGED_FIELD)
    private MessageAutoDeleteTimerChanged messageAutoDeleteTimerChanged;
    /**
     * Optional.
     * True, if the message is a channel post that was automatically forwarded to the connected discussion group
     */
    @JsonProperty(IS_AUTOMATIC_FORWARD_FIELD)
    private Boolean isAutomaticForward;
    /**
     * Optional.
     * True, if the message can't be forwarded
     */
    @JsonProperty(HAS_PROTECTED_CONTENT_FIELD)
    private Boolean hasProtectedContent;
    /**
     * Optional.
     * Service message: data sent by a web app
     */
    @JsonProperty(WEB_APP_DATA_FIELD)
    private WebAppData webAppData;
    /**
     * Optional.
     * Service message: video chat started
     */
    @JsonProperty(VIDEO_CHAT_STARTED_FIELD)
    private VideoChatStarted videoChatStarted;
    /**
     * Optional.
     * Service message: video chat ended
     */
    @JsonProperty(VIDEO_CHAT_ENDED_FIELD)
    private VideoChatEnded videoChatEnded;
    /**
     * Optional.
     * Service message: new participants invited to a video chat
     */
    @JsonProperty(VIDEO_CHAT_PARTICIPANTS_INVITED_FIELD)
    private VideoChatParticipantsInvited videoChatParticipantsInvited;
    /**
     * Optional.
     * Service message: video chat scheduled
     */
    @JsonProperty(VIDEO_CHAT_SCHEDULED_FIELD)
    private VideoChatScheduled videoChatScheduled;
    /**
     * Optional.
     * True, if the message is sent to a topic in a forum supergroup or a private chat with the bot
     */
    @JsonProperty(IS_TOPIC_MESSAGE_FIELD)
    private Boolean isTopicMessage;
    /**
     * Optional.
     * Service message: forum topic created
     */
    @JsonProperty(FORUM_TOPIC_CREATED_FIELD)
    private ForumTopicCreated forumTopicCreated;
    /**
     * Optional.
     * Service message: forum topic closed
     */
    @JsonProperty(FORUM_TOPIC_CLOSED_FIELD)
    private ForumTopicClosed forumTopicClosed;
    /**
     * Optional.
     * Service message: forum topic reopened
     */
    @JsonProperty(FORUM_TOPIC_REOPENED_FIELD)
    private ForumTopicReopened forumTopicReopened;
    /**
     * Optional.
     * Service message: forum topic edited
     */
    @JsonProperty(FORUM_TOPIC_EDITED_FIELD)
    private ForumTopicEdited forumTopicEdited;
    /**
     * Optional.
     * Service message: General forum topic hidden
     */
    @JsonProperty(GENERAL_FORUM_TOPIC_HIDDEN_FIELD)
    private GeneralForumTopicHidden generalForumTopicHidden;
    /**
     * Optional.
     * Service message: General forum topic unhidden
     */
    @JsonProperty(GENERAL_FORUM_TOPIC_UNHIDDEN_FIELD)
    private GeneralForumTopicUnhidden generalForumTopicUnhidden;
    /**
     * Optional.
     * Service message: the user allowed the bot to write messages after adding it to the attachment or side menu,
     * launching a Web App from a link, or accepting an explicit request from a Web App sent by the method
     * requestWriteAccess, or was invited to the private chat with the bot by its owner. The inviter is present
     * when the user was invited by the owner.
     */
    @JsonProperty(WRITE_ACCESS_ALLOWED_FIELD)
    private WriteAccessAllowed writeAccessAllowed;
    /**
     * Optional.
     * True, if the message media is covered by a spoiler animation
     */
    @JsonProperty(HAS_MEDIA_SPOILER_FIELD)
    private Boolean hasMediaSpoiler;
    /**
     * Optional.
     * Service message: a user was shared with the bot
     */
    @JsonProperty(USER_SHARED_FIELD)
    private UserShared userShared;
    /**
     * Optional.
     * Service message: a chat was shared with the bot
     */
    @JsonProperty(CHAT_SHARED_FIELD)
    private ChatShared chatShared;
    /**
     * Optional.
     * Message is a forwarded story
     */
    @JsonProperty(STORY_FIELD)
    private Story story;
    /**
     * Optional.
     * Information about the message that is being replied to, which may come from another chat or forum topic
     */
    @JsonProperty(EXTERNAL_REPLY_FIELD)
    private ExternalReplyInfo externalReplyInfo;
    /**
     * Optional.
     * Information about the original message for forwarded messages
     */
    @JsonProperty(FORWARD_ORIGIN_FIELD)
    private MessageOrigin forwardOrigin;
    /**
     * Optional.
     * Options used for link preview generation for the message, if it is a text message and link preview options
     * were changed
     */
    @JsonProperty(LINK_PREVIEW_OPTIONS_FIELD)
    private LinkPreviewOptions linkPreviewOptions;
    /**
     * Optional.
     * For replies that quote part of the original message, the quoted part of the message
     */
    @JsonProperty(QUOTE_FIELD)
    private TextQuote quote;
    /**
     * Optional.
     * Service message: users were shared with the bot
     */
    @JsonProperty(USERS_SHARED_FIELD)
    private UsersShared usersShared;
    /**
     * Optional.
     * Service message: a scheduled giveaway was created
     */
    @JsonProperty(GIVEAWAY_CREATED_FIELD)
    private GiveawayCreated giveawayCreated;
    /**
     * Optional.
     * The message is a scheduled giveaway message
     */
    @JsonProperty(GIVEAWAY_FIELD)
    private Giveaway giveaway;
    /**
     * Optional.
     * A giveaway with public winners was completed
     */
    @JsonProperty(GIVEAWAY_WINNERS_FIELD)
    private GiveawayWinners giveawayWinners;
    /**
     * Optional.
     * Service message: a giveaway without public winners was completed
     */
    @JsonProperty(GIVEAWAY_COMPLETED_FIELD)
    private GiveawayCompleted giveawayCompleted;
    /**
     * Optional.
     * For replies to a story, the original message
     */
    @JsonProperty(REPLY_TO_STORY_FIELD)
    private Story replyToStory;
    /**
     * Optional.
     * The message is a service message about a user boosting the chat
     */
    @JsonProperty(BOOST_ADDED_FIELD)
    private ChatBoostAdded boostAdded;
    /**
     * Optional.
     * If the sender of the message boosted the chat, the number of boosts added by the user
     */
    @JsonProperty(SENDER_BOOST_COUNT_FIELD)
    private Integer senderBoostCount;
    /**
     * Optional.
     * Unique identifier of the business connection from which the message was received.
     * If non-empty, the message belongs to a chat of the corresponding business account that is independent of any
     * potential bot chat which might share the same identifier.
     */
    @JsonProperty(BUSINESS_CONNECTION_ID_FIELD)
    private String businessConnectionId;
    /**
     * Optional.
     * The bot that actually sent the message on behalf of the business account.
     * Available only for outgoing messages sent on behalf of the connected business account.
     */
    @JsonProperty(SENDER_BUSINESS_BOT_FIELD)
    private User senderBusinessBot;
    /**
     * Optional.
     * Tag or custom title of the sender of the message; for supergroups only
     */
    @JsonProperty(SENDER_TAG_FIELD)
    private String senderTag;
    /**
     * Optional. For a message sent by a guest bot, this is the user whose original message triggered the bot's response.
     */
    @JsonProperty(GUEST_BOT_CALLER_USER_FIELD)
    private User guestBotCallerUser;
    /**
     * Optional. For a message sent by a guest bot, this is the chat whose original message triggered the bot's response.
     */
    @JsonProperty(GUEST_BOT_CALLER_CHAT_FIELD)
    private Chat guestBotCallerChat;
    /**
     * Optional. The unique identifier for the guest query. Use this identifier with the method answerGuestQuery to send a response message.
     */
    @JsonProperty(GUEST_QUERY_ID_FIELD)
    private String guestQueryId;
    /**
     * Optional. Message is a live photo, information about the live photo.
     * For backward compatibility, when this field is set, the photo field will also be set
     */
    @JsonProperty(LIVE_PHOTO_FIELD)
    private LivePhoto livePhoto;
    /**
     * Optional.
     * True, if the message was sent by an implicit action, for example, as an away or a greeting business message,
     * or as a scheduled message
     */
    @JsonProperty(IS_FROM_OFFLINE_FIELD)
    private Boolean isFromOffline;
    /**
     * Optional.
     * Service message: chat background set
     */
    @JsonProperty(CHAT_BACKGROUND_SET_FIELD)
    private ChatBackground chatBackgroundSet;
    /**
     * Optional.
     * Unique identifier of the message effect added to the message
     */
    @JsonProperty(EFFECT_ID_FIELD)
    private String effectId;
    /**
     * Optional.
     * True, if the caption must be shown above the message media or widget
     */
    @JsonProperty(SHOW_CAPTION_ABOVE_MEDIA_FIELD)
    private Boolean showCaptionAboveMedia;
    /**
     * Optional.
     * Message contains paid media; information about the paid media
     */
    @JsonProperty(PAID_MEDIA_FIELD)
    private PaidMediaInfo paidMedia;
    /**
     * Optional.
     * Message is a service message about a refunded payment, information about the payment.
     */
    @JsonProperty(REFUNDED_PAYMENT_FIELD)
    private RefundedPayment refundedPayment;
    /**
     * Optional.
     * Service message: a regular gift was sent or received
     */
    @JsonProperty(GIFT_FIELD)
    private GiftInfo gift;
    /**
     * Optional.
     * Service message: a unique gift was sent or received
     */
    @JsonProperty(UNIQUE_GIFT_FIELD)
    private UniqueGiftInfo uniqueGift;
    /**
     * 	Optional.
     * 	Service message: upgrade of a gift was purchased after the gift was sent
     */
    @JsonProperty(GIFT_UPGRADE_SENT_FIELD)
    private GiftInfo giftUpgradeSent;
    /**
     * 	Optional.
     * 	Service message: the price for paid messages has changed in the chat
     */
    @JsonProperty(PAID_MESSAGE_PRICE_CHANGED_FIELD)
    private PaidMessagePriceChanged paidMessagePriceChanged;
    /**
     * Optional.
     * The number of Telegram Stars that were paid by the sender of the message to send it
     */
    @JsonProperty(PAID_STAR_COUNT_FIELD)
    private Integer paidStarCount;
    /**
     * Optional.
     * Service message: the price for paid messages in the corresponding direct messages chat of a channel has changed
     */
    @JsonProperty(DIRECT_MESSAGE_PRICE_CHANGED_FIELD)
    private DirectMessagePriceChanged directMessagePriceChanged;
    /**
     * Optional.
     * Message is a checklist
     */
    @JsonProperty(CHECKLIST_FIELD)
    private Checklist checklist;
    /**
     * Optional.
     * Service message: some tasks in a checklist were marked as done or not done
     */
    @JsonProperty(CHECKLIST_TASKS_DONE_FIELD)
    private ChecklistTasksDone checklistTasksDone;
    /**
     * Optional.
     * Service message: tasks were added to a checklist
     */
    @JsonProperty(CHECKLIST_TASKS_ADDED_FIELD)
    private ChecklistTasksAdded checklistTasksAdded;
    /**
     * Optional.
     * Identifier of the specific checklist task that is being replied to
     */
    @JsonProperty(REPLY_TO_CHECKLIST_TASK_ID_FIELD)
    private Integer replyToChecklistTaskId;
    /**
     * Optional.
     * True, if the message is a paid post. Note that such posts must not be deleted for 24 hours
     * to receive the payment and can't be edited.
     */
    @JsonProperty(IS_PAID_POST_FIELD)
    private Boolean isPaidPost;
    /**
     * Optional.
     * Information about the direct messages chat topic that contains the message
     */
    @JsonProperty(DIRECT_MESSAGES_TOPIC_FIELD)
    private DirectMessagesTopic directMessagesTopic;
    /**
     * Optional.
     * Information about suggested post parameters if the message is a suggested post in a channel direct messages chat.
     * If the message is an approved or declined suggested post, then it can't be edited.
     */
    @JsonProperty(SUGGESTED_POST_INFO_FIELD)
    private SuggestedPostInfo suggestedPostInfo;
    /**
     * Optional.
     * Service message: a suggested post was approved
     */
    @JsonProperty(SUGGESTED_POST_APPROVED_FIELD)
    private SuggestedPostApproved suggestedPostApproved;
    /**
     * Optional.
     * Service message: approval of a suggested post has failed
     */
    @JsonProperty(SUGGESTED_POST_APPROVAL_FAILED_FIELD)
    private SuggestedPostApprovalFailed suggestedPostApprovalFailed;
    /**
     * Optional.
     * Service message: a suggested post was declined
     */
    @JsonProperty(SUGGESTED_POST_DECLINED_FIELD)
    private SuggestedPostDeclined suggestedPostDeclined;
    /**
     * Optional.
     * Service message: payment for a suggested post was received
     */
    @JsonProperty(SUGGESTED_POST_PAID_FIELD)
    private SuggestedPostPaid suggestedPostPaid;
    /**
     * Optional.
     * Service message: payment for a suggested post was refunded
     */
    @JsonProperty(SUGGESTED_POST_REFUNDED_FIELD)
    private SuggestedPostRefunded suggestedPostRefunded;
    /**
     * Optional.
     * Service message: chat owner has left
     */
    @JsonProperty(CHAT_OWNER_LEFT_FIELD)
    private ChatOwnerLeft chatOwnerLeft;
    /**
     * Optional.
     * Service message: chat owner has changed
     */
    @JsonProperty(CHAT_OWNER_CHANGED_FIELD)
    private ChatOwnerChanged chatOwnerChanged;
    /**
     * Optional.
     * Persistent identifier of the specific poll option that is being replied to
     */
    @JsonProperty(REPLY_TO_POLL_OPTION_ID_FIELD)
    private String replyToPollOptionId;
    /**
     * Optional.
     * Service message: user created a bot that will be managed by the current bot
     */
    @JsonProperty(MANAGED_BOT_CREATED_FIELD)
    private ManagedBotCreated managedBotCreated;
    /**
     * Optional.
     * Service message: answer option was added to a poll
     */
    @JsonProperty(POLL_OPTION_ADDED_FIELD)
    private PollOptionAdded pollOptionAdded;
    /**
     * Optional.
     * Service message: answer option was deleted from a poll
     */
    @JsonProperty(POLL_OPTION_DELETED_FIELD)
    private PollOptionDeleted pollOptionDeleted;
    /**
     * Optional.
     * Message is a rich formatted message
     */
    @JsonProperty(RICH_MESSAGE_FIELD)
    private RichMessage richMessage;
    /**
     * Optional.
     * For ephemeral messages, the user who received the message
     */
    @JsonProperty(RECEIVER_USER_FIELD)
    private User receiverUser;
    /**
     * Optional.
     * For ephemeral messages, identifier of the ephemeral message inside this chat.
     * The identifier may be reused for another ephemeral message after the message is deleted or expires.
     */
    @JsonProperty(EPHEMERAL_MESSAGE_ID_FIELD)
    private Integer ephemeralMessageId;
    /**
     * Optional.
     * Service message: chat added to a Community
     */
    @JsonProperty(COMMUNITY_CHAT_ADDED_FIELD)
    private CommunityChatAdded communityChatAdded;
    /**
     * Optional.
     * Service message: chat removed from a Community
     */
    @JsonProperty(COMMUNITY_CHAT_REMOVED_FIELD)
    private CommunityChatRemoved communityChatRemoved;
    /**
     * Optional.
     * Service message: chat was joined by a user from a Community
     */
    @JsonProperty(COMMUNITY_CHAT_JOINED_FIELD)
    private CommunityChatJoined communityChatJoined;

    /** Optional. Service message about a transfer with a TON wallet. */
    @JsonProperty("ton_wallet_transfer")
    private TonWalletTransfer tonWalletTransfer;

    /** Optional. Service message: the sender used a link allowing messages without paying Stars. */
    @JsonProperty("paid_messages_waived")
    private PaidMessagesWaived paidMessagesWaived;

    /** Optional. Information about the HTML widget in the message. */
    @JsonProperty("widget")
    private Widget widget;

    /** Preserves the 10.3 all-arguments constructor signature. */
    public Message(
            Integer messageId,
            Integer messageThreadId,
            User from,
            Integer date,
            Chat chat,
            User forwardFrom,
            Chat forwardFromChat,
            Integer forwardDate,
            String text,
            List<MessageEntity> entities,
            List<MessageEntity> captionEntities,
            Audio audio,
            Document document,
            List<PhotoSize> photo,
            Sticker sticker,
            Video video,
            Contact contact,
            Location location,
            Venue venue,
            Animation animation,
            MaybeInaccessibleMessage pinnedMessage,
            List<User> newChatMembers,
            User leftChatMember,
            String newChatTitle,
            List<PhotoSize> newChatPhoto,
            Boolean deleteChatPhoto,
            Boolean groupchatCreated,
            Message replyToMessage,
            Voice voice,
            String caption,
            Boolean superGroupCreated,
            Boolean channelChatCreated,
            Long migrateToChatId,
            Long migrateFromChatId,
            Integer editDate,
            Game game,
            Integer forwardFromMessageId,
            Invoice invoice,
            SuccessfulPayment successfulPayment,
            VideoNote videoNote,
            String authorSignature,
            String forwardSignature,
            String mediaGroupId,
            String connectedWebsite,
            PassportData passportData,
            String forwardSenderName,
            Poll poll,
            InlineKeyboardMarkup replyMarkup,
            Dice dice,
            User viaBot,
            Chat senderChat,
            ProximityAlertTriggered proximityAlertTriggered,
            MessageAutoDeleteTimerChanged messageAutoDeleteTimerChanged,
            Boolean isAutomaticForward,
            Boolean hasProtectedContent,
            WebAppData webAppData,
            VideoChatStarted videoChatStarted,
            VideoChatEnded videoChatEnded,
            VideoChatParticipantsInvited videoChatParticipantsInvited,
            VideoChatScheduled videoChatScheduled,
            Boolean isTopicMessage,
            ForumTopicCreated forumTopicCreated,
            ForumTopicClosed forumTopicClosed,
            ForumTopicReopened forumTopicReopened,
            ForumTopicEdited forumTopicEdited,
            GeneralForumTopicHidden generalForumTopicHidden,
            GeneralForumTopicUnhidden generalForumTopicUnhidden,
            WriteAccessAllowed writeAccessAllowed,
            Boolean hasMediaSpoiler,
            UserShared userShared,
            ChatShared chatShared,
            Story story,
            ExternalReplyInfo externalReplyInfo,
            MessageOrigin forwardOrigin,
            LinkPreviewOptions linkPreviewOptions,
            TextQuote quote,
            UsersShared usersShared,
            GiveawayCreated giveawayCreated,
            Giveaway giveaway,
            GiveawayWinners giveawayWinners,
            GiveawayCompleted giveawayCompleted,
            Story replyToStory,
            ChatBoostAdded boostAdded,
            Integer senderBoostCount,
            String businessConnectionId,
            User senderBusinessBot,
            String senderTag,
            User guestBotCallerUser,
            Chat guestBotCallerChat,
            String guestQueryId,
            LivePhoto livePhoto,
            Boolean isFromOffline,
            ChatBackground chatBackgroundSet,
            String effectId,
            Boolean showCaptionAboveMedia,
            PaidMediaInfo paidMedia,
            RefundedPayment refundedPayment,
            GiftInfo gift,
            UniqueGiftInfo uniqueGift,
            GiftInfo giftUpgradeSent,
            PaidMessagePriceChanged paidMessagePriceChanged,
            Integer paidStarCount,
            DirectMessagePriceChanged directMessagePriceChanged,
            Checklist checklist,
            ChecklistTasksDone checklistTasksDone,
            ChecklistTasksAdded checklistTasksAdded,
            Integer replyToChecklistTaskId,
            Boolean isPaidPost,
            DirectMessagesTopic directMessagesTopic,
            SuggestedPostInfo suggestedPostInfo,
            SuggestedPostApproved suggestedPostApproved,
            SuggestedPostApprovalFailed suggestedPostApprovalFailed,
            SuggestedPostDeclined suggestedPostDeclined,
            SuggestedPostPaid suggestedPostPaid,
            SuggestedPostRefunded suggestedPostRefunded,
            ChatOwnerLeft chatOwnerLeft,
            ChatOwnerChanged chatOwnerChanged,
            String replyToPollOptionId,
            ManagedBotCreated managedBotCreated,
            PollOptionAdded pollOptionAdded,
            PollOptionDeleted pollOptionDeleted,
            RichMessage richMessage,
            User receiverUser,
            Integer ephemeralMessageId,
            CommunityChatAdded communityChatAdded,
            CommunityChatRemoved communityChatRemoved,
            CommunityChatJoined communityChatJoined) {
        this(messageId, messageThreadId, from, date, chat, forwardFrom, forwardFromChat, forwardDate, text, entities,
                captionEntities, audio, document, photo, sticker, video, contact, location, venue, animation, pinnedMessage,
                newChatMembers, leftChatMember, newChatTitle, newChatPhoto, deleteChatPhoto, groupchatCreated, replyToMessage,
                voice, caption, superGroupCreated, channelChatCreated, migrateToChatId, migrateFromChatId, editDate, game,
                forwardFromMessageId, invoice, successfulPayment, videoNote, authorSignature, forwardSignature, mediaGroupId,
                connectedWebsite, passportData, forwardSenderName, poll, replyMarkup, dice, viaBot, senderChat,
                proximityAlertTriggered, messageAutoDeleteTimerChanged, isAutomaticForward, hasProtectedContent, webAppData,
                videoChatStarted, videoChatEnded, videoChatParticipantsInvited, videoChatScheduled, isTopicMessage,
                forumTopicCreated, forumTopicClosed, forumTopicReopened, forumTopicEdited, generalForumTopicHidden,
                generalForumTopicUnhidden, writeAccessAllowed, hasMediaSpoiler, userShared, chatShared, story, externalReplyInfo,
                forwardOrigin, linkPreviewOptions, quote, usersShared, giveawayCreated, giveaway, giveawayWinners,
                giveawayCompleted, replyToStory, boostAdded, senderBoostCount, businessConnectionId, senderBusinessBot,
                senderTag, guestBotCallerUser, guestBotCallerChat, guestQueryId, livePhoto, isFromOffline, chatBackgroundSet,
                effectId, showCaptionAboveMedia, paidMedia, refundedPayment, gift, uniqueGift, giftUpgradeSent,
                paidMessagePriceChanged, paidStarCount, directMessagePriceChanged, checklist, checklistTasksDone,
                checklistTasksAdded, replyToChecklistTaskId, isPaidPost, directMessagesTopic, suggestedPostInfo,
                suggestedPostApproved, suggestedPostApprovalFailed, suggestedPostDeclined, suggestedPostPaid,
                suggestedPostRefunded, chatOwnerLeft, chatOwnerChanged, replyToPollOptionId, managedBotCreated,
                pollOptionAdded, pollOptionDeleted, richMessage, receiverUser, ephemeralMessageId, communityChatAdded,
                communityChatRemoved, communityChatJoined, null, null, null);
    }

    @JsonIgnore
    public boolean hasWidget() {
        return widget != null;
    }

    public List<MessageEntity> getEntities() {
        if (entities != null) {
            entities.forEach(x -> x.computeText(text));
        }
        return entities;
    }

    public List<MessageEntity> getCaptionEntities() {
        if (captionEntities != null) {
            captionEntities.forEach(x -> x.computeText(caption));
        }
        return captionEntities;
    }

    @JsonIgnore
    public List<User> getNewChatMembers() {
        return newChatMembers == null ? new ArrayList<>() : newChatMembers;
    }

    @JsonIgnore
    public boolean hasSticker() {
        return sticker != null;
    }

    @JsonIgnore
    public boolean isTopicMessage() {
        return isTopicMessage != null && isTopicMessage;
    }

    @JsonIgnore
    @Override
    public boolean isGroupMessage() {
        return chat.isGroupChat();
    }

    @JsonIgnore
    @Override
    public boolean isUserMessage() {
        return chat.isUserChat();
    }

    @JsonIgnore
    public boolean isChannelMessage() {
        return chat.isChannelChat();
    }

    @JsonIgnore
    @Override
    public boolean isSuperGroupMessage() {
        return chat.isSuperGroupChat();
    }

    @JsonIgnore
    @Override
    public Long getChatId() {
        return chat.getId();
    }

    @JsonIgnore
    public boolean hasText() {
        return text != null && !text.isEmpty();
    }

    @JsonIgnore
    public boolean isCommand() {
        return getCommand() != null;
    }

    @JsonIgnore
    public String getCommand() {
        if (hasText() && hasEntities()) {
            for (var entity : getEntities()) {
                if (entity != null && NumberUtils.INTEGER_ZERO.equals(entity.getOffset())) {
                    if (EntityType.BOTCOMMAND.equals(entity.getType())) {
                        return entity.getText();
                    }

                    break;
                }
            }
        }

        return null;
    }

    @JsonIgnore
    public boolean hasDocument() {
        return this.document != null;
    }

    @JsonIgnore
    public boolean hasVideo() {
        return this.video != null;
    }

    @JsonIgnore
    public boolean hasAudio() {
        return this.audio != null;
    }

    @JsonIgnore
    public boolean hasVoice() {
        return this.voice != null;
    }

    @JsonIgnore
    public boolean isReply() {
        return this.replyToMessage != null;
    }

    @JsonIgnore
    public boolean hasLocation() {
        return location != null;
    }

    @JsonIgnore
    public boolean hasGame() {
        return game != null;
    }

    @JsonIgnore
    public boolean hasEntities() {
        return entities != null && !entities.isEmpty();
    }

    @JsonIgnore
    public boolean hasPhoto() {
        return photo != null && !photo.isEmpty();
    }

    @JsonIgnore
    public boolean hasInvoice() {
        return invoice != null;
    }

    @JsonIgnore
    public boolean hasSuccessfulPayment() {
        return successfulPayment != null;
    }

    @JsonIgnore
    public boolean hasContact() {
        return contact != null;
    }

    @JsonIgnore
    public boolean hasVideoNote() {
        return videoNote != null;
    }

    @JsonIgnore
    public boolean hasPassportData() {
        return passportData != null;
    }

    @JsonIgnore
    public boolean hasAnimation() {
        return animation != null;
    }

    @JsonIgnore
    public boolean hasPoll() {
        return poll != null;
    }

    @JsonIgnore
    public boolean hasDice() {
        return dice != null;
    }

    @JsonIgnore
    public boolean hasViaBot() {
        return viaBot != null;
    }

    @JsonIgnore
    public boolean hasReplyMarkup() {
        return replyMarkup != null;
    }

    @JsonIgnore
    public boolean hasMessageAutoDeleteTimerChanged() {
        return messageAutoDeleteTimerChanged != null;
    }

    @JsonIgnore
    public boolean hasWebAppData() {
        return webAppData != null;
    }

    @JsonIgnore
    public boolean hasVideoChatStarted() {
        return videoChatStarted != null;
    }

    @JsonIgnore
    public boolean hasVideoChatEnded() {
        return videoChatEnded != null;
    }

    @JsonIgnore
    public boolean hasVideoChatScheduled() {
        return videoChatScheduled != null;
    }

    @JsonIgnore
    public boolean hasVideoChatParticipantsInvited() {
        return videoChatParticipantsInvited != null;
    }

    @JsonIgnore
    public boolean hasForumTopicCreated() {
        return forumTopicCreated != null;
    }

    @JsonIgnore
    public boolean hasForumTopicClosed() {
        return forumTopicClosed != null;
    }

    @JsonIgnore
    public boolean hasForumTopicReopened() {
        return forumTopicReopened != null;
    }

    @JsonIgnore
    public boolean hasUserShared() {
        return userShared != null;
    }

    @JsonIgnore
    public boolean hasChatShared() {
        return chatShared != null;
    }

    @JsonIgnore
    public boolean hasStory() {
        return story != null;
    }

    @JsonIgnore
    public boolean hasWriteAccessAllowed() {
        return writeAccessAllowed != null;
    }

    @JsonIgnore
    public boolean hasReplyToStory() {
        return replyToStory != null;
    }

    @JsonIgnore
    public boolean hasBoostAdded() {
        return boostAdded != null;
    }

    @JsonIgnore
    public boolean hasPaidMedia() {
        return paidMedia != null;
    }

    @JsonIgnore
    public boolean hasCaption() {
        return caption != null;
    }

    @JsonIgnore
    public boolean hasGift() {
        return gift != null;
    }

    @JsonIgnore
    public boolean hasUniqueGift() {
        return uniqueGift != null;
    }

    @JsonIgnore
    public boolean hasPaidMessagePriceChanged() {
        return paidMessagePriceChanged != null;
    }

    @JsonIgnore
    public boolean hasPaidStarCount() {
        return paidStarCount != null;
    }

    @JsonIgnore
    public boolean hasDirectMessagePriceChanged() {
        return directMessagePriceChanged != null;
    }

    @JsonIgnore
    public boolean hasChecklist() {
        return checklist != null;
    }

    @JsonIgnore
    public boolean hasChecklistTasksDone() {
        return checklistTasksDone != null;
    }

    @JsonIgnore
    public boolean hasChecklistTasksAdded() {
        return checklistTasksAdded != null;
    }

    @JsonIgnore
    public boolean hasReplyToChecklistTaskId() {
        return replyToChecklistTaskId != null;
    }

    @JsonIgnore
    public boolean isPaidPost() {
        return isPaidPost != null && isPaidPost;
    }

    @JsonIgnore
    public boolean hasDirectMessagesTopic() {
        return directMessagesTopic != null;
    }

    @JsonIgnore
    public boolean hasSuggestedPostInfo() {
        return suggestedPostInfo != null;
    }

    @JsonIgnore
    public boolean hasSuggestedPostApproved() {
        return suggestedPostApproved != null;
    }

    @JsonIgnore
    public boolean hasSuggestedPostApprovalFailed() {
        return suggestedPostApprovalFailed != null;
    }

    @JsonIgnore
    public boolean hasSuggestedPostDeclined() {
        return suggestedPostDeclined != null;
    }

    @JsonIgnore
    public boolean hasSuggestedPostPaid() {
        return suggestedPostPaid != null;
    }

    @JsonIgnore
    public boolean hasSuggestedPostRefunded() {
        return suggestedPostRefunded != null;
    }

    @JsonIgnore
    public boolean hasChatOwnerChanged() {
        return chatOwnerChanged != null;
    }

    @JsonIgnore
    public boolean hasChatOwnerLeft() {
        return chatOwnerLeft != null;
    }

    @JsonIgnore
    public boolean hasSenderTag() {
        return senderTag != null;
    }

    public boolean hasLivePhoto() {
        return livePhoto != null;
    }

    @JsonIgnore
    public boolean hasReceiverUser() {
        return receiverUser != null;
    }

    @JsonIgnore
    public boolean hasEphemeralMessageId() {
        return ephemeralMessageId != null;
    }

    @JsonIgnore
    public boolean hasCommunityChatAdded() {
        return communityChatAdded != null;
    }

    @JsonIgnore
    public boolean hasCommunityChatRemoved() {
        return communityChatRemoved != null;
    }

    @JsonIgnore
    public boolean hasCommunityChatJoined() {
        return communityChatJoined != null;
    }


}
