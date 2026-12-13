package org.telegram.telegrambots.abilitybots.api.util;

import com.google.common.base.Strings;
import org.telegram.telegrambots.abilitybots.api.db.DBContext;
import org.telegram.telegrambots.abilitybots.api.objects.Flag;
import org.telegram.telegrambots.abilitybots.api.objects.MessageContext;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.widget.WidgetQuery;

import java.io.Serializable;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.StringJoiner;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.ResourceBundle.Control.FORMAT_PROPERTIES;
import static java.util.ResourceBundle.Control.getNoFallbackControl;
import static java.util.ResourceBundle.getBundle;
import static org.apache.commons.lang3.ObjectUtils.defaultIfNull;
import static org.apache.commons.lang3.StringUtils.isEmpty;

/**
 * Helper and utility methods
 */
public final class AbilityUtils {
  private static final String REPLY_FLOW_CHAT_INSTANCES = "abilitybots.internal.reply-flow.chat-instance-keys";
  private static final String CALLBACK_CHAT_INSTANCE_PREFIX = "callback-chat-instance:";
  private static final ThreadLocal<ReplyFlowKeyContext> REPLY_FLOW_KEY_CONTEXT = new ThreadLocal<>();
  public static User EMPTY_USER = new User(0L, "", false);

  private AbilityUtils() {

  }

  /**
   * @param username any username
   * @return the username with the preceding "@" stripped off
   */
  public static String stripTag(String username) {
    String lowerCase = username.toLowerCase();
    return lowerCase.startsWith("@") ? lowerCase.substring(1) : lowerCase;
  }

  /**
   * Commits to DB.
   *
   * @param db the database to commit on
   * @return a lambda consumer that takes in a {@link MessageContext}, used in post actions for abilities
   */
  public static Consumer<MessageContext> commitTo(DBContext db) {
    return ctx -> db.commit();
  }

  /**
   * Fetches the user who caused the update.
   *
   * @param update a Telegram {@link Update}
   * @return the originating user
   * @throws IllegalStateException if the user could not be found
   */
  public static User getUser(Update update) {
    return defaultIfNull(getUserElseThrow(update), EMPTY_USER);
  }

