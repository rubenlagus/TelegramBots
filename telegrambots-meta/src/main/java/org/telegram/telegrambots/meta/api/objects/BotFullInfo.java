package org.telegram.telegrambots.meta.api.objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

/**
 * This object contains full information about the bot itself.
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ToString(callSuper = true)
@SuperBuilder
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@SuppressWarnings("removal")
public class BotFullInfo extends User {
    private static final long serialVersionUID = 1L;
    @JsonProperty("active_usernames")
    private List<String> activeUsernames;
    @JsonProperty("inline_query_placeholder")
    private String inlineQueryPlaceholder;
    @JsonProperty("needs_inline_query_location")
    private Boolean needsInlineQueryLocation;
    @JsonProperty("has_topic_sidebar")
    private Boolean hasTopicSidebar;

    @Override
    protected boolean canEqual(Object other) {
        return other instanceof User;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof User && super.equals(other);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @JsonIgnore
    public Boolean getSupportsInlineQueries() {
        return getSupportInlineQueries();
    }

    @JsonIgnore
    public void setSupportsInlineQueries(Boolean supportsInlineQueries) {
        setSupportInlineQueries(supportsInlineQueries);
    }

    @Override
    public Boolean getCanJoinGroups() {
        return super.getCanJoinGroups();
    }

    @Override
    public void setCanJoinGroups(Boolean canJoinGroups) {
        super.setCanJoinGroups(canJoinGroups);
    }

    @Override
    public Boolean getCanReadAllGroupMessages() {
        return super.getCanReadAllGroupMessages();
    }

    @Override
    public void setCanReadAllGroupMessages(Boolean canReadAllGroupMessages) {
        super.setCanReadAllGroupMessages(canReadAllGroupMessages);
    }

    @Override
    public Boolean getSupportInlineQueries() {
        return super.getSupportInlineQueries();
    }

    @Override
    public void setSupportInlineQueries(Boolean supportInlineQueries) {
        super.setSupportInlineQueries(supportInlineQueries);
    }

    @Override
    public Boolean getCanConnectToBusiness() {
        return super.getCanConnectToBusiness();
    }

    @Override
    public void setCanConnectToBusiness(Boolean canConnectToBusiness) {
        super.setCanConnectToBusiness(canConnectToBusiness);
    }

    @Override
    public Boolean getHasMainWebApp() {
        return super.getHasMainWebApp();
    }

    @Override
    public void setHasMainWebApp(Boolean hasMainWebApp) {
        super.setHasMainWebApp(hasMainWebApp);
    }

    @Override
    public Boolean getHasTopicsEnabled() {
        return super.getHasTopicsEnabled();
    }

    @Override
    public void setHasTopicsEnabled(Boolean hasTopicsEnabled) {
        super.setHasTopicsEnabled(hasTopicsEnabled);
    }

    @Override
    public Boolean getAllowsUsersToCreateTopics() {
        return super.getAllowsUsersToCreateTopics();
    }

    @Override
    public void setAllowsUsersToCreateTopics(Boolean allowsUsersToCreateTopics) {
        super.setAllowsUsersToCreateTopics(allowsUsersToCreateTopics);
    }

    @Override
    public Boolean getCanManageBots() {
        return super.getCanManageBots();
    }

    @Override
    public void setCanManageBots(Boolean canManageBots) {
        super.setCanManageBots(canManageBots);
    }

    @Override
    public Boolean getSupportsGuestQueries() {
        return super.getSupportsGuestQueries();
    }

    @Override
    public void setSupportsGuestQueries(Boolean supportsGuestQueries) {
        super.setSupportsGuestQueries(supportsGuestQueries);
    }

    @Override
    public Boolean getSupportsJoinRequestQueries() {
        return super.getSupportsJoinRequestQueries();
    }

    @Override
    public void setSupportsJoinRequestQueries(Boolean supportsJoinRequestQueries) {
        super.setSupportsJoinRequestQueries(supportsJoinRequestQueries);
    }

    public static abstract class BotFullInfoBuilder<C extends BotFullInfo, B extends BotFullInfoBuilder<C, B>>
            extends User.UserBuilder<C, B> {
        @Override
        @JsonProperty("can_join_groups")
        public B canJoinGroups(Boolean canJoinGroups) {
            return super.canJoinGroups(canJoinGroups);
        }

        @Override
        @JsonProperty("can_read_all_group_messages")
        public B canReadAllGroupMessages(Boolean canReadAllGroupMessages) {
            return super.canReadAllGroupMessages(canReadAllGroupMessages);
        }

        @Override
        @JsonProperty("supports_inline_queries")
        public B supportInlineQueries(Boolean supportInlineQueries) {
            return super.supportInlineQueries(supportInlineQueries);
        }

        @JsonIgnore
        public B supportsInlineQueries(Boolean supportsInlineQueries) {
            return supportInlineQueries(supportsInlineQueries);
        }

        @Override
        @JsonProperty("can_connect_to_business")
        public B canConnectToBusiness(Boolean canConnectToBusiness) {
            return super.canConnectToBusiness(canConnectToBusiness);
        }

        @Override
        @JsonProperty("has_main_web_app")
        public B hasMainWebApp(Boolean hasMainWebApp) {
            return super.hasMainWebApp(hasMainWebApp);
        }

        @Override
        @JsonProperty("has_topics_enabled")
        public B hasTopicsEnabled(Boolean hasTopicsEnabled) {
            return super.hasTopicsEnabled(hasTopicsEnabled);
        }

        @Override
        @JsonProperty("allows_users_to_create_topics")
        public B allowsUsersToCreateTopics(Boolean allowsUsersToCreateTopics) {
            return super.allowsUsersToCreateTopics(allowsUsersToCreateTopics);
        }

        @Override
        @JsonProperty("can_manage_bots")
        public B canManageBots(Boolean canManageBots) {
            return super.canManageBots(canManageBots);
        }

        @Override
        @JsonProperty("supports_guest_queries")
        public B supportsGuestQueries(Boolean supportsGuestQueries) {
            return super.supportsGuestQueries(supportsGuestQueries);
        }

        @Override
        @JsonProperty("supports_join_request_queries")
        public B supportsJoinRequestQueries(Boolean supportsJoinRequestQueries) {
            return super.supportsJoinRequestQueries(supportsJoinRequestQueries);
        }
    }
}