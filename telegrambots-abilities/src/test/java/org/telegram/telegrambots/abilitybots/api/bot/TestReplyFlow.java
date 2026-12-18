package org.telegram.telegrambots.abilitybots.api.bot;

import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.abilitybots.api.db.DBContext;
import org.telegram.telegrambots.abilitybots.api.objects.Ability;
import org.telegram.telegrambots.abilitybots.api.objects.Flag;
import org.telegram.telegrambots.abilitybots.api.objects.Locality;
import org.telegram.telegrambots.abilitybots.api.objects.Privacy;
import org.telegram.telegrambots.abilitybots.api.objects.Reply;
import org.telegram.telegrambots.abilitybots.api.objects.ReplyFlow;
import org.telegram.telegrambots.abilitybots.api.sender.SilentSender;
import org.telegram.telegrambots.abilitybots.api.db.MapDBContext;
import org.telegram.telegrambots.abilitybots.api.util.AbilityUtils;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMember;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberAdministrator;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChatAdministrators;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;
import org.telegram.telegrambots.meta.api.objects.message.InaccessibleMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.polls.Poll;
import org.telegram.telegrambots.meta.api.objects.widget.SharedWidgetQuery;
import org.telegram.telegrambots.meta.api.objects.widget.WidgetQuery;
import org.telegram.telegrambots.meta.api.objects.widget.WidgetQueryTypeData;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.google.common.collect.Lists.newArrayList;
import static com.google.common.collect.Sets.newHashSet;
import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.telegram.telegrambots.abilitybots.api.util.AbilityUtils.getChatId;

public class TestReplyFlow {
  private static final int INITIAL_STATE = 1;
  private static final int INTERIM_STATE = 2;
  private static final String CALLBACK_CHAT_INSTANCE_MAP = "abilitybots.internal.reply-flow.chat-instance-keys";
  private DBContext db;
  private ReplyFlowBot bot;

  private TelegramClient telegramClient;
  private SilentSender silent;

  @BeforeEach
  void setUp() {

    telegramClient = mock(TelegramClient.class);
    silent = mock(SilentSender.class);
    db = MapDBContext.offlineInstance("db");
    bot = new ReplyFlowBot(telegramClient, EMPTY, db);
    bot.onRegister();

    bot.silent = silent;
  }

  @AfterEach
  void tearDown() throws IOException {
    db.clear();
    db.close();
  }

  @Test
  void doesNotStartStatefulFlowForSharedWidgetQueryWithoutKey() {
    Update update = new Update();
    update.setSharedWidgetQuery(SharedWidgetQuery.builder()
        .id("query")
        .from(User.builder().id(1L).firstName("A").isBot(false).build())
        .type(WidgetQueryTypeData.builder().build())
        .data("data")
        .widgetId("widget")
        .build());
    AtomicBoolean started = new AtomicBoolean();
    ReplyFlow flow = ReplyFlow.builder(db, 100)
        .action((unused, ignored) -> started.set(true))
        .next(Reply.of((unused, ignored) -> {}, updateValue -> true))
        .build();

    flow.actOn(bot, update);

    assertFalse(started.get());
    assertTrue(db.<java.io.Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).isEmpty());
  }

  @Test
  void sharedWidgetQueryIsNotConsumedByUnkeyedStatefulFlow() {
    Update update = new Update();
    update.setSharedWidgetQuery(SharedWidgetQuery.builder()
        .id("query")
        .from(User.builder().id(1L).firstName("A").isBot(false).build())
        .type(WidgetQueryTypeData.builder().build())
        .data("data")
        .widgetId("widget")
        .build());

    assertTrue(bot.filterReply(update));
  }

  @Test
  void keyedInlineWidgetFlowsTransitionAndRemainIsolatedByChatInstance() {
    AtomicInteger starts = new AtomicInteger();
    AtomicInteger completions = new AtomicInteger();
    Reply completion = Reply.of((unused, update) -> completions.incrementAndGet(),
        update -> Flag.WIDGET_QUERY.test(update) && "continue".equals(update.getWidgetQuery().getData()));
    ReplyFlow flow = ReplyFlow.builder(db, 101)
        .action((unused, update) -> starts.incrementAndGet())
        .onlyIf(Flag.WIDGET_QUERY::test)
        .next(completion)
        .build();
    Update first = inlineWidgetQuery("instance-1", "start");
    Update second = inlineWidgetQuery("instance-2", "start");
    Serializable firstKey = AbilityUtils.getReplyFlowKey(first);
    Serializable secondKey = AbilityUtils.getReplyFlowKey(second);

    assertTrue(flow.isOkFor(first));
    flow.actOn(bot, first);
    flow.actOn(bot, second);
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertEquals(2, starts.get());
    assertEquals(101, states.get(firstKey));
    assertEquals(101, states.get(secondKey));

    Reply statefulCompletion = flow.nextReplies().iterator().next();
    Update continueFirst = inlineWidgetQuery("instance-1", "continue");
    assertTrue(statefulCompletion.isOkFor(continueFirst));
    statefulCompletion.actOn(bot, continueFirst);
    assertEquals(1, completions.get());
    assertFalse(states.containsKey(firstKey));
    assertEquals(101, states.get(secondKey));

    Update continueSecond = inlineWidgetQuery("instance-2", "continue");
    assertTrue(statefulCompletion.isOkFor(continueSecond));
    statefulCompletion.actOn(bot, continueSecond);
    assertEquals(2, completions.get());
    assertFalse(states.containsKey(secondKey));
  }

  @Test
  void inlineCallbackFlowsTransitionAndRemainIsolatedByChatInstance() {
    AtomicInteger starts = new AtomicInteger();
    AtomicInteger completions = new AtomicInteger();
    Reply completion = Reply.of((unused, update) -> completions.incrementAndGet(),
        update -> Flag.CALLBACK_QUERY.test(update) && "continue".equals(update.getCallbackQuery().getData()));
    ReplyFlow flow = ReplyFlow.builder(db, 102)
        .action((unused, update) -> starts.incrementAndGet())
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .next(completion)
        .build();
    Update first = inlineCallbackQuery("callback-instance-1", "start");
    Update second = inlineCallbackQuery("callback-instance-2", "start");
    Serializable firstKey = AbilityUtils.getReplyFlowKey(first);
    Serializable secondKey = AbilityUtils.getReplyFlowKey(second);

    assertEquals("callback-chat-instance:callback-instance-1", firstKey);
    assertFalse(firstKey.equals(secondKey));
    assertFalse(firstKey.equals(AbilityUtils.getReplyFlowKey(inlineWidgetQuery("callback-instance-1", "start"))));
    flow.actOn(bot, first);
    flow.actOn(bot, second);
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertEquals(2, starts.get());
    assertEquals(102, states.get(firstKey));
    assertEquals(102, states.get(secondKey));

    Reply statefulCompletion = flow.nextReplies().iterator().next();
    Update continueFirst = inlineCallbackQuery("callback-instance-1", "continue");
    assertTrue(statefulCompletion.isOkFor(continueFirst));
    statefulCompletion.actOn(bot, continueFirst);
    assertEquals(1, completions.get());
    assertFalse(states.containsKey(firstKey));
    assertEquals(102, states.get(secondKey));
  }

  @Test
  void accessibleCallbacksContinueThroughInlineCallbacksWithoutMixingChats() {
    AtomicInteger starts = new AtomicInteger();
    AtomicInteger completions = new AtomicInteger();
    Reply completion = Reply.of((unused, update) -> completions.incrementAndGet(),
        update -> Flag.CALLBACK_QUERY.test(update) && "continue".equals(update.getCallbackQuery().getData()));
    ReplyFlow flow = ReplyFlow.builder(db, 103)
        .action((unused, update) -> starts.incrementAndGet())
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .next(completion)
        .build();
    Update first = accessibleCallbackQuery(1001L, "accessible-instance-1", "start");
    Update second = accessibleCallbackQuery(1002L, "accessible-instance-2", "start");

    flow.actOn(bot, first);
    flow.actOn(bot, second);

    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertEquals(2, starts.get());
    assertEquals(103, states.get(1001L));
    assertEquals(103, states.get(1002L));

    Reply statefulCompletion = flow.nextReplies().iterator().next();
    Update continueFirst = inlineCallbackQuery("accessible-instance-1", "continue");
    assertTrue(statefulCompletion.isOkFor(continueFirst));
    statefulCompletion.actOn(bot, continueFirst);
    assertEquals(1, completions.get());
    assertFalse(states.containsKey(1001L));
    assertEquals(103, states.get(1002L));
    assertFalse(db.<String, Long>getMap(CALLBACK_CHAT_INSTANCE_MAP)
        .containsKey("callback-chat-instance:accessible-instance-1"));

    Update continueSecond = inlineCallbackQuery("accessible-instance-2", "continue");
    assertTrue(statefulCompletion.isOkFor(continueSecond));
    statefulCompletion.actOn(bot, continueSecond);
    assertEquals(2, completions.get());
    assertFalse(states.containsKey(1002L));
    assertFalse(db.<String, Long>getMap(CALLBACK_CHAT_INSTANCE_MAP)
        .containsKey("callback-chat-instance:accessible-instance-2"));
  }

  @Test
  void inlineStateMigratesWhenAnAccessibleCallbackRevealsItsChatId() {
    AtomicInteger completions = new AtomicInteger();
    Reply completion = Reply.of((unused, update) -> completions.incrementAndGet(),
        update -> Flag.CALLBACK_QUERY.test(update) && "continue".equals(update.getCallbackQuery().getData()));
    ReplyFlow flow = ReplyFlow.builder(db, 104)
        .action((unused, update) -> {})
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .next(completion)
        .build();
    Update inlineStart = inlineCallbackQuery("shared-instance", "start");
    flow.actOn(bot, inlineStart);

    String inlineKey = AbilityUtils.getReplyFlowKey(inlineStart).toString();
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertEquals(104, states.get(inlineKey));

    Reply statefulCompletion = flow.nextReplies().iterator().next();
    Update accessibleContinue = accessibleCallbackQuery(2001L, "shared-instance", "continue");
    assertTrue(statefulCompletion.isOkFor(accessibleContinue));
    statefulCompletion.actOn(bot, accessibleContinue);

    assertEquals(1, completions.get());
    assertFalse(states.containsKey(inlineKey));
    assertFalse(states.containsKey(2001L));
  }

  @Test
  void inlineStateIsPreservedWhenAccessibleCallbackChatAlreadyHasAState() {
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    String inlineKey = AbilityUtils.getReplyFlowKey(inlineCallbackQuery("collision-instance", "start")).toString();
    states.put(2002L, 201);
    states.put(inlineKey, 202);

    Serializable accessibleKey = AbilityUtils.getReplyFlowKey(
        accessibleCallbackQuery(2002L, "collision-instance", "unrelated"), db, states);

    assertEquals(2002L, accessibleKey);
    assertEquals(201, states.get(2002L));
    assertEquals(202, states.get(inlineKey));
    assertEquals(inlineKey, AbilityUtils.getReplyFlowKey(
        inlineCallbackQuery("collision-instance", "continue"), db, states));

    AtomicInteger completions = new AtomicInteger();
    ReplyFlow inlineFlow = ReplyFlow.builder(db, 202)
        .action((unused, update) -> {})
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .next(Reply.of((unused, update) -> completions.incrementAndGet(), update -> true))
        .build();
    Reply statefulCompletion = inlineFlow.nextReplies().iterator().next();
    Update continueInlineFlow = accessibleCallbackQuery(2002L, "collision-instance", "continue");

    assertFalse(statefulCompletion.isOkFor(continueInlineFlow));
    Update inlineOnlyContinue = inlineCallbackQuery("collision-instance", "continue");
    assertTrue(statefulCompletion.isOkFor(inlineOnlyContinue));
    statefulCompletion.actOn(bot, inlineOnlyContinue);

    assertEquals(1, completions.get());
    assertEquals(201, states.get(2002L));
    assertFalse(states.containsKey(inlineKey));
  }

  @Test
  void accessibleCallbackPrefersChatFlowWithoutConsumingInlineFlow() {
    Update message = new Update();
    message.setMessage(Message.builder().chat(Chat.builder().id(2002L).type("private").build()).text("start").build());
    Update inlineStart = inlineCallbackQuery("collision-instance", "start");

    assertFalse(bot.filterReply(message));
    assertFalse(bot.filterReply(inlineStart));

    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertEquals(201, states.get(2002L), new HashMap<>(states).toString());
    assertEquals(202, states.get("callback-chat-instance:collision-instance"), new HashMap<>(states).toString());

    Update accessibleContinue = accessibleCallbackQuery(2002L, "collision-instance", "continue");
    assertFalse(bot.filterReply(accessibleContinue));
    assertEquals(1, bot.chatFlowCompletions.get());
    assertEquals(0, bot.inlineFlowCompletions.get());
    assertFalse(states.containsKey(2002L));
    assertEquals(202, states.get("callback-chat-instance:collision-instance"), new HashMap<>(states).toString());
  }

  @Test
  void inlineCallbackConsumesOnlyTheInlineFlowWhenChatAndInlineStatesCollide() {
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    String inlineKey = "callback-chat-instance:collision-instance";
    states.put(2002L, 201);
    states.put(inlineKey, 202);
    db.<String, Long>getMap(CALLBACK_CHAT_INSTANCE_MAP).put(inlineKey, 2002L);

    assertFalse(bot.filterReply(inlineCallbackQuery("collision-instance", "continue")));

    assertEquals(0, bot.chatFlowCompletions.get());
    assertEquals(1, bot.inlineFlowCompletions.get());
    assertEquals(201, states.get(2002L));
    assertFalse(states.containsKey(inlineKey));
  }

  @Test
  void inaccessibleCallbackPrefersItsChatStateWhenChatAndInlineStatesCollide() {
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    String inlineKey = "callback-chat-instance:collision-instance";
    states.put(2002L, 201);
    states.put(inlineKey, 202);
    db.<String, Long>getMap(CALLBACK_CHAT_INSTANCE_MAP).put(inlineKey, 2002L);

    assertFalse(bot.filterReply(inaccessibleCallbackQuery(2002L, "collision-instance", "continue")));

    assertEquals(1, bot.chatFlowCompletions.get());
    assertEquals(0, bot.inlineFlowCompletions.get());
    assertEquals(202, states.get(inlineKey));
    assertFalse(states.containsKey(2002L));
  }

  @Test
  void unmatchedAccessibleCallbackDoesNotMigrateInlineState() {
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    String inlineKey = "callback-chat-instance:rejected-instance";
    states.put(inlineKey, 202);

    assertTrue(bot.filterReply(accessibleCallbackQuery(2007L, "rejected-instance", "not-a-reply")));

    assertEquals(202, states.get(inlineKey));
    assertFalse(states.containsKey(2007L));
    assertEquals(2007L, db.<String, Long>getMap(CALLBACK_CHAT_INSTANCE_MAP).get(inlineKey));
  }

  @Test
  void validationFailureDoesNotMigrateInlineState() {
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    String inlineKey = "callback-chat-instance:validation-instance";
    states.put(inlineKey, 306);

    assertFalse(bot.filterReply(accessibleCallbackQuery(2008L, "validation-instance", "validation-rejected")));

    assertEquals(1, bot.callbackValidationFailures.get());
    assertEquals(306, states.get(inlineKey));
    assertFalse(states.containsKey(2008L));
  }

  @Test
  void nestedInlineTransitionKeepsTheStateKeyThatMatchedItsParent() {
    String inlineKey = "callback-chat-instance:nested-collision";
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    states.put(2003L, 201);
    states.put(inlineKey, 202);
    db.<String, Long>getMap(CALLBACK_CHAT_INSTANCE_MAP).put(inlineKey, 2003L);

    ReplyFlow child = ReplyFlow.builder(db, 203)
        .action((unused, update) -> {})
        .onlyIf(update -> Flag.CALLBACK_QUERY.test(update)
            && "continue".equals(update.getCallbackQuery().getData()))
        .next(Reply.of((unused, update) -> {}, update -> true))
        .build();
    ReplyFlow parent = ReplyFlow.builder(db, 202)
        .action((unused, update) -> {})
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .next(child)
        .build();
    Reply nested = parent.nextReplies().iterator().next();
    Update callback = inlineCallbackQuery("nested-collision", "continue");

    try (AbilityUtils.ReplyFlowKeyScope ignored = AbilityUtils.pinReplyFlowKey(callback, db, states)) {
      assertTrue(nested.isOkFor(callback));
      nested.actOn(bot, callback);
    }

    assertEquals(201, states.get(2003L));
    assertEquals(203, states.get(inlineKey));
  }

  @Test
  void callbackRepliesAreCheckedAfterEarlierActionsUpdateState() {
    Update start = new Update();
    start.setMessage(Message.builder().chat(Chat.builder().id(2004L).type("private").build())
        .text("sibling-start").build());
    assertFalse(bot.filterReply(start));

    assertFalse(bot.filterReply(accessibleCallbackQuery(2004L, "sibling-instance", "continue")));

    assertEquals(1, bot.siblingCompletions.get());
    assertFalse(db.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(2004L));
  }

  @Test
  void parentCallbackCanStartAndRunItsChildOnTheSameUpdate() {
    assertFalse(bot.filterReply(accessibleCallbackQuery(2005L, "parent-child", "go")));

    assertEquals(1, bot.parentCallbackActions.get());
    assertEquals(1, bot.childCallbackActions.get());
    assertFalse(db.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(2005L));
  }

  @Test
  void cachedCallbackChatAssociationAvoidsCallingResolver() {
    String instanceKey = "callback-chat-instance:cached-instance";
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    states.put(4001L, 106);
    db.<String, Long>getMap(CALLBACK_CHAT_INSTANCE_MAP).put(instanceKey, 4001L);
    AtomicInteger resolverCalls = new AtomicInteger();

    Serializable resolved = AbilityUtils.getReplyFlowKey(inlineCallbackQuery("cached-instance", "continue"),
        db, states, 106, update -> {
          resolverCalls.incrementAndGet();
          return 4999L;
        });

    assertEquals(4001L, resolved);
    assertEquals(0, resolverCalls.get());
  }

  @Test
  void inaccessibleGroupCallbackDoesNotChangeLegacyAuthorizationLocality() {
    Update groupUpdate = inaccessibleCallbackUpdate("group");
    Update supergroupUpdate = inaccessibleCallbackUpdate("supergroup");
    ChatMember groupAdmin = mock(ChatMember.class);
    when(groupAdmin.getStatus()).thenReturn(ChatMemberAdministrator.STATUS);
    when(groupAdmin.getUser()).thenReturn(User.builder().id(500L).firstName("Admin").isBot(false).build());
    when(silent.execute(any(GetChatAdministrators.class))).thenReturn(Optional.of(newArrayList(groupAdmin)));

    assertFalse(AbilityUtils.isGroupUpdate(groupUpdate));
    assertFalse(AbilityUtils.isSuperGroupUpdate(groupUpdate));
    assertFalse(AbilityUtils.isGroupUpdate(supergroupUpdate));
    assertFalse(AbilityUtils.isSuperGroupUpdate(supergroupUpdate));
    assertEquals(Privacy.PUBLIC, bot.getPrivacy(groupUpdate, 500L));
    Update accessibleGroup = accessibleGroupCallbackUpdate("group");
    assertTrue(AbilityUtils.isGroupUpdate(accessibleGroup));
    assertTrue(AbilityUtils.isSuperGroupUpdate(accessibleGroupCallbackUpdate("supergroup")));
    assertEquals(Privacy.GROUP_ADMIN, bot.getPrivacy(accessibleGroup, 500L));
  }

  private Update inaccessibleCallbackUpdate(String chatType) {
    CallbackQuery query = new CallbackQuery();
    query.setId("query");
    query.setMessage(InaccessibleMessage.builder()
        .chat(Chat.builder().id(-100L).type(chatType).build())
        .messageId(3)
        .date(0)
        .build());
    Update update = new Update();
    update.setCallbackQuery(query);
    return update;
  }

  private Update accessibleGroupCallbackUpdate(String chatType) {
    CallbackQuery query = new CallbackQuery();
    query.setId("query");
    query.setMessage(Message.builder()
        .chat(Chat.builder().id(-100L).type(chatType).build())
        .build());
    Update update = new Update();
    update.setCallbackQuery(query);
    return update;
  }

  @Test
  void replyFlowCleanupDoesNotDeletePreexistingApplicationMapEntries() {
    Map<String, Object> applicationData = db.getMap("reply_flow_chat_instance_keys");
    applicationData.put("customer", 99L);

    Update start = new Update();
    start.setMessage(Message.builder()
        .chat(Chat.builder().id(3003L).type("private").build())
        .text("sibling-start")
        .build());
    bot.filterReply(start);

    assertEquals(99L, applicationData.get("customer"));
  }

  @Test
  void registeredResolverCorrelatesInlineCallbackDuringDispatch() {
    Update start = new Update();
    start.setMessage(Message.builder()
        .chat(Chat.builder().id(3004L).type("private").build())
        .text("resolver-start")
        .build());
    assertFalse(bot.filterReply(start));

    Update continuation = inlineCallbackQuery("registered-resolver-instance", "resolver-continue");
    assertFalse(bot.filterReply(continuation));

    assertEquals(1, bot.resolverFlowCompletions.get());
    assertFalse(db.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(3004L));
  }

  @Test
  void registeredAccessibleCallbackStartAssociatesItsInlineContinuation() {
    assertFalse(bot.filterReply(accessibleCallbackQuery(3005L, "registered-accessible-instance", "accessible-start")));
    assertTrue(db.<String, Long>getMap(CALLBACK_CHAT_INSTANCE_MAP)
        .containsKey("callback-chat-instance:registered-accessible-instance"));

    assertFalse(bot.filterReply(inlineCallbackQuery("registered-accessible-instance", "accessible-continue")));

    assertEquals(1, bot.accessibleStartCompletions.get());
    assertFalse(db.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(3005L));
  }

  @Test
  void mismatchingAccessibleCallbackAssociatesMessageFlowForLaterInlineCallback() {
    ReplyFlow flow = ReplyFlow.builder(db, 107)
        .action((unused, update) -> {})
        .onlyIf(Flag.MESSAGE::test)
        .next(Reply.of((unused, update) -> {}, update -> Flag.CALLBACK_QUERY.test(update)
            && "continue".equals(update.getCallbackQuery().getData())))
        .build();
    Update message = new Update();
    message.setMessage(Message.builder().chat(Chat.builder().id(3001L).type("private").build()).build());
    flow.actOn(bot, message);

    Reply completion = flow.nextReplies().iterator().next();
    assertFalse(completion.isOkFor(accessibleCallbackQuery(3001L, "association-instance", "other")));
    assertTrue(completion.isOkFor(inlineCallbackQuery("association-instance", "continue")));
  }

  @Test
  void parentResolverAssociationIsUsedByNestedFlowTransition() {
    ReplyFlow child = ReplyFlow.builder(db, 109)
        .action((unused, update) -> {})
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .next(Reply.of((unused, update) -> {}, update -> true))
        .build();
    ReplyFlow parent = ReplyFlow.builder(db, 108)
        .action((unused, update) -> {})
        .onlyIf(Flag.MESSAGE::test)
        .callbackQueryChatIdResolver(update -> 3002L)
        .next(child)
        .build();
    Update message = new Update();
    message.setMessage(Message.builder().chat(Chat.builder().id(3002L).type("private").build()).build());
    parent.actOn(bot, message);

    Reply nested = parent.nextReplies().iterator().next();
    Update callback = inlineCallbackQuery("nested-instance", "continue");
    assertTrue(nested.isOkFor(callback));
    nested.actOn(bot, callback);

    assertEquals(109, db.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).get(3002L));
    assertFalse(db.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES)
        .containsKey("callback-chat-instance:nested-instance"));
  }

  @Test
  void childResolverCanCorrelateTheParentStateForNestedFlow() {
    ReplyFlow child = ReplyFlow.builder(db, 110)
        .action((unused, update) -> {})
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .callbackQueryChatIdResolver(update -> 3002L)
        .next(Reply.of((unused, update) -> {}, update -> true))
        .build();
    ReplyFlow parent = ReplyFlow.builder(db, 111)
        .action((unused, update) -> {})
        .onlyIf(Flag.MESSAGE::test)
        .next(child)
        .build();
    Update message = new Update();
    message.setMessage(Message.builder().chat(Chat.builder().id(3002L).type("private").build()).build());
    parent.actOn(bot, message);

    Reply nested = parent.nextReplies().iterator().next();
    Update callback = inlineCallbackQuery("child-resolver-instance", "continue");

    assertTrue(nested.isOkFor(callback));
  }

  @Test
  void oneUseResolverResultIsRetainedThroughoutCallbackDispatch() {
    assertFalse(bot.filterReply(inlineCallbackQuery("one-use-instance", "one-use-start")));

    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertEquals(1, bot.oneUseResolverCalls.get(), new HashMap<>(states).toString());
    assertEquals(308, states.get(3007L), new HashMap<>(states).toString());
    assertFalse(states.containsKey("callback-chat-instance:one-use-instance"));
  }

  @Test
  void directRootFlowRetainsOneUseResolverThroughNormalMessageContinuation() {
    AtomicInteger resolverCalls = new AtomicInteger();
    AtomicInteger completions = new AtomicInteger();
    Reply completion = Reply.of((unused, update) -> completions.incrementAndGet(), Flag.MESSAGE::test);
    ReplyFlow flow = ReplyFlow.builder(db, 320)
        .action((unused, update) -> {})
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .callbackQueryChatIdResolver(update -> resolverCalls.getAndIncrement() == 0 ? 3007L : null)
        .next(completion)
        .build();
    Update callback = inlineCallbackQuery("direct-root-one-use", "start");

    assertTrue(flow.isOkFor(callback));
    flow.actOn(bot, callback);

    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertEquals(1, resolverCalls.get());
    assertEquals(0, pendingSnapshotCount(flow));
    assertEquals(320, states.get(3007L));
    assertFalse(states.containsKey(AbilityUtils.getReplyFlowKey(callback)));

    Update message = new Update();
    message.setMessage(Message.builder()
        .chat(Chat.builder().id(3007L).type("private").build())
        .text("continue")
        .build());
    Reply statefulCompletion = flow.nextReplies().iterator().next();
    assertTrue(statefulCompletion.isOkFor(message));
    statefulCompletion.actOn(bot, message);

    assertEquals(1, completions.get());
    assertFalse(states.containsKey(3007L));
  }

  @Test
  void directNestedReplyRetainsOneUseResolverWhenCompletingParentState() {
    AtomicInteger resolverCalls = new AtomicInteger();
    AtomicInteger completions = new AtomicInteger();
    Reply completion = Reply.of((unused, update) -> completions.incrementAndGet(), Flag.CALLBACK_QUERY::test);
    ReplyFlow parent = ReplyFlow.builder(db, 321)
        .action((unused, update) -> {})
        .onlyIf(Flag.MESSAGE::test)
        .callbackQueryChatIdResolver(update -> resolverCalls.getAndIncrement() == 0 ? 3008L : null)
        .next(completion)
        .build();
    Update start = new Update();
    start.setMessage(Message.builder().chat(Chat.builder().id(3008L).type("private").build()).build());
    parent.actOn(bot, start);

    Reply statefulCompletion = parent.nextReplies().iterator().next();
    Update callback = inlineCallbackQuery("direct-nested-one-use", "continue");
    assertTrue(statefulCompletion.isOkFor(callback));
    statefulCompletion.actOn(bot, callback);

    assertEquals(1, resolverCalls.get());
    assertEquals(0, pendingSnapshotCount(statefulCompletion));
    assertEquals(1, completions.get());
    assertFalse(db.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(3008L));
  }

  @Test
  void directTerminalNestedFlowRetainsOneUseResolverAndClearsParentState() {
    AtomicInteger resolverCalls = new AtomicInteger();
    AtomicInteger terminalActions = new AtomicInteger();
    ReplyFlow terminal = ReplyFlow.builder(db, 323)
        .action((unused, update) -> terminalActions.incrementAndGet())
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .build();
    ReplyFlow parent = ReplyFlow.builder(db, 322)
        .action((unused, update) -> {})
        .onlyIf(Flag.MESSAGE::test)
        .callbackQueryChatIdResolver(update -> resolverCalls.getAndIncrement() == 0 ? 3009L : null)
        .next(terminal)
        .build();
    Update start = new Update();
    start.setMessage(Message.builder().chat(Chat.builder().id(3009L).type("private").build()).build());
    parent.actOn(bot, start);

    Reply statefulTerminal = parent.nextReplies().iterator().next();
    Update callback = inlineCallbackQuery("direct-terminal-one-use", "finish");
    assertTrue(statefulTerminal.isOkFor(callback));
    statefulTerminal.actOn(bot, callback);

    assertEquals(1, resolverCalls.get());
    assertEquals(0, pendingSnapshotCount(statefulTerminal));
    assertEquals(1, terminalActions.get());
    assertFalse(db.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(3009L));
  }

  @Test
  void directSnapshotsAreIsolatedForEqualUpdateObjectsAndInterleavedActions() {
    AtomicInteger resolverCalls = new AtomicInteger();
    ReplyFlow flow = ReplyFlow.builder(db, 324)
        .action((unused, update) -> {})
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .callbackQueryChatIdResolver(update -> resolverCalls.incrementAndGet() == 1 ? 3011L : 3012L)
        .next(Reply.of((unused, update) -> {}, Flag.MESSAGE::test))
        .build();
    Update first = inlineCallbackQuery("equal-update", "start");
    Update second = inlineCallbackQuery("equal-update", "start");

    assertEquals(first, second);
    assertTrue(flow.isOkFor(first));
    assertTrue(flow.isOkFor(second));
    assertEquals(2, pendingSnapshotCount(flow));
    assertNoSnapshotFieldRetainsUpdate(flow);

    flow.actOn(bot, second);
    flow.actOn(bot, first);

    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertEquals(2, resolverCalls.get());
    assertEquals(324, states.get(3011L));
    assertEquals(324, states.get(3012L));
    assertEquals(0, pendingSnapshotCount(flow));
  }

  @Test
  void failedDirectMatchDoesNotRetainAResolutionSnapshot() {
    AtomicInteger resolverCalls = new AtomicInteger();
    ReplyFlow parent = ReplyFlow.builder(db, 325)
        .action((unused, update) -> {})
        .onlyIf(Flag.MESSAGE::test)
        .callbackQueryChatIdResolver(update -> {
          resolverCalls.incrementAndGet();
          return 3013L;
        })
        .next(Reply.of((unused, update) -> {}, update -> Flag.CALLBACK_QUERY.test(update)
            && "continue".equals(update.getCallbackQuery().getData())))
        .build();
    Update start = new Update();
    start.setMessage(Message.builder().chat(Chat.builder().id(3013L).type("private").build()).build());
    parent.actOn(bot, start);

    Reply statefulReply = parent.nextReplies().iterator().next();
    assertFalse(statefulReply.isOkFor(inlineCallbackQuery("failed-match", "wrong-data")));

    assertEquals(1, resolverCalls.get());
    assertEquals(0, pendingSnapshotCount(statefulReply));
  }

  @Test
  void directActionExceptionClearsSnapshotAndRestoresThreadScope() {
    AtomicInteger resolverCalls = new AtomicInteger();
    ReplyFlow flow = ReplyFlow.builder(db, 326)
        .action((unused, update) -> {
          throw new IllegalStateException("expected test failure");
        })
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .callbackQueryChatIdResolver(update -> {
          resolverCalls.incrementAndGet();
          return 3014L;
        })
        .next(Reply.of((unused, update) -> {}, Flag.MESSAGE::test))
        .build();
    Update callback = inlineCallbackQuery("throwing-action", "start");

    assertTrue(flow.isOkFor(callback));
    assertEquals(1, pendingSnapshotCount(flow));
    assertThrows(IllegalStateException.class, () -> flow.actOn(bot, callback));

    assertEquals(1, resolverCalls.get());
    assertEquals(0, pendingSnapshotCount(flow));
    assertFalse(AbilityUtils.hasReplyFlowKeyScope(callback));
  }

  @Test
  void concurrentDirectMatchesKeepResolutionSnapshotsPerUpdate() throws Exception {
    AtomicInteger resolverCalls = new AtomicInteger();
    ReplyFlow flow = ReplyFlow.builder(db, 327)
        .action((unused, update) -> {})
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .callbackQueryChatIdResolver(update -> {
          resolverCalls.incrementAndGet();
          return "first".equals(update.getCallbackQuery().getData()) ? 3015L : 3016L;
        })
        .next(Reply.of((unused, update) -> {}, Flag.MESSAGE::test))
        .build();
    Update first = inlineCallbackQuery("concurrent-first", "first");
    Update second = inlineCallbackQuery("concurrent-second", "second");
    CountDownLatch matched = new CountDownLatch(2);
    CountDownLatch execute = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(2);

    try {
      var firstAction = executor.submit(() -> {
        directMatchAndWait(flow, first, matched, execute);
        return null;
      });
      var secondAction = executor.submit(() -> {
        directMatchAndWait(flow, second, matched, execute);
        return null;
      });
      assertTrue(matched.await(5, TimeUnit.SECONDS));
      execute.countDown();
      firstAction.get(5, TimeUnit.SECONDS);
      secondAction.get(5, TimeUnit.SECONDS);
    } finally {
      executor.shutdownNow();
    }

    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertEquals(2, resolverCalls.get());
    assertEquals(327, states.get(3015L));
    assertEquals(327, states.get(3016L));
    assertEquals(0, pendingSnapshotCount(flow));
  }

  private void directMatchAndWait(ReplyFlow flow, Update update, CountDownLatch matched, CountDownLatch execute)
      throws InterruptedException {
    assertTrue(flow.isOkFor(update));
    matched.countDown();
    if (!execute.await(5, TimeUnit.SECONDS)) {
      throw new IllegalStateException("Timed out waiting to execute matched reply");
    }
    flow.actOn(bot, update);
  }

  private int pendingSnapshotCount(Reply reply) {
    try {
      Field snapshots = Reply.class.getDeclaredField("matchedReplyFlowKeys");
      snapshots.setAccessible(true);
      return ((Map<?, ?>) snapshots.get(reply)).size();
    } catch (ReflectiveOperationException exception) {
      throw new AssertionError(exception);
    }
  }

  private void assertNoSnapshotFieldRetainsUpdate(Reply reply) {
    try {
      Field snapshots = Reply.class.getDeclaredField("matchedReplyFlowKeys");
      snapshots.setAccessible(true);
      Object snapshot = ((Map<?, ?>) snapshots.get(reply)).values().iterator().next();
      for (Field field : snapshot.getClass().getDeclaredFields()) {
        assertFalse(Update.class.isAssignableFrom(field.getType()));
      }
    } catch (ReflectiveOperationException exception) {
      throw new AssertionError(exception);
    }
  }

  @Test
  void messageStateIsNotGuessedForAnUnseenInlineChatInstance() {
    Reply completion = Reply.of((unused, update) -> {},
        update -> Flag.CALLBACK_QUERY.test(update) && "continue".equals(update.getCallbackQuery().getData()));
    ReplyFlow flow = ReplyFlow.builder(db, 105)
        .action((unused, update) -> {})
        .onlyIf(Flag.MESSAGE::test)
        .next(completion)
        .build();
    Update message = new Update();
    message.setMessage(Message.builder()
        .chat(Chat.builder().id(3001L).type("private").build())
        .build());
    flow.actOn(bot, message);

    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    Reply statefulCompletion = flow.nextReplies().iterator().next();
    Update unseenInlineCallback = inlineCallbackQuery("unseen-instance", "continue");

    assertEquals(105, states.get(3001L));
    assertFalse(statefulCompletion.isOkFor(unseenInlineCallback));
    assertEquals(105, states.get(3001L));
  }

  @Test
  void configuredResolverCorrelatesInlineOnlyCallbackWithMessageFlow() {
    AtomicInteger completions = new AtomicInteger();
    Reply completion = Reply.of((unused, update) -> completions.incrementAndGet(),
        update -> Flag.CALLBACK_QUERY.test(update) && "continue".equals(update.getCallbackQuery().getData()));
    ReplyFlow flow = ReplyFlow.builder(db, 106)
        .action((unused, update) -> {})
        .onlyIf(Flag.MESSAGE::test)
        .callbackQueryChatIdResolver(update -> 3001L)
        .next(completion)
        .build();
    Update message = new Update();
    message.setMessage(Message.builder().chat(Chat.builder().id(3001L).type("private").build()).build());
    flow.actOn(bot, message);
    Reply statefulCompletion = flow.nextReplies().iterator().next();
    Update callback = inlineCallbackQuery("resolved-instance", "continue");

    assertTrue(statefulCompletion.isOkFor(callback));
    statefulCompletion.actOn(bot, callback);

    assertEquals(1, completions.get());
    assertFalse(db.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(3001L));
  }

  @Test
  void resolverConfiguredAfterNextReplyStillCorrelatesInlineOnlyCallback() {
    Reply completion = Reply.of((unused, update) -> {}, update -> Flag.CALLBACK_QUERY.test(update));
    ReplyFlow flow = ReplyFlow.builder(db, 309)
        .action((unused, update) -> {})
        .onlyIf(Flag.MESSAGE::test)
        .next(completion)
        .callbackQueryChatIdResolver(update -> 3001L)
        .build();
    Update message = new Update();
    message.setMessage(Message.builder().chat(Chat.builder().id(3001L).type("private").build()).build());
    flow.actOn(bot, message);

    Reply statefulCompletion = flow.nextReplies().iterator().next();
    Update callback = inlineCallbackQuery("late-resolver-instance", "continue");

    assertTrue(statefulCompletion.isOkFor(callback));
  }

  @Test
  void resolverConfiguredAfterNextFlowStillCorrelatesInlineOnlyCallback() {
    ReplyFlow child = ReplyFlow.builder(db, 312)
        .action((unused, update) -> {})
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .build();
    ReplyFlow parent = ReplyFlow.builder(db, 311)
        .action((unused, update) -> {})
        .onlyIf(Flag.MESSAGE::test)
        .next(child)
        .callbackQueryChatIdResolver(update -> 3002L)
        .build();
    Update message = new Update();
    message.setMessage(Message.builder().chat(Chat.builder().id(3002L).type("private").build()).build());
    parent.actOn(bot, message);

    Reply statefulChild = parent.nextReplies().iterator().next();
    Update callback = inlineCallbackQuery("late-child-resolver-instance", "continue");

    assertTrue(statefulChild.isOkFor(callback));
  }

  @Test
  void directDispatchMigratesInlineStateBeforeNonterminalMessageBackedTransition() {
    Reply completion = Reply.of((unused, update) -> {}, update -> Flag.MESSAGE.test(update));
    ReplyFlow child = ReplyFlow.builder(db, 314)
        .action((unused, update) -> {})
        .onlyIf(Flag.CALLBACK_QUERY::test)
        .next(completion)
        .build();
    ReplyFlow parent = ReplyFlow.builder(db, 313)
        .action((unused, update) -> {})
        .onlyIf(update -> Flag.CALLBACK_QUERY.test(update)
            && "start".equals(update.getCallbackQuery().getData()))
        .next(child)
        .build();
    Update inlineStart = inlineCallbackQuery("direct-transition-instance", "start");
    parent.actOn(bot, inlineStart);

    Reply statefulChild = parent.nextReplies().iterator().next();
    Update accessibleContinue = accessibleCallbackQuery(3010L, "direct-transition-instance", "continue");
    Map<Serializable, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    String inlineKey = AbilityUtils.getReplyFlowKey(inlineStart).toString();

    assertTrue(statefulChild.isOkFor(accessibleContinue));
    statefulChild.actOn(bot, accessibleContinue);

    assertFalse(states.containsKey(inlineKey));
    assertEquals(314, states.get(3010L));
    Update nextMessage = new Update();
    nextMessage.setMessage(Message.builder().chat(Chat.builder().id(3010L).type("private").build()).text("next").build());
    Reply statefulCompletion = child.nextReplies().iterator().next();
    assertTrue(statefulCompletion.isOkFor(nextMessage));
  }

  @Test
  void unrelatedAccessibleCallbackDoesNotPersistChatInstanceMapping() {
    AbilityUtils.getReplyFlowKey(accessibleCallbackQuery(4001L, "unrelated-instance", "button"), db,
        db.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES));

    assertTrue(db.<String, Long>getMap(CALLBACK_CHAT_INSTANCE_MAP).isEmpty());
  }

  private Update inlineWidgetQuery(String chatInstance, String data) {
    Update update = new Update();
    update.setWidgetQuery(WidgetQuery.builder()
        .id("query")
        .from(User.builder().id(1L).firstName("A").isBot(false).build())
        .chatInstance(chatInstance)
        .type(WidgetQueryTypeData.builder().build())
        .data(data)
        .build());
    return update;
  }

  private Update inlineCallbackQuery(String chatInstance, String data) {
    CallbackQuery query = new CallbackQuery();
    query.setId("query");
    query.setFrom(User.builder().id(1L).firstName("A").isBot(false).build());
    query.setInlineMessageId("inline-message");
    query.setChatInstance(chatInstance);
    query.setData(data);
    Update update = new Update();
    update.setCallbackQuery(query);
    return update;
  }

  private Update accessibleCallbackQuery(Long chatId, String chatInstance, String data) {
    CallbackQuery query = new CallbackQuery();
    query.setId("query");
    query.setFrom(User.builder().id(999L).firstName("A").isBot(false).build());
    query.setMessage(Message.builder()
        .chat(Chat.builder().id(chatId).type("private").build())
        .build());
    query.setChatInstance(chatInstance);
    query.setData(data);
    Update update = new Update();
    update.setCallbackQuery(query);
    return update;
  }

  private Update inaccessibleCallbackQuery(Long chatId, String chatInstance, String data) {
    CallbackQuery query = new CallbackQuery();
    query.setId("query");
    query.setFrom(User.builder().id(999L).firstName("A").isBot(false).build());
    query.setMessage(InaccessibleMessage.builder()
        .chat(Chat.builder().id(chatId).type("private").build())
        .messageId(3)
        .date(0)
        .build());
    query.setChatInstance(chatInstance);
    query.setData(data);
    Update update = new Update();
    update.setCallbackQuery(query);
    return update;
  }

  @Test
  void doesNotReplyIfFirstReplyFlowDoesNotMatch() {
    Update update = TestUtils.mockFullUpdate(bot, TestUtils.USER, "this is not supported");
    long chatId = getChatId(update);

    assertTrue(bot.filterReply(update));

    verify(silent, never()).send("Command me to go left or right!", chatId);
  }

  @Test
  void doesNotReplyIfLaterRepliesAreAttemptedButUserNotInRightState() {
    Update update = TestUtils.mockFullUpdate(bot, TestUtils.USER, "left");
    long chatId = getChatId(update);
    db.<Long, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).put(chatId, INTERIM_STATE);

    assertTrue(bot.filterReply(update));

    verify(silent, never()).send("Sir, I have gone left.", chatId);
  }

  @Test
  void repliesIfFirstReplyFlowMatches() {
    Update update = TestUtils.mockFullUpdate(bot, TestUtils.USER, "wake up");
    long chatId = getChatId(update);

    assertFalse(bot.filterReply(update));

    verify(silent, only()).send("Command me to go left or right!", chatId);
    assertEquals(INITIAL_STATE, db.<Long, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).get(chatId), "User is not in the proper initial state");
  }

  @Test
  void stateIsNotResetOnFaultyReply() {
    Update update = TestUtils.mockFullUpdate(bot, TestUtils.USER, "leffffft");
    long chatId = getChatId(update);
    db.<Long, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).put(chatId, INITIAL_STATE);

    assertTrue(bot.filterReply(update));

    verify(silent, never()).send("I don't know how to go left.", chatId);
    assertEquals(INITIAL_STATE, db.<Long, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).get(chatId), "User is no longer in the initial state after faulty reply");
  }

  @Test
  void terminalRepliesResetState() {
    Update update = TestUtils.mockFullUpdate(bot, TestUtils.USER, "go left or else");
    long chatId = getChatId(update);
    db.<Long, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).put(chatId, INTERIM_STATE);

    assertFalse(bot.filterReply(update));

    verify(silent, only()).send("Sir, I have gone left.", chatId);
    assertFalse(db.<Long, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(chatId), "User still has state after terminal reply");
  }

  @Test
  void repliesHandlePollResponse() {
    Update update = mock(Update.class);
    when(update.hasPoll()).thenReturn(true);
    when(update.hasMessage()).thenReturn(false);

    Poll poll = mock(Poll.class);
    when(poll.getId()).thenReturn("1");
    when(update.getPoll()).thenReturn(poll);

    // This should not be processed as a reply, so we wouldn't filter out (true)
    assertTrue(bot.filterReply(update));
  }

  @Test
  void replyFlowsAreWorkingWhenDefinedInAbilities() {
    Update update1 = TestUtils.mockFullUpdate(bot, TestUtils.USER, "one");
    Update update2 = TestUtils.mockFullUpdate(bot, TestUtils.USER, "two");
    long chatId = getChatId(update1);

    // Trigger and verify first reply stage
    assertFalse(bot.filterReply(update1));

    verify(silent, only()).send("First reply", chatId);
    assertTrue(db.<Long, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(chatId), "User is not in initial state");
    // Resetting the mock now helps with verification later
    reset(silent);

    // Trigger and verify second reply stage
    assertFalse(bot.filterReply(update2));

    verify(silent, only()).send("Second reply", chatId);
    assertFalse(db.<Long, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(chatId), "User is still in a state");
  }

  @Test
  void replyFlowsPertainNames() {
    Set<String> replyNames = bot.getReplies().stream().map(Reply::name).collect(Collectors.toSet());
    assertTrue(replyNames.containsAll(newHashSet("FIRST", "SECOND")));
  }

  @Test
  void testValidationFailPreventsStateChange() {
    Reply dummyReply = Reply.of((b, u) -> {}, upd -> false);
    ReplyFlow flow = ReplyFlow.builder(db, 1)
            .action((bot, upd) -> silent.send("Message is good, lets go further", getChatId(upd)))
            .validate(
                    upd -> false,
                    (bot, upd) -> silent.send("Validation Failed", getChatId(upd))
            )
            .next(dummyReply)
            .build();

    Update update = TestUtils.mockFullUpdate(bot, TestUtils.USER, "bad message puk kek");
    long chatId = getChatId(update);

    flow.actOn(bot, update);

    verify(silent).send("Validation Failed", chatId);
    verify(silent, never()).send("Message is good, lets go further", chatId);

    assertFalse(db.<Long, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES).containsKey(chatId),
            "State should NOT be updated if validation fails");
  }

  @Test
  void testValidationPassChangesState() {
    Reply dummyReply = Reply.of((b, u) -> {}, upd -> false);
    ReplyFlow flow = ReplyFlow.builder(db, 1)
            .action((bot, upd) -> silent.send("Message is good, lets go further", getChatId(upd)))
            .validate(
                    upd -> true,
                    (bot, upd) -> silent.send("Validation Failed", getChatId(upd))
            )
            .next(dummyReply)
            .build();

    Update update = TestUtils.mockFullUpdate(bot, TestUtils.USER, "good message mheh kek");
    long chatId = getChatId(update);

    flow.actOn(bot, update);

    verify(silent).send("Message is good, lets go further", chatId);
    verify(silent, never()).send("Validation Failed", chatId);

    Map<Long, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertTrue(states.containsKey(chatId), "State should be present after successful validation");
    assertEquals(1, states.get(chatId), "User should be in state 1");
  }

  @Test
  void testIntegratedValidationFailPreventsStateChange() {
    Update upd = TestUtils.mockFullUpdate(bot, TestUtils.USER, "validate me right now >:)");
    long chatId = getChatId(upd);

    // filterReply returns false coz ReplyFlow ate upd
    assertFalse(bot.filterReply(upd));

    verify(silent, never()).send("Validated", chatId);

    Map<Long, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertFalse(states.containsKey(chatId),
            "State should NOT be updated if validation fails");
  }

  @Test
  void testIntegratedValidationPassChangesState() {
    Update upd = TestUtils.mockFullUpdate(bot, TestUtils.USER, "validate meee pleaseeee");
    long chatId = getChatId(upd);

    assertFalse(bot.filterReply(upd));

    verify(silent).send("Validated", chatId);
    verify(silent, never()).send("Say magic word :P", chatId);

    Map<Long, Integer> states = db.getMap(ReplyFlow.ReplyFlowBuilder.STATES);
    assertTrue(states.containsKey(chatId), "State should be present after successful validation");
    assertEquals(3, states.get(chatId), "User should be in state 3");
  }

  public static class ReplyFlowBot extends AbilityBot {
    private final AtomicInteger chatFlowCompletions = new AtomicInteger();
    private final AtomicInteger inlineFlowCompletions = new AtomicInteger();
    private final AtomicInteger siblingCompletions = new AtomicInteger();
    private final AtomicInteger parentCallbackActions = new AtomicInteger();
    private final AtomicInteger childCallbackActions = new AtomicInteger();
    private final AtomicInteger resolverFlowCompletions = new AtomicInteger();
    private final AtomicInteger accessibleStartCompletions = new AtomicInteger();
    private final AtomicInteger callbackValidationFailures = new AtomicInteger();
    private final AtomicInteger oneUseResolverCalls = new AtomicInteger();

    private ReplyFlowBot(TelegramClient telegramClient, String botUsername, DBContext db) {
      super(telegramClient, botUsername, db);
    }

    @Override
    public long creatorId() {
      return 0;
    }

    public ReplyFlow directionFlow() {
      Reply saidLeft = Reply.of((bot, upd) -> silent.send("Sir, I have gone left.", getChatId(upd)),
          hasMessageWith("go left or else"));

      ReplyFlow leftflow = ReplyFlow.builder(db, 2)
          .action((bot, upd) -> silent.send("I don't know how to go left.", getChatId(upd)))
          .onlyIf(hasMessageWith("left"))
          .next(saidLeft).build();

      Reply saidRight = Reply.of((bot, upd) -> silent.send("Sir, I have gone right.", getChatId(upd)),
          hasMessageWith("right"));

      return ReplyFlow.builder(db, 1)
          .action((bot, upd) -> silent.send("Command me to go left or right!", getChatId(upd)))
          .onlyIf(hasMessageWith("wake up"))
          .next(leftflow)
          .next(saidRight)
          .build();
    }

    public Reply errantReply() {
      return Reply.of(
          (bot, upd) -> {
            throw new RuntimeException("Throwing an exception inside the update consumer");
          },
          (upd) -> {
            throw new RuntimeException("Throwing an exception inside the reply conditions (flags)");
          });
    }

    public ReplyFlow validationFlow() {
      Reply nextStep = Reply.of((b, u) -> {}, hasMessageWith("bomboclot"));

      return ReplyFlow.builder(db, 3)
              .action((bot, upd) -> silent.send("Validated", getChatId(upd)))
              .onlyIf(upd -> Flag.MESSAGE.test(upd) && upd.getMessage().getText().toLowerCase().startsWith("validate me"))
              .validate(
                      update -> update.getMessage().getText().toLowerCase().contains("please"),
                      (bot, upd) -> silent.send("Say magic word :P", getChatId(upd))
              )
              .next(nextStep)
              .build();
    }

    public ReplyFlow chatCallbackFlow() {
      return ReplyFlow.builder(db, 201)
          .action((unused, update) -> {})
          .onlyIf(update -> Flag.MESSAGE.test(update) && "start".equals(update.getMessage().getText()))
          .next(Reply.of((unused, update) -> chatFlowCompletions.incrementAndGet(),
              update -> Flag.CALLBACK_QUERY.test(update) && "continue".equals(update.getCallbackQuery().getData())))
          .build();
    }

    public ReplyFlow inlineCallbackFlow() {
      return ReplyFlow.builder(db, 202)
          .action((unused, update) -> {})
          .onlyIf(update -> Flag.CALLBACK_QUERY.test(update) && "start".equals(update.getCallbackQuery().getData()))
          .next(Reply.of((unused, update) -> inlineFlowCompletions.incrementAndGet(),
              update -> Flag.CALLBACK_QUERY.test(update) && "continue".equals(update.getCallbackQuery().getData())))
          .build();
    }

    public ReplyFlow siblingCallbackFlow() {
      Reply first = Reply.of((unused, update) -> siblingCompletions.incrementAndGet(),
          update -> Flag.CALLBACK_QUERY.test(update) && "continue".equals(update.getCallbackQuery().getData()));
      Reply second = Reply.of((unused, update) -> siblingCompletions.incrementAndGet(),
          update -> Flag.CALLBACK_QUERY.test(update) && "continue".equals(update.getCallbackQuery().getData()));
      return ReplyFlow.builder(db, 301)
          .action((unused, update) -> {})
          .onlyIf(update -> Flag.MESSAGE.test(update) && "sibling-start".equals(update.getMessage().getText()))
          .next(first)
          .next(second)
          .build();
    }

    public ReplyFlow parentChildCallbackFlow() {
      ReplyFlow child = ReplyFlow.builder(db, 303)
          .action((unused, update) -> childCallbackActions.incrementAndGet())
          .onlyIf(update -> Flag.CALLBACK_QUERY.test(update) && "go".equals(update.getCallbackQuery().getData()))
          .build();
      return ReplyFlow.builder(db, 302)
          .action((unused, update) -> parentCallbackActions.incrementAndGet())
          .onlyIf(update -> Flag.CALLBACK_QUERY.test(update) && "go".equals(update.getCallbackQuery().getData()))
          .next(child)
          .build();
    }

    public ReplyFlow resolverCallbackFlow() {
      return ReplyFlow.builder(db, 304)
          .action((unused, update) -> {})
          .onlyIf(update -> Flag.MESSAGE.test(update) && "resolver-start".equals(update.getMessage().getText()))
          .callbackQueryChatIdResolver(update -> 3004L)
          .next(Reply.of((unused, update) -> resolverFlowCompletions.incrementAndGet(),
              update -> Flag.CALLBACK_QUERY.test(update)
                  && "resolver-continue".equals(update.getCallbackQuery().getData())))
          .build();
    }

    public ReplyFlow accessibleStartCallbackFlow() {
      return ReplyFlow.builder(db, 305)
          .action((unused, update) -> {})
          .onlyIf(update -> Flag.CALLBACK_QUERY.test(update)
              && "accessible-start".equals(update.getCallbackQuery().getData()))
          .next(Reply.of((unused, update) -> accessibleStartCompletions.incrementAndGet(),
              update -> Flag.CALLBACK_QUERY.test(update)
                  && "accessible-continue".equals(update.getCallbackQuery().getData())))
          .build();
    }

    public ReplyFlow callbackValidationFlow() {
      return ReplyFlow.builder(db, 306)
          .action((unused, update) -> {})
          .onlyIf(update -> Flag.CALLBACK_QUERY.test(update)
              && "validation-rejected".equals(update.getCallbackQuery().getData()))
          .validate(update -> false, (unused, update) -> callbackValidationFailures.incrementAndGet())
          .next(Reply.of((unused, update) -> {}, update -> Flag.CALLBACK_QUERY.test(update)
              && "validation-next".equals(update.getCallbackQuery().getData())))
          .build();
    }

    public ReplyFlow oneUseResolverFlow() {
      return ReplyFlow.builder(db, 308)
          .action((unused, update) -> {})
          .onlyIf(update -> Flag.CALLBACK_QUERY.test(update)
              && "one-use-start".equals(update.getCallbackQuery().getData()))
          .callbackQueryChatIdResolver(update -> oneUseResolverCalls.getAndIncrement() == 0 ? 3007L : null)
          .next(Reply.of((unused, update) -> {}, update -> Flag.CALLBACK_QUERY.test(update)
              && "one-use-continue".equals(update.getCallbackQuery().getData())))
          .build();
    }

    public ReplyFlow sharedWidgetFlow() {
      return ReplyFlow.builder(db, 100)
          .action((unused, update) -> {})
          .onlyIf(Flag.SHARED_WIDGET_QUERY::test)
          .next(Reply.of((unused, update) -> {}, update -> true))
          .build();
    }

    public Ability replyFlowsWithAbility() {
      Reply replyWithVk = ReplyFlow.builder(db, 2)
          .enableStats("SECOND")
          .action((bot, upd) -> {
            silent.send("Second reply", upd.getMessage().getChatId());
          })
          .onlyIf(hasMessageWith("two"))
          .build();

      Reply replyWithNickname = ReplyFlow.builder(db, 1)
          .enableStats("FIRST")
          .action((bot, upd) -> {
            silent.send("First reply", upd.getMessage().getChatId());
          })
          .onlyIf(hasMessageWith("one"))
          .next(replyWithVk)
          .build();

      return Ability.builder()
          .name("trigger")
          .privacy(Privacy.PUBLIC)
          .locality(Locality.ALL)
          .action(ctx -> silent.send("I'm in an ability", ctx.chatId()))
          .reply(replyWithNickname)
          .build();
    }

    @NotNull
    private Predicate<Update> hasMessageWith(String msg) {
      return upd -> Flag.MESSAGE.test(upd) && upd.getMessage().getText().equalsIgnoreCase(msg);
    }
  }
}