  private static User getUserElseThrow(Update update) {
    if (Flag.MESSAGE.test(update)) {
      return update.getMessage().getFrom();
    } else if (Flag.CALLBACK_QUERY.test(update)) {
      return update.getCallbackQuery().getFrom();
    } else if (Flag.WIDGET_QUERY.test(update)) {
      return update.getWidgetQuery().getFrom();
    } else if (Flag.SHARED_WIDGET_QUERY.test(update)) {
      return update.getSharedWidgetQuery().getFrom();
    } else if (Flag.INLINE_QUERY.test(update)) {
      return update.getInlineQuery().getFrom();
    } else if (Flag.CHANNEL_POST.test(update)) {
      return update.getChannelPost().getFrom();
    } else if (Flag.EDITED_CHANNEL_POST.test(update)) {
      return update.getEditedChannelPost().getFrom();
    } else if (Flag.EDITED_MESSAGE.test(update)) {
      return update.getEditedMessage().getFrom();
    } else if (Flag.CHOSEN_INLINE_QUERY.test(update)) {
      return update.getChosenInlineQuery().getFrom();
    } else if (Flag.SHIPPING_QUERY.test(update)) {
      return update.getShippingQuery().getFrom();
    } else if (Flag.PRECHECKOUT_QUERY.test(update)) {
      return update.getPreCheckoutQuery().getFrom();
    } else if (Flag.POLL_ANSWER.test(update)) {
      return update.getPollAnswer().getUser();
    } else if (Flag.MY_CHAT_MEMBER.test(update)) {
      return update.getMyChatMember().getFrom();
    } else if (Flag.CHAT_MEMBER.test(update)) {
      return update.getChatMember().getFrom();
    } else if (Flag.CHAT_JOIN_REQUEST.test(update)) {
      return update.getChatJoinRequest().getUser();
    } else if (Flag.HAS_BUSINESS_CONNECTION.test(update)) {
      return update.getBusinessConnection().getUser();
    } else if (Flag.HAS_BUSINESS_MESSAGE.test(update)) {
      return update.getBusinessMessage().getFrom();
    } else if (Flag.HAS_EDITED_BUSINESS_MESSAGE.test(update)) {
      return update.getEditedBuinessMessage().getFrom();
    } else if (Flag.HAS_DELETED_BUSINESS_MESSAGE.test(update)) {
      return EMPTY_USER;
    } else if (Flag.HAS_PAID_MEDIA_PURCHASED.test(update)) {
      return update.getPaidMediaPurchased().getUser();
    } else if (Flag.HAS_MANAGED_BOT.test(update)) {
      return update.getManagedBot().getUser();
    } else if (Flag.HAS_SUBSCRIPTION.test(update)) {
      return update.getSubscription().getUser();
    } else if (Flag.MESSAGE_REACTION.test(update)) {
      return update.getMessageReaction().getUser();
    } else if (Flag.CHAT_BOOST.test(update)) {
      return defaultIfNull(update.getChatBoost().getBoost().getSource().getUser(), EMPTY_USER);
    } else if (Flag.REMOVED_CHAT_BOOST.test(update)) {
      return defaultIfNull(update.getRemovedChatBoost().getSource().getUser(), EMPTY_USER);
    } else if (Flag.GUEST_MESSAGE.test(update)) {
      return update.getGuestMessage().getFrom();
    } else if (Flag.POLL.test(update) || Flag.MESSAGE_REACTION_COUNT.test(update)
            || Flag.STOPPED_MESSAGE_GENERATION.test(update)) {
      return EMPTY_USER;
    } else {
      throw new IllegalStateException("Could not retrieve originating user from update");
    }
  }

  /**
   * A "best-effort" boolean stating whether the update is a group message or not.
   *
   * @param update a Telegram {@link Update}
   * @return whether the update is linked to a group
   */
  public static boolean isGroupUpdate(Update update) {
    if (Flag.MESSAGE.test(update)) {
      return update.getMessage().isGroupMessage();
    } else if (Flag.WIDGET_QUERY.test(update)) {
      String chatType = widgetChatType(update.getWidgetQuery());
      return "group".equals(chatType);
    } else if (Flag.CALLBACK_QUERY.test(update)) {
      return "group".equals(callbackQueryChatType(update));
    } else if (Flag.CHANNEL_POST.test(update)) {
      return update.getChannelPost().isGroupMessage();
    } else if (Flag.EDITED_CHANNEL_POST.test(update)) {
      return update.getEditedChannelPost().isGroupMessage();
    } else if (Flag.EDITED_MESSAGE.test(update)) {
      return update.getEditedMessage().isGroupMessage();
    } else if (Flag.GUEST_MESSAGE.test(update)) {
      return update.getGuestMessage().isGroupMessage();
    } else {
      return false;
    }
  }

  /**
   * A "best-effort" boolean stating whether the update is a super-group message or not.
   *
   * @param update a Telegram {@link Update}
   * @return whether the update is linked to a group
   */
  public static boolean isSuperGroupUpdate(Update update) {
    if (Flag.MESSAGE.test(update)) {
      return update.getMessage().isSuperGroupMessage();
    } else if (Flag.WIDGET_QUERY.test(update)) {
      String chatType = widgetChatType(update.getWidgetQuery());
      return "supergroup".equals(chatType);
    } else if (Flag.CALLBACK_QUERY.test(update)) {
      return "supergroup".equals(callbackQueryChatType(update));
    } else if (Flag.CHANNEL_POST.test(update)) {
      return update.getChannelPost().isSuperGroupMessage();
    } else if (Flag.EDITED_CHANNEL_POST.test(update)) {
      return update.getEditedChannelPost().isSuperGroupMessage();
    } else if (Flag.EDITED_MESSAGE.test(update)) {
      return update.getEditedMessage().isSuperGroupMessage();
    } else if (Flag.GUEST_MESSAGE.test(update)) {
      return update.getGuestMessage().isSuperGroupMessage();
    } else {
      return false;
    }
  }

