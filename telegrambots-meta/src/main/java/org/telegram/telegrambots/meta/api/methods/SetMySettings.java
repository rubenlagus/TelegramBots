package org.telegram.telegrambots.meta.api.methods;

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
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethodBoolean;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;

import java.util.Set;

/**
 * Use this method to change settings of the bot. Settings that aren't specified remain unchanged.
 * Returns True on success.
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
public class SetMySettings extends BotApiMethodBoolean {
    public static final String PATH = "setMySettings";

    private static final Set<Integer> INLINE_FEEDBACK_SHARE_DENOMINATORS = Set.of(0, 1, 10, 100, 1000);
    private static final Set<String> CALLBACK_QUERY_MODES = Set.of("default", "auto", "inline");

    @JsonProperty("supports_inline_queries")
    private Boolean supportsInlineQueries;
    @JsonProperty("inline_query_placeholder")
    private String inlineQueryPlaceholder;
    @JsonProperty("needs_inline_query_location")
    private Boolean needsInlineQueryLocation;
    @JsonProperty("inline_feedback_share_denominator")
    private Integer inlineFeedbackShareDenominator;
    @JsonProperty("can_join_groups")
    private Boolean canJoinGroups;
    @JsonProperty("can_read_all_group_messages")
    private Boolean canReadAllGroupMessages;
    @JsonProperty("can_connect_to_business")
    private Boolean canConnectToBusiness;
    @JsonProperty("can_manage_bots")
    private Boolean canManageBots;
    @JsonProperty("supports_guest_queries")
    private Boolean supportsGuestQueries;
    @JsonProperty("supports_join_request_queries")
    private Boolean supportsJoinRequestQueries;
    @JsonProperty("has_topics_enabled")
    private Boolean hasTopicsEnabled;
    @JsonProperty("allows_users_to_create_topics")
    private Boolean allowsUsersToCreateTopics;
    @JsonProperty("has_topic_sidebar")
    private Boolean hasTopicSidebar;
    @JsonProperty("can_communicate_with_bots")
    private Boolean canCommunicateWithBots;
    @JsonProperty("callback_query_mode")
    private String callbackQueryMode;

    @Override
    public void validate() throws TelegramApiValidationException {
        if (inlineFeedbackShareDenominator != null
                && !INLINE_FEEDBACK_SHARE_DENOMINATORS.contains(inlineFeedbackShareDenominator)) {
            throw new TelegramApiValidationException(
                    "InlineFeedbackShareDenominator must be one of 0, 1, 10, 100, or 1000", this);
        }
        if (callbackQueryMode != null && !CALLBACK_QUERY_MODES.contains(callbackQueryMode)) {
            throw new TelegramApiValidationException(
                    "CallbackQueryMode must be one of default, auto, or inline", this);
        }
    }

    @Override
    public String getMethod() {
        return PATH;
    }
}