package org.telegram.telegrambots.meta.api.objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.telegram.telegrambots.meta.api.interfaces.BotApiObject;
import org.telegram.telegrambots.meta.api.methods.GetMeFullInfo;

/**
 * This object represents a Telegram user or bot.
 * @author Ruben Bermudez
 * @version 6.1
 */
@EqualsAndHashCode(callSuper = false)
@Getter
@Setter
@ToString
@RequiredArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class User implements BotApiObject {
    private static final String ID_FIELD = "id";
    private static final String FIRST_NAME_FIELD = "first_name";
    private static final String IS_BOT_FIELD = "is_bot";
    private static final String LAST_NAME_FIELD = "last_name";
    private static final String USERNAME_FIELD = "username";
    private static final String LANGUAGE_CODE_FIELD = "language_code";
    private static final String CAN_JOIN_GROUPS_FIELD = "can_join_groups";
    private static final String CAN_READ_ALL_GROUP_MESSAGES_FIELD = "can_read_all_group_messages";
    private static final String SUPPORT_INLINE_QUERIES_FIELD = "supports_inline_queries";
    private static final String IS_PREMIUM_FIELD = "is_premium";
    private static final String ADDED_TO_ATTACHMENT_MENU_FIELD = "added_to_attachment_menu";
    private static final String CAN_CONNECT_TO_BUSINESS_FIELD = "can_connect_to_business";
    private static final String HAS_MAIN_WEB_APP_FIELD = "has_main_web_app";
    private static final String HAS_TOPICS_ENABLED_FIELD = "has_topics_enabled";
    private static final String ALLOWS_USERS_TO_CREATE_TOPICS_FIELD = "allows_users_to_create_topics";
    private static final String CAN_MANAGE_BOTS_FIELD = "can_manage_bots";
    private static final String SUPPORTS_GUEST_QUERIES_FIELD = "supports_guest_queries";
    private static final String SUPPORTS_JOIN_REQUEST_QUERIES_FIELD = "supports_join_request_queries";

    /**
     * Unique identifier for this user or bot.
     *
     * @apiNote This number may have more than 32 significant bits and some programming languages may have difficulty/silent defects in interpreting it.
     * But it has at most 52 significant bits, so a 64-bit integer or double-precision float type are safe for storing this identifier.
     */
    @JsonProperty(ID_FIELD)
    @NonNull
    private Long id;
    /**
     * User‘s or bot’s first name
     */
    @JsonProperty(FIRST_NAME_FIELD)
    @NonNull
    private String firstName;
    /**
     * True, if this user is a bot
     */
    @JsonProperty(IS_BOT_FIELD)
    @NonNull
    private Boolean isBot;
    /**
     * Optional.
     * User‘s or bot’s last name
     */
    @JsonProperty(LAST_NAME_FIELD)
    private String lastName;
    /**
     * Optional.
     * User‘s or bot’s username
     */
    @JsonProperty(USERNAME_FIELD)
    private String userName;
    /**
     * Optional.
     * IETF language tag of the user's language
     */
    @JsonProperty(LANGUAGE_CODE_FIELD)
    private String languageCode;
    /**
     * Optional.
     * True, if the bot can be invited to groups. Returned only in getMe.
     */
    @JsonProperty(CAN_JOIN_GROUPS_FIELD)
    private Boolean canJoinGroups;
    /**
     * Optional.
     * True, if privacy mode is disabled for the bot. Returned only in getMe.
     */
    @JsonProperty(CAN_READ_ALL_GROUP_MESSAGES_FIELD)
    private Boolean canReadAllGroupMessages;
    /**
     * Optional.
     * True, if the bot supports inline queries. Returned only in getMe.
     */
    @JsonProperty(SUPPORT_INLINE_QUERIES_FIELD)
    private Boolean supportInlineQueries;
    /**
     * Optional.
     * True, if this user is a Telegram Premium user
     */
    @JsonProperty(IS_PREMIUM_FIELD)
    private Boolean isPremium;
    /**
     * Optional.
     * True, if this user added the bot to the attachment menu
     */
    @JsonProperty(ADDED_TO_ATTACHMENT_MENU_FIELD)
    private Boolean addedToAttachmentMenu;
    /**
     * Optional.
     * True, if the bot can be connected to a Telegram Business account to receive its messages.
     * Returned only in getMe.
     */
    @JsonProperty(CAN_CONNECT_TO_BUSINESS_FIELD)
    private Boolean canConnectToBusiness;
    /**
     * Optional.
     * True, if the bot has a main Web App.
     * @apiNote Returned only in getMe.
     */
    @JsonProperty(HAS_MAIN_WEB_APP_FIELD)
    private Boolean hasMainWebApp;
    /**
     * Optional.
     * True, if the bot has forum topic mode enabled in private chats.
     * @apiNote Returned only in getMe.
     */
    @JsonProperty(HAS_TOPICS_ENABLED_FIELD)
    private Boolean hasTopicsEnabled;
    /**
     * Optional.
     * True, if the bot allows users to create and delete topics in private chats.
     * @apiNote Returned only in getMe.
     */
    @JsonProperty(ALLOWS_USERS_TO_CREATE_TOPICS_FIELD)
    private Boolean allowsUsersToCreateTopics;
    /**
     * Optional.
     * True, if other bots can be created to be controlled by the bot.
     * @apiNote Returned only in getMe.
     */
    @JsonProperty(CAN_MANAGE_BOTS_FIELD)
    private Boolean canManageBots;
    /**
     * Optional.
     * True, if the bot supports guest queries from chats it is not a member of.
     * @apiNote Returned only in getMe.
     */
    @JsonProperty(SUPPORTS_GUEST_QUERIES_FIELD)
    private Boolean supportsGuestQueries;
    /**
     * Optional.
     * True, if the bot supports join request queries and can be assigned to process them.
     * @apiNote Returned only in getMe.
     */
    @JsonProperty(SUPPORTS_JOIN_REQUEST_QUERIES_FIELD)
    private Boolean supportsJoinRequestQueries;

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public Boolean getCanJoinGroups() {
        return canJoinGroups;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public void setCanJoinGroups(Boolean canJoinGroups) {
        this.canJoinGroups = canJoinGroups;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public Boolean getCanReadAllGroupMessages() {
        return canReadAllGroupMessages;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public void setCanReadAllGroupMessages(Boolean canReadAllGroupMessages) {
        this.canReadAllGroupMessages = canReadAllGroupMessages;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo#getSupportsInlineQueries()}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public Boolean getSupportInlineQueries() {
        return supportInlineQueries;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo#getSupportsInlineQueries()}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public void setSupportInlineQueries(Boolean supportInlineQueries) {
        this.supportInlineQueries = supportInlineQueries;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public Boolean getCanConnectToBusiness() {
        return canConnectToBusiness;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public void setCanConnectToBusiness(Boolean canConnectToBusiness) {
        this.canConnectToBusiness = canConnectToBusiness;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public Boolean getHasMainWebApp() {
        return hasMainWebApp;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public void setHasMainWebApp(Boolean hasMainWebApp) {
        this.hasMainWebApp = hasMainWebApp;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public Boolean getHasTopicsEnabled() {
        return hasTopicsEnabled;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public void setHasTopicsEnabled(Boolean hasTopicsEnabled) {
        this.hasTopicsEnabled = hasTopicsEnabled;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public Boolean getAllowsUsersToCreateTopics() {
        return allowsUsersToCreateTopics;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public void setAllowsUsersToCreateTopics(Boolean allowsUsersToCreateTopics) {
        this.allowsUsersToCreateTopics = allowsUsersToCreateTopics;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public Boolean getCanManageBots() {
        return canManageBots;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public void setCanManageBots(Boolean canManageBots) {
        this.canManageBots = canManageBots;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public Boolean getSupportsGuestQueries() {
        return supportsGuestQueries;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public void setSupportsGuestQueries(Boolean supportsGuestQueries) {
        this.supportsGuestQueries = supportsGuestQueries;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public Boolean getSupportsJoinRequestQueries() {
        return supportsJoinRequestQueries;
    }

    /**
     * @deprecated Bot settings are available on {@link BotFullInfo}. Use {@link GetMeFullInfo} to retrieve them.
     */
    @Deprecated(forRemoval = true)
    public void setSupportsJoinRequestQueries(Boolean supportsJoinRequestQueries) {
        this.supportsJoinRequestQueries = supportsJoinRequestQueries;
    }

    public static abstract class UserBuilder<C extends User, B extends UserBuilder<C, B>> {
        /**
         * @deprecated Bot settings are available through the {@link BotFullInfo} builder.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(CAN_JOIN_GROUPS_FIELD)
        public B canJoinGroups(Boolean canJoinGroups) {
            this.canJoinGroups = canJoinGroups;
            return self();
        }

        /**
         * @deprecated Bot settings are available through the {@link BotFullInfo} builder.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(CAN_READ_ALL_GROUP_MESSAGES_FIELD)
        public B canReadAllGroupMessages(Boolean canReadAllGroupMessages) {
            this.canReadAllGroupMessages = canReadAllGroupMessages;
            return self();
        }

        /**
         * @deprecated Bot settings are available through the {@link BotFullInfo} builder.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(SUPPORT_INLINE_QUERIES_FIELD)
        public B supportInlineQueries(Boolean supportInlineQueries) {
            this.supportInlineQueries = supportInlineQueries;
            return self();
        }

        /**
         * @deprecated Bot settings are available through the {@link BotFullInfo} builder.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(CAN_CONNECT_TO_BUSINESS_FIELD)
        public B canConnectToBusiness(Boolean canConnectToBusiness) {
            this.canConnectToBusiness = canConnectToBusiness;
            return self();
        }

        /**
         * @deprecated Bot settings are available through the {@link BotFullInfo} builder.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(HAS_MAIN_WEB_APP_FIELD)
        public B hasMainWebApp(Boolean hasMainWebApp) {
            this.hasMainWebApp = hasMainWebApp;
            return self();
        }

        /**
         * @deprecated Bot settings are available through the {@link BotFullInfo} builder.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(HAS_TOPICS_ENABLED_FIELD)
        public B hasTopicsEnabled(Boolean hasTopicsEnabled) {
            this.hasTopicsEnabled = hasTopicsEnabled;
            return self();
        }

        /**
         * @deprecated Bot settings are available through the {@link BotFullInfo} builder.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(ALLOWS_USERS_TO_CREATE_TOPICS_FIELD)
        public B allowsUsersToCreateTopics(Boolean allowsUsersToCreateTopics) {
            this.allowsUsersToCreateTopics = allowsUsersToCreateTopics;
            return self();
        }

        /**
         * @deprecated Bot settings are available through the {@link BotFullInfo} builder.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(CAN_MANAGE_BOTS_FIELD)
        public B canManageBots(Boolean canManageBots) {
            this.canManageBots = canManageBots;
            return self();
        }

        /**
         * @deprecated Bot settings are available through the {@link BotFullInfo} builder.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(SUPPORTS_GUEST_QUERIES_FIELD)
        public B supportsGuestQueries(Boolean supportsGuestQueries) {
            this.supportsGuestQueries = supportsGuestQueries;
            return self();
        }

        /**
         * @deprecated Bot settings are available through the {@link BotFullInfo} builder.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(SUPPORTS_JOIN_REQUEST_QUERIES_FIELD)
        public B supportsJoinRequestQueries(Boolean supportsJoinRequestQueries) {
            this.supportsJoinRequestQueries = supportsJoinRequestQueries;
            return self();
        }
    }
}