  /**
   * Fetches the direct chat ID of the specified update.
   *
   * @param update a Telegram {@link Update}
   * @return the originating chat ID
   * @throws IllegalStateException if the chat ID could not be found
   */
  public static Long getChatId(Update update) {
    if (Flag.MESSAGE.test(update)) {
      return update.getMessage().getChatId();
    } else if (Flag.WIDGET_QUERY.test(update)) {
      return update.getWidgetQuery().getChat() != null ? update.getWidgetQuery().getChat().getId() : null;
    } else if (Flag.SHARED_WIDGET_QUERY.test(update)) {
      return null;
    } else if (Flag.CALLBACK_QUERY.test(update)) {
      return update.getCallbackQuery().getMessage() != null
              ? update.getCallbackQuery().getMessage().getChatId() : null;
    } else if (Flag.INLINE_QUERY.test(update)) {
      return update.getInlineQuery().getFrom().getId();
    } else if (Flag.CHANNEL_POST.test(update)) {
      return update.getChannelPost().getChatId();
    } else if (Flag.EDITED_CHANNEL_POST.test(update)) {
      return update.getEditedChannelPost().getChatId();
    } else if (Flag.EDITED_MESSAGE.test(update)) {
      return update.getEditedMessage().getChatId();
    } else if (Flag.GUEST_MESSAGE.test(update)) {
      return update.getGuestMessage().getChatId();
    } else if (Flag.CHOSEN_INLINE_QUERY.test(update)) {
      return update.getChosenInlineQuery().getFrom().getId();
    } else if (Flag.SHIPPING_QUERY.test(update)) {
      return update.getShippingQuery().getFrom().getId();
    } else if (Flag.PRECHECKOUT_QUERY.test(update)) {
      return update.getPreCheckoutQuery().getFrom().getId();
    } else if (Flag.POLL_ANSWER.test(update)) {
      return update.getPollAnswer().getUser().getId();
    } else if (Flag.POLL.test(update)) {
      return EMPTY_USER.getId();
    } else if (Flag.MY_CHAT_MEMBER.test(update)) {
      return update.getMyChatMember().getChat().getId();
    } else if (Flag.CHAT_MEMBER.test(update)) {
      return update.getChatMember().getChat().getId();
    } else if (Flag.CHAT_JOIN_REQUEST.test(update)) {
      return update.getChatJoinRequest().getChat().getId();
    } else if (Flag.HAS_BUSINESS_CONNECTION.test(update)) {
      return update.getBusinessConnection().getUser().getId();
    } else if (Flag.HAS_BUSINESS_MESSAGE.test(update)) {
      return update.getBusinessMessage().getFrom().getId();
    } else if (Flag.HAS_EDITED_BUSINESS_MESSAGE.test(update)) {
      return update.getEditedBuinessMessage().getFrom().getId();
    } else if (Flag.HAS_DELETED_BUSINESS_MESSAGE.test(update)) {
      return EMPTY_USER.getId();
    } else if (Flag.HAS_PAID_MEDIA_PURCHASED.test(update)) {
      return update.getPaidMediaPurchased().getUser().getId();
    } else if (Flag.HAS_MANAGED_BOT.test(update)) {
      return update.getManagedBot().getUser().getId();
    } else if (Flag.HAS_SUBSCRIPTION.test(update)) {
      return update.getSubscription().getUser().getId();
    } else if (Flag.MESSAGE_REACTION.test(update)) {
      return update.getMessageReaction().getChat().getId();
    } else if (Flag.MESSAGE_REACTION_COUNT.test(update)) {
      return update.getMessageReactionCount().getChat().getId();
    } else if (Flag.CHAT_BOOST.test(update)) {
      return update.getChatBoost().getChat().getId();
    } else if (Flag.REMOVED_CHAT_BOOST.test(update)) {
      return update.getRemovedChatBoost().getChat().getId();
    } else if (Flag.STOPPED_MESSAGE_GENERATION.test(update)) {
      return update.getStoppedMessageGeneration().getChat().getId();
    } else {
      throw new IllegalStateException("Could not retrieve originating chat ID from update");
    }
  }

  /**
   * Returns a stable identity for reply-flow state without treating a widget sender as its chat.
   * Inline widget queries use their chat instance when Telegram does not include a chat object;
   * forwarded shared-widget queries have no originating chat identity.
   */
  public static Serializable getReplyFlowKey(Update update) {
    if (Flag.CALLBACK_QUERY.test(update)) {
      Long chatId = getChatId(update);
      if (chatId != null) {
        return chatId;
      }
      String chatInstance = update.getCallbackQuery().getChatInstance();
      return chatInstance == null || chatInstance.isEmpty()
              ? null : "callback-chat-instance:" + chatInstance;
    }
    if (Flag.WIDGET_QUERY.test(update)) {
      WidgetQuery query = update.getWidgetQuery();
      Chat chat = query.getChat();
      if (chat != null && chat.getId() != null) {
        return chat.getId();
      }
      return query.getChatInstance() == null || query.getChatInstance().isEmpty()
              ? null : "widget-chat-instance:" + query.getChatInstance();
    }
    if (Flag.SHARED_WIDGET_QUERY.test(update)) {
      return null;
    }
    return getChatId(update);
  }

  /**
   * Resolves callback message and inline identities to a shared reply-flow key when both are observed.
   * An inline-only first encounter cannot be mapped to a chat ID until an accessible callback is seen.
   */
  public static Serializable getReplyFlowKey(Update update, DBContext db, Map<Serializable, Integer> flowStates) {
    return getReplyFlowKey(update, db, flowStates, null, null);
  }

  /**
   * Resolves callback message and inline identities for a reply flow. The optional resolver is called only when
   * Telegram supplies an inline-only callback and the chat cannot be resolved from a previously observed callback.
   * Implementations must return a chat ID only when they can securely correlate that callback to the chat.
   */
  public static Serializable getReplyFlowKey(Update update, DBContext db, Map<Serializable, Integer> flowStates,
                                             Integer expectedStateId, Function<Update, Long> callbackQueryChatIdResolver) {
    ReplyFlowKeyContext context = REPLY_FLOW_KEY_CONTEXT.get();
    if (Flag.CALLBACK_QUERY.test(update) && context != null && context.update == update && context.key != null) {
      return context.key;
    }
    Serializable key = getReplyFlowKey(update);
    if (!Flag.CALLBACK_QUERY.test(update)) {
      return key;
    }
    if (context != null && context.update == update && context.candidateKey != null && expectedStateId == null) {
      return context.candidateKey;
    }

    String chatInstance = update.getCallbackQuery().getChatInstance();
    if (chatInstance == null || chatInstance.isEmpty()) {
      if (expectedStateId != null && key != null && Objects.equals(flowStates.get(key), expectedStateId)) {
        setReplyFlowKeyCandidate(update, key);
      }
      return key;
    }

    String instanceKey = CALLBACK_CHAT_INSTANCE_PREFIX + chatInstance;
    Map<String, Long> chatIdsByInstance = db.getMap(REPLY_FLOW_CHAT_INSTANCES);
    if (context != null && context.update == update) {
      context.chatIdsByInstance = chatIdsByInstance;
    }
    cleanupReplyFlowChatInstanceKeys(chatIdsByInstance, flowStates);

    Long chatId = getChatId(update);
    boolean messageBackedCallback = chatId != null;
    boolean trustedCallbackCorrelation = false;
    if (chatId == null && callbackQueryChatIdResolver != null && context != null && context.update == update) {
      chatId = context.resolvedChatIds.get(callbackQueryChatIdResolver);
      trustedCallbackCorrelation = chatId != null;
    }
    if (chatId == null) {
      chatId = chatIdsByInstance.get(instanceKey);
    }
    if (chatId == null && callbackQueryChatIdResolver != null) {
      chatId = callbackQueryChatIdResolver.apply(update);
      trustedCallbackCorrelation = chatId != null;
      if (chatId != null && context != null && context.update == update) {
        context.resolvedChatIds.put(callbackQueryChatIdResolver, chatId);
      }
    }
    if (chatId == null) {
      return instanceKey;
    }

    Integer inlineState = flowStates.get(instanceKey);
    Integer chatState = flowStates.get(chatId);
    boolean matchedResolvedState = expectedStateId != null
            && (Objects.equals(inlineState, expectedStateId) || Objects.equals(chatState, expectedStateId));
    if ((trustedCallbackCorrelation && matchedResolvedState)
            || (messageBackedCallback && (inlineState != null || chatState != null))) {
      chatIdsByInstance.put(instanceKey, chatId);
    }
    if (expectedStateId != null) {
      if (messageBackedCallback && chatState != null) {
        key = chatId;
      } else if (Objects.equals(inlineState, expectedStateId) && !Objects.equals(chatState, expectedStateId)) {
        key = instanceKey;
      } else if (Objects.equals(chatState, expectedStateId)) {
        key = chatId;
      } else {
        key = null;
      }
      if (key != null && Objects.equals(flowStates.get(key), expectedStateId)) {
        setReplyFlowKeyCandidate(update, key);
        return key;
      }
      if (key != null) {
        return key;
      }
    }
    if (messageBackedCallback) {
      key = chatState != null ? chatId : inlineState != null ? instanceKey : chatId;
    } else {
      key = inlineState != null ? instanceKey : chatId;
    }
    if (expectedStateId != null && Objects.equals(flowStates.get(key), expectedStateId)) {
      setReplyFlowKeyCandidate(update, key);
    }
    return key;
  }

  /**
   * Pins the selected callback identity for the duration of a reply dispatch so state changes by one
   * reply cannot make later replies in the same dispatch switch to a different flow key.
   */
  public static ReplyFlowKeyScope pinReplyFlowKey(Update update, DBContext db,
                                                   Map<Serializable, Integer> flowStates) {
    ReplyFlowKeyContext previous = REPLY_FLOW_KEY_CONTEXT.get();
    ReplyFlowKeyContext context = new ReplyFlowKeyContext(update);
    REPLY_FLOW_KEY_CONTEXT.set(context);
    try {
      Serializable key = getReplyFlowKey(update, db, flowStates);
      if (key != null && flowStates.containsKey(key)) {
        context.key = key;
      }
    } catch (RuntimeException exception) {
      if (previous == null) {
        REPLY_FLOW_KEY_CONTEXT.remove();
      } else {
        REPLY_FLOW_KEY_CONTEXT.set(previous);
      }
      throw exception;
    }
    return new ReplyFlowKeyScope(previous);
  }

  public static boolean hasReplyFlowKeyScope(Update update) {
    ReplyFlowKeyContext context = REPLY_FLOW_KEY_CONTEXT.get();
    return context != null && context.update == update;
  }

  public static ReplyFlowKeySnapshot snapshotReplyFlowKey(Update update) {
    ReplyFlowKeyContext context = REPLY_FLOW_KEY_CONTEXT.get();
    return context != null && context.update == update ? new ReplyFlowKeySnapshot(context) : null;
  }

  public static ReplyFlowKeyScope restoreReplyFlowKey(Update update, ReplyFlowKeySnapshot snapshot) {
    ReplyFlowKeyContext previous = REPLY_FLOW_KEY_CONTEXT.get();
    ReplyFlowKeyContext context = new ReplyFlowKeyContext(update);
    context.key = snapshot.key;
    context.candidateKey = snapshot.candidateKey;
    context.resolvedChatIds.putAll(snapshot.resolvedChatIds);
    context.chatIdsByInstance = snapshot.chatIdsByInstance;
    REPLY_FLOW_KEY_CONTEXT.set(context);
    return new ReplyFlowKeyScope(previous);
  }

  public static void commitReplyFlowKey(Update update) {
    ReplyFlowKeyContext context = REPLY_FLOW_KEY_CONTEXT.get();
    if (context != null && context.update == update && context.key == null) {
      context.key = context.candidateKey;
      context.candidateKey = null;
    }
  }

  public static void discardReplyFlowKeyCandidate(Update update) {
    ReplyFlowKeyContext context = REPLY_FLOW_KEY_CONTEXT.get();
    if (context != null && context.update == update && context.key == null) {
      context.candidateKey = null;
    }
  }

  public static void migrateReplyFlowKeyToMessageChat(Update update, DBContext db,
                                                       Map<Serializable, Integer> flowStates) {
    if (!Flag.CALLBACK_QUERY.test(update)) {
      return;
    }
    Long chatId = getChatId(update);
    if (chatId == null) {
      return;
    }
    ReplyFlowKeyContext context = REPLY_FLOW_KEY_CONTEXT.get();
    Serializable currentKey = context != null && context.update == update
            ? context.key != null ? context.key : context.candidateKey
            : null;
    if (currentKey == null) {
      currentKey = getReplyFlowKey(update);
      String chatInstance = update.getCallbackQuery().getChatInstance();
      if (currentKey instanceof Long && chatInstance != null && !chatInstance.isEmpty()) {
        String instanceKey = CALLBACK_CHAT_INSTANCE_PREFIX + chatInstance;
        if (flowStates.containsKey(instanceKey) && !flowStates.containsKey(chatId)) {
          currentKey = instanceKey;
        }
      }
    }
    if (!(currentKey instanceof String instanceKey)
            || !instanceKey.startsWith(CALLBACK_CHAT_INSTANCE_PREFIX)
            || !flowStates.containsKey(instanceKey)
            || flowStates.containsKey(chatId)) {
      return;
    }
    Integer state = flowStates.remove(instanceKey);
    flowStates.put(chatId, state);
    db.<String, Long>getMap(REPLY_FLOW_CHAT_INSTANCES).put(instanceKey, chatId);
    if (context != null && context.update == update) {
      context.key = chatId;
      context.candidateKey = null;
    }
  }

  public static void pinReplyFlowKey(Update update, Serializable key) {
    ReplyFlowKeyContext context = REPLY_FLOW_KEY_CONTEXT.get();
    if (context != null && context.update == update && key != null) {
      context.key = key;
      context.candidateKey = null;
    }
  }

  public static void commitReplyFlowChatInstanceAssociation(Update update, Serializable key) {
    if (!(key instanceof Long chatId) || !Flag.CALLBACK_QUERY.test(update)) {
      return;
    }
    ReplyFlowKeyContext context = REPLY_FLOW_KEY_CONTEXT.get();
    if (context == null || context.update != update || context.resolvedChatIds.isEmpty()) {
      return;
    }
    String chatInstance = update.getCallbackQuery().getChatInstance();
    if (chatInstance == null || chatInstance.isEmpty()) {
      return;
    }
    context.resolvedChatIds.values().stream()
            .filter(chatId::equals)
            .findAny()
            .ifPresent(unused -> context.chatIdsByInstance.put(CALLBACK_CHAT_INSTANCE_PREFIX + chatInstance, chatId));
  }

  private static void setReplyFlowKeyCandidate(Update update, Serializable key) {
    ReplyFlowKeyContext context = REPLY_FLOW_KEY_CONTEXT.get();
    if (context != null && context.update == update && context.key == null) {
      context.candidateKey = key;
    }
  }

  private static String callbackQueryChatType(Update update) {
    return update.getCallbackQuery().getMessage() instanceof Message
            && update.getCallbackQuery().getMessage().getChat() != null
            ? update.getCallbackQuery().getMessage().getChat().getType() : null;
  }

  private static final class ReplyFlowKeyContext {
    private final Update update;
    private Serializable key;
    private Serializable candidateKey;
    private final Map<Function<Update, Long>, Long> resolvedChatIds = new IdentityHashMap<>();
    private Map<String, Long> chatIdsByInstance;

    private ReplyFlowKeyContext(Update update) {
      this.update = update;
    }
  }

  public static final class ReplyFlowKeySnapshot {
    private final Serializable key;
    private final Serializable candidateKey;
    private final Map<Function<Update, Long>, Long> resolvedChatIds;
    private final Map<String, Long> chatIdsByInstance;

    private ReplyFlowKeySnapshot(ReplyFlowKeyContext context) {
      key = context.key;
      candidateKey = context.candidateKey;
      resolvedChatIds = new IdentityHashMap<>(context.resolvedChatIds);
      chatIdsByInstance = context.chatIdsByInstance;
    }
  }

  public static final class ReplyFlowKeyScope implements AutoCloseable {
    private final ReplyFlowKeyContext previous;

    private ReplyFlowKeyScope(ReplyFlowKeyContext previous) {
      this.previous = previous;
    }

    @Override
    public void close() {
      if (previous == null) {
        REPLY_FLOW_KEY_CONTEXT.remove();
      } else {
        REPLY_FLOW_KEY_CONTEXT.set(previous);
      }
    }
  }

  /**
   * Removes callback identity associations that no longer have an active reply-flow state.
   */
  public static void cleanupReplyFlowChatInstanceKeys(DBContext db, Map<Serializable, Integer> flowStates) {
    cleanupReplyFlowChatInstanceKeys(db.getMap(REPLY_FLOW_CHAT_INSTANCES), flowStates);
  }

  private static void cleanupReplyFlowChatInstanceKeys(Map<String, Long> chatIdsByInstance,
                                                        Map<Serializable, Integer> flowStates) {
    chatIdsByInstance.entrySet().removeIf(entry -> {
      String instanceKey = entry.getKey();
      Long chatId = entry.getValue();
      return instanceKey != null && instanceKey.startsWith(CALLBACK_CHAT_INSTANCE_PREFIX)
              && !flowStates.containsKey(instanceKey) && !flowStates.containsKey(chatId);
    });
  }

  /**
   * Returns whether a widget query is known to originate in a private chat, or {@code null}
   * when its locality cannot be determined.
   */
  public static Boolean isWidgetQueryFromUserChat(Update update) {
    if (!Flag.WIDGET_QUERY.test(update)) {
      return null;
    }
    String chatType = widgetChatType(update.getWidgetQuery());
    if ("private".equals(chatType)) {
      return true;
    }
    if ("sender".equals(chatType)) {
      return true;
    }
    if ("group".equals(chatType) || "supergroup".equals(chatType)) {
      return false;
    }
    return null;
  }

  private static String widgetChatType(WidgetQuery query) {
    return query.getChat() != null ? query.getChat().getType() : query.getChatType();
  }

  /**
   * @param update a Telegram {@link Update}
   * @return <tt>true</tt> if the update contains contains a private user message
   */
  public static boolean isUserMessage(Update update) {
    if (Flag.MESSAGE.test(update)) {
      return update.getMessage().isUserMessage();
    } else if (Flag.WIDGET_QUERY.test(update)) {
      return Boolean.TRUE.equals(isWidgetQueryFromUserChat(update));
    } else if (Flag.CALLBACK_QUERY.test(update)) {
      return update.getCallbackQuery().getMessage() != null
              && update.getCallbackQuery().getMessage().isUserMessage();
    } else if (Flag.CHANNEL_POST.test(update)) {
      return update.getChannelPost().isUserMessage();
    } else if (Flag.EDITED_CHANNEL_POST.test(update)) {
      return update.getEditedChannelPost().isUserMessage();
    } else if (Flag.EDITED_MESSAGE.test(update)) {
      return update.getEditedMessage().isUserMessage();
    } else if (Flag.SHARED_WIDGET_QUERY.test(update)) {
      return false;
    } else {
      return true;
    }
  }

  /**
   * @param username the username to add the tag to
   * @return the username prefixed with the "@" tag.
   */
  public static String addTag(String username) {
    return "@" + username;
  }

  /**
   * @param msg the message to be replied to
   * @return a predicate that asserts that the update is a reply to the specified message.
   */
  public static Predicate<Update> isReplyTo(String msg) {
    return update -> update.getMessage().getReplyToMessage().getText().equals(msg);
  }

  public static String getLocalizedMessage(String messageCode, Locale locale, Object... arguments) {
    ResourceBundle bundle;
    if (locale == null) {
      bundle = getBundle("messages", Locale.ROOT);
    } else {
      try {
        bundle = getBundle(
            "messages",
            locale,
            getNoFallbackControl(FORMAT_PROPERTIES));
      } catch (MissingResourceException e) {
        bundle = getBundle("messages", Locale.ROOT);
      }
    }
    String message = bundle.getString(messageCode);
    return MessageFormat.format(message, arguments);
  }

  public static String getLocalizedMessage(String messageCode, String languageCode, Object... arguments) {
    Locale locale = Strings.isNullOrEmpty(languageCode) ? null : Locale.forLanguageTag(languageCode);
    return getLocalizedMessage(messageCode, locale, arguments);
  }

  /**
   * The short name is one of the following:
   * <ol>
   * <li>First name</li>
   * <li>Last name</li>
   * <li>Username</li>
   * </ol>
   * The method will try to return the first valid name in the specified order.
   *
   * @return the short name of the user
   */
  public static String shortName(User user) {
    if (!isEmpty(user.getFirstName()))
      return user.getFirstName();

    if (!isEmpty(user.getLastName()))
      return user.getLastName();

    return user.getUserName();
  }

  /**
   * The full name is identified as the concatenation of the first and last name, separated by a space.
   * This method can return an empty name if both first and last name are empty.
   *
   * @param user User to use
   * @return the full name of the user
   */
  public static String fullName(User user) {
    StringJoiner name = new StringJoiner(" ");

    if (!isEmpty(user.getFirstName()))
      name.add(user.getFirstName());
    if (!isEmpty(user.getLastName()))
      name.add(user.getLastName());

    return name.toString();
  }

  public static String escape(String username) {
    return username.replace("_", "\\_");
  }
  
  /**
   * Checks if the passed string is a valid bot command according to the requirements of Telegram Bot API:
   *    "A command must always start with the '/' symbol and may not be longer than 32 characters.
   *    Commands can use latin letters, numbers and underscores."
   *    (https://core.telegram.org/bots#commands)
   *
   * @param command String representation of a command to be checked for validity
   * @return whether the command is valid
   */
  public static boolean isValidCommand(String command){
    if (command == null || command.length() > 32) return false;
    return command.matches("/[A-Za-z_0-9]+");
  }

  /**
   * Checks if the passed String is a valid command name. Command name is text of a command without leading '/'
   *
   * @param commandName the command name to be checked for validity
   * @return whether the command name is valid
   */
  public static boolean isValidCommandName(String commandName){
    if (commandName == null || commandName.length() > 31) return false;
    return commandName.matches("[A-Za-z_0-9]+");
  }

  /**
   * Extracts the Message from the Update regardless of the type (Message, ChannelPost, etc).
   * @param update Telegram {@link Update}
   * @return Message object or null if not found
   */
  public static Message getMessage(Update update){
    if (Flag.MESSAGE.test(update)) {
      return update.getMessage();
    } else if (Flag.EDITED_MESSAGE.test(update)) {
      return update.getEditedMessage();
    } else if (Flag.CHANNEL_POST.test(update)){
      return update.getChannelPost();
    } else if (Flag.EDITED_CHANNEL_POST.test(update)) {
      return update.getEditedChannelPost();
    } else if (Flag.GUEST_MESSAGE.test(update)) {
      return update.getGuestMessage();
    }
    return null;
  }
}
