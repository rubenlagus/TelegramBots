package org.telegram.telegrambots.abilitybots.api.bot;

import com.google.common.collect.ImmutableMap;
import com.google.common.io.Files;
import tools.jackson.databind.json.JsonMapper;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;
import org.telegram.telegrambots.abilitybots.api.db.DBContext;
import org.telegram.telegrambots.abilitybots.api.objects.Ability;
import org.telegram.telegrambots.abilitybots.api.objects.Flag;
import org.telegram.telegrambots.abilitybots.api.objects.Locality;
import org.telegram.telegrambots.abilitybots.api.objects.MessageContext;
import org.telegram.telegrambots.abilitybots.api.objects.Privacy;
import org.telegram.telegrambots.abilitybots.api.objects.Reply;
import org.telegram.telegrambots.abilitybots.api.sender.SilentSender;
import org.telegram.telegrambots.abilitybots.api.util.AbilityUtils;
import org.telegram.telegrambots.abilitybots.api.util.Pair;
import org.telegram.telegrambots.abilitybots.api.util.Trio;
import org.telegram.telegrambots.meta.api.methods.widget.AnswerWidgetQuery;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChatAdministrators;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Document;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMember;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberAdministrator;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import static com.google.common.collect.Lists.newArrayList;
import static com.google.common.collect.Sets.newHashSet;
import static java.lang.String.format;
import static java.util.Collections.emptySet;
import static java.util.Optional.empty;
import static org.apache.commons.io.FileUtils.deleteQuietly;
import static org.apache.commons.lang3.ArrayUtils.addAll;
import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;
import static org.telegram.telegrambots.abilitybots.api.bot.TestUtils.CREATOR;
import static org.telegram.telegrambots.abilitybots.api.bot.TestUtils.USER;
import static org.telegram.telegrambots.abilitybots.api.bot.TestUtils.mockContext;
import static org.telegram.telegrambots.abilitybots.api.bot.TestUtils.mockFullUpdate;
import static org.telegram.telegrambots.abilitybots.api.db.MapDBContext.offlineInstance;
import static org.telegram.telegrambots.abilitybots.api.objects.Flag.DOCUMENT;
import static org.telegram.telegrambots.abilitybots.api.objects.Flag.MESSAGE;
import static org.telegram.telegrambots.abilitybots.api.objects.Locality.ALL;
import static org.telegram.telegrambots.abilitybots.api.objects.Locality.GROUP;
import static org.telegram.telegrambots.abilitybots.api.objects.MessageContext.newContext;
import static org.telegram.telegrambots.abilitybots.api.objects.Privacy.ADMIN;
import static org.telegram.telegrambots.abilitybots.api.objects.Privacy.GROUP_ADMIN;
import static org.telegram.telegrambots.abilitybots.api.objects.Privacy.PUBLIC;

public class TestAbilityBot {
  // Messages
  private static final String RECOVERY_MESSAGE = "I am ready to receive the backup file. Please reply to this message with the backup file attached.";
  private static final String RECOVER_SUCCESS = "I have successfully recovered.";

  private static final String[] EMPTY_ARRAY = {};
  private static final long GROUP_ID = 10L;
  private static final String TEST = "test";
  private static final String[] TEXT = {TEST};

  private DefaultBot bot;
  private DefaultAbilities defaultAbs;
  private DBContext db;
  private TelegramClient telegramClient;
  private SilentSender silent;

  @BeforeEach
  void setUp() {
    telegramClient = mock(TelegramClient.class);
    silent = spy(new SilentSender(telegramClient));

    db = spy(offlineInstance("db"));
    bot = new DefaultBot(telegramClient, EMPTY, db);
    bot.silent = silent;
    bot.onRegister();
    defaultAbs = new DefaultAbilities(bot);
  }

  @AfterEach
  void tearDown() throws IOException {
    db.clear();
    db.close();
  }

  @Test
  void sendsPrivacyViolation() {
    Update update = mockFullUpdate(bot, USER, "/admin");

    bot.consume(update);

    verify(silent, times(1)).send("Sorry, you don't have the required access level to do that.", USER.getId());
  }

  @Test
  void sendsLocalityViolation() {
    Update update = mockFullUpdate(bot, USER, "/group");

    bot.consume(update);

    verify(silent, times(1)).send(format("Sorry, %s-only feature.", "group"), USER.getId());

  }

  @Test
  void sendsCustomLocalityViolationMessage() {
    Update update = mockFullUpdate(bot, USER, "/customlocality");

    bot.consume(update);

    verify(silent, times(1)).send("Custom locality message", USER.getId());
  }

  @Test
  void sendsInputArgsViolation() {
    Update update = mockFullUpdate(bot, USER, "/count 1 2 3");

    bot.consume(update);

    verify(silent, times(1)).send(format("Sorry, this feature requires %d additional inputs.", 4), USER.getId());
  }

  @Test
  void canProcessRepliesIfSatisfyRequirements() {
    Update update = mockFullUpdate(bot, USER, "must reply");

    // False means the update was not pushed down the stream since it has been consumed by the reply
    assertFalse(bot.filterReply(update));
    verify(silent, times(1)).send("reply", USER.getId());
  }

  @Test
  void canProcessUpdatesWithoutUserInfo() {
    Update update = mock(Update.class);
    // At the moment, only poll updates carry no user information
    when(update.hasPoll()).thenReturn(true);

    bot.consume(update);
  }

  @Test
  void getUserHasAllMethodsDefined() {
    Arrays.stream(Update.class.getMethods())
        // filter to all these methods of hasXXX (hasPoll, hasMessage, etc...)
        .filter(method -> method.getName().startsWith("has"))
        // Gotta filter out hashCode
        .filter(method -> method.getReturnType().getName().equals("boolean"))
        .forEach(method -> {
          Update update = mock(Update.class);
          try {
            // Mock the method and make sure it returns true so that it gets processed by the following method
            when(method.invoke(update)).thenReturn(true);
            // Call the getUser function, throws an IllegalStateException if there's an update that can't be processed
            AbilityUtils.getUser(update);
          } catch (IllegalStateException e) {
            throw new RuntimeException(
                format("Found an update variation that is not handled by the getUser util method [%s]", method.getName()), e);
          } catch (NullPointerException | ReflectiveOperationException e) {
            // This is fine, the mock isn't complete and we're only
            // looking for IllegalStateExceptions thrown by the method
          }
        });
  }

  @Test
  void getChatIdCanHandleAllKindsOfUpdates() {
    handlesAllUpdates(AbilityUtils::getUser);
  }

  @Test
  void getUserCanHandleAllKindsOfUpdates() {
    handlesAllUpdates(AbilityUtils::getChatId);
  }

  @Test
  void canBackupDB() throws TelegramApiException {
    MessageContext context = defaultContext();

    defaultAbs.backupDB().action().accept(context);
    deleteQuietly(new java.io.File("backup.json"));

    verify(telegramClient, times(1)).execute(any(SendDocument.class));
  }

  @Test
  void canReportStatistics() {
    MessageContext context = defaultContext();

    defaultAbs.reportStats().action().accept(context);

    verify(silent, times(1)).send("count: 0\nmustreply: 0", GROUP_ID);
  }

  @Test
  void canReportUpdatedStatistics() {
    Update upd1 = mockFullUpdate(bot, CREATOR, "/count 1 2 3 4");
    bot.consume(upd1);
    Update upd2 = mockFullUpdate(bot, CREATOR, "must reply");
    bot.consume(upd2);

    Mockito.reset(silent);

    Update statUpd = mockFullUpdate(bot, CREATOR, "/stats");
    bot.consume(statUpd);

    verify(silent, times(1)).send("count: 1\nmustreply: 1", CREATOR.getId());
  }

  @Test
  void canRecoverDB() throws TelegramApiException, IOException {
    Update update = mockBackupUpdate();
    Object backup = getDbBackup();
    java.io.File backupFile = createBackupFile(backup);

    // Support for null parameter matching since due to mocking API changes
    when(telegramClient.downloadFile(isNull(File.class))).thenReturn(backupFile);

    defaultAbs.recoverDB().replies().get(0).actOn(bot, update);

    verify(silent, times(1)).send(RECOVER_SUCCESS, GROUP_ID);
    assertEquals(db.getSet(TEST), newHashSet(TEST), "Bot recovered but the DB is still not in sync");
    assertTrue(backupFile.delete(), "Could not delete backup file");
  }

  @Test
  void canFilterOutReplies() {
    Update update = mock(Update.class);
    when(update.hasMessage()).thenReturn(false);

    assertTrue(bot.filterReply(update));
  }

  @Test
  void canDemote() {
    addUsers(USER);
    bot.admins().add(USER.getId());

    MessageContext context = defaultContext();

    defaultAbs.demoteAdmin().action().accept(context);

    Set<Long> actual = bot.admins();
    Set<Long> expected = emptySet();
    assertEquals(expected, actual, "Could not sudont super-admin");
  }

  @Test
  void canPromote() {
    addUsers(USER);

    MessageContext context = defaultContext();

    defaultAbs.promoteAdmin().action().accept(context);

    Set<Long> actual = bot.admins();
    Set<Long> expected = newHashSet(USER.getId());
    assertEquals(expected, actual, "Could not sudo user");
  }

  @Test
  void canBanUser() {
    addUsers(USER);
    MessageContext context = defaultContext();

    defaultAbs.banUser().action().accept(context);

    Set<Long> actual = bot.blacklist();
    Set<Long> expected = newHashSet(USER.getId());
    assertEquals(expected, actual, "The ban was not emplaced");
  }

  @Test
  void canUnbanUser() {
    addUsers(USER);
    bot.blacklist().add(USER.getId());

    MessageContext context = defaultContext();

    defaultAbs.unbanUser().action().accept(context);

    Set<Long> actual = bot.blacklist();
    Set<Long> expected = newHashSet();
    assertEquals(expected, actual, "The ban was not lifted");
  }

  @NotNull
  private MessageContext defaultContext() {
    return mockContext(CREATOR, GROUP_ID, USER.getUserName());
  }

  @Test
  void cannotBanCreator() {
    addUsers(USER, CREATOR);
    MessageContext context = mockContext(USER, GROUP_ID, CREATOR.getUserName());

    defaultAbs.banUser().action().accept(context);

    Set<Long> actual = bot.blacklist();
    Set<Long> expected = newHashSet(USER.getId());
    assertEquals(expected, actual, "Impostor was not added to the blacklist");
  }

  private void addUsers(User... users) {
    Arrays.stream(users).forEach(user -> {
      bot.users().put(user.getId(), user);
      bot.userIds().put(user.getUserName().toLowerCase(), user.getId());
    });
  }

  @Test
  void creatorCanClaimBot() {
    MessageContext context = mockContext(CREATOR, GROUP_ID);

    defaultAbs.claimCreator().action().accept(context);

    Set<Long> actual = bot.admins();
    Set<Long> expected = newHashSet(CREATOR.getId());
    assertEquals(expected, actual, "Creator was not properly added to the super admins set");
  }

  @Test
  void bannedCreatorPassesBlacklistCheck() {
    bot.blacklist().add(CREATOR.getId());
    Update update = mock(Update.class);
    Message message = mock(Message.class);
    User user = mock(User.class);

    mockUser(update, message, user);

    boolean notBanned = bot.checkBlacklist(update);
    assertTrue(notBanned, "Creator is banned");
  }

  @Test
  void canAddUser() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);

    mockAlternateUser(update, message, USER);

    bot.addUser(update);

    Map<String, Long> expectedUserIds = ImmutableMap.of(USER.getUserName(), USER.getId());
    Map<Long, User> expectedUsers = ImmutableMap.of(USER.getId(), USER);
    assertEquals(expectedUserIds, bot.userIds(), "User was not added");
    assertEquals(expectedUsers, bot.users(), "User was not added");
  }

  @Test
  void canEditUser() {
    addUsers(USER);
    Update update = mock(Update.class);
    Message message = mock(Message.class);

    String newUsername = USER.getUserName() + "-test";
    String newFirstName = USER.getFirstName() + "-test";
    String newLastName = USER.getLastName() + "-test";
    long sameId = USER.getId();
    User changedUser = User.builder()
            .id(sameId)
            .firstName(newFirstName)
            .isBot(false)
            .lastName(newLastName)
            .userName(newUsername)
            .languageCode("en")
            .canJoinGroups(false)
            .canReadAllGroupMessages(false)
            .supportInlineQueries(false)
            .isPremium(false)
            .addedToAttachmentMenu(false)
            .canConnectToBusiness(false)
            .hasMainWebApp(false)
            .hasTopicsEnabled(false)
            .build();

    mockAlternateUser(update, message, changedUser);

    bot.addUser(update);

    Map<String, Long> expectedUserIds = ImmutableMap.of(changedUser.getUserName(), changedUser.getId());
    Map<Long, User> expectedUsers = ImmutableMap.of(changedUser.getId(), changedUser);
    assertEquals(bot.userIds(), expectedUserIds, "User was not properly edited");
    assertEquals(bot.users(), expectedUsers, "User was not properly edited");
  }

  @Test
  void canValidateAbility() {
    Trio<Update, Ability, String[]> invalidPair = Trio.of(null, null, null);
    Ability validAbility = DefaultBot.getDefaultBuilder().build();
    Trio<Update, Ability, String[]> validPair = Trio.of(null, validAbility, null);

    assertFalse(bot.validateAbility(invalidPair), "Bot can't validate ability properly");
    assertTrue(bot.validateAbility(validPair), "Bot can't validate ability properly");
  }

  @Test
  void canCheckInput() {
    Update update = mockFullUpdate(bot, USER, "/something");
    Ability abilityWithOneInput = DefaultBot.getDefaultBuilder()
        .build();
    Ability abilityWithZeroInput = DefaultBot.getDefaultBuilder()
        .input(0)
        .build();

    Trio<Update, Ability, String[]> trioOneArg = Trio.of(update, abilityWithOneInput, TEXT);
    Trio<Update, Ability, String[]> trioZeroArg = Trio.of(update, abilityWithZeroInput, TEXT);

    assertTrue(bot.checkInput(trioOneArg), "Unexpected result when applying token filter");

    trioOneArg = Trio.of(update, abilityWithOneInput, addAll(TEXT, TEXT));
    assertFalse(bot.checkInput(trioOneArg), "Unexpected result when applying token filter");

    assertTrue(bot.checkInput(trioZeroArg), "Unexpected result  when applying token filter");

    trioZeroArg = Trio.of(update, abilityWithZeroInput, EMPTY_ARRAY);
    assertTrue(bot.checkInput(trioZeroArg), "Unexpected result when applying token filter");
  }

  @Test
  void canCheckPrivacy() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);
    User user = mock(User.class);
    Ability publicAbility = DefaultBot.getDefaultBuilder().privacy(PUBLIC).build();
    Ability groupAdminAbility = DefaultBot.getDefaultBuilder().privacy(GROUP_ADMIN).build();
    Ability adminAbility = DefaultBot.getDefaultBuilder().privacy(ADMIN).build();
    Ability creatorAbility = DefaultBot.getDefaultBuilder().privacy(Privacy.CREATOR).build();

    Trio<Update, Ability, String[]> publicTrio = Trio.of(update, publicAbility, TEXT);
    Trio<Update, Ability, String[]> groupAdminTrio = Trio.of(update, groupAdminAbility, TEXT);
    Trio<Update, Ability, String[]> adminTrio = Trio.of(update, adminAbility, TEXT);
    Trio<Update, Ability, String[]> creatorTrio = Trio.of(update, creatorAbility, TEXT);

    mockUser(update, message, user);

    assertTrue(bot.checkPrivacy(publicTrio), "Unexpected result when checking for privacy");
    assertFalse(bot.checkPrivacy(groupAdminTrio), "Unexpected result when checking for privacy");
    assertFalse(bot.checkPrivacy(adminTrio), "Unexpected result when checking for privacy");
    assertFalse(bot.checkPrivacy(creatorTrio), "Unexpected result when checking for privacy");
  }

  @Test
  void canValidateGroupAdminPrivacy() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);
    User user = mock(User.class);
    Ability groupAdminAbility = DefaultBot.getDefaultBuilder().privacy(GROUP_ADMIN).build();

    Trio<Update, Ability, String[]> groupAdminTrio = Trio.of(update, groupAdminAbility, TEXT);

    mockUser(update, message, user);
    when(message.isGroupMessage()).thenReturn(true);

    ChatMember member = mock(ChatMember.class);
    when(member.getStatus()).thenReturn(ChatMemberAdministrator.STATUS);
    when(member.getUser()).thenReturn(user);

    when(silent.execute(any(GetChatAdministrators.class))).thenReturn(Optional.of(newArrayList(member)));

    assertTrue(bot.checkPrivacy(groupAdminTrio), "Unexpected result when checking for privacy");
  }

  @Test
  void canRestrictNormalUsersFromGroupAdminAbilities() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);
    User user = mock(User.class);
    Ability groupAdminAbility = DefaultBot.getDefaultBuilder().privacy(GROUP_ADMIN).build();

    Trio<Update, Ability, String[]> groupAdminTrio = Trio.of(update, groupAdminAbility, TEXT);

    mockUser(update, message, user);
    when(message.isGroupMessage()).thenReturn(true);

    when(silent.execute(any(GetChatAdministrators.class))).thenReturn(empty());

    assertFalse(bot.checkPrivacy(groupAdminTrio), "Unexpected result when checking for privacy");
  }

  @Test
  void canBlockAdminsFromCreatorAbilities() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);
    User user = mock(User.class);
    Ability creatorAbility = DefaultBot.getDefaultBuilder().privacy(Privacy.CREATOR).build();

    Trio<Update, Ability, String[]> creatorTrio = Trio.of(update, creatorAbility, TEXT);

    bot.admins().add(USER.getId());
    mockUser(update, message, user);

    assertFalse(bot.checkPrivacy(creatorTrio), "Unexpected result when checking for privacy");
  }

  @Test
  void canCheckLocality() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);
    User user = mock(User.class);
    Ability allAbility = DefaultBot.getDefaultBuilder().locality(ALL).build();
    Ability userAbility = DefaultBot.getDefaultBuilder().locality(Locality.USER).build();
    Ability groupAbility = DefaultBot.getDefaultBuilder().locality(GROUP).build();

    Trio<Update, Ability, String[]> publicTrio = Trio.of(update, allAbility, TEXT);
    Trio<Update, Ability, String[]> userTrio = Trio.of(update, userAbility, TEXT);
    Trio<Update, Ability, String[]> groupTrio = Trio.of(update, groupAbility, TEXT);

    mockUser(update, message, user);
    when(message.isUserMessage()).thenReturn(true);

    assertTrue(bot.checkLocality(publicTrio), "Unexpected result when checking for locality");
    assertTrue(bot.checkLocality(userTrio), "Unexpected result when checking for locality");
    assertFalse(bot.checkLocality(groupTrio), "Unexpected result when checking for locality");
  }

  @Test
  void widgetQueryLocalityRequiresKnownChatTypeForRestrictedAbilities() throws Exception {
    JsonMapper mapper = new JsonMapper();
    String query = "\"id\":\"q\",\"from\":{\"id\":123,\"first_name\":\"A\",\"is_bot\":false},"
        + "\"chat_instance\":\"instance\",\"type\":{\"type\":\"data\"},\"data\":\"x\"";
    Update groupQuery = mapper.readValue("{\"update_id\":1,\"widget_query\":{" + query
        + ",\"chat_type\":\"group\"}}", Update.class);
    Update unknownQuery = mapper.readValue("{\"update_id\":2,\"widget_query\":{" + query + "}}", Update.class);
    Update channelQuery = mapper.readValue("{\"update_id\":3,\"widget_query\":{" + query
        + ",\"chat_type\":\"channel\"}}", Update.class);
    Ability allAbility = DefaultBot.getDefaultBuilder().locality(ALL).build();
    Ability userAbility = DefaultBot.getDefaultBuilder().locality(Locality.USER).build();
    Ability groupAbility = DefaultBot.getDefaultBuilder().locality(GROUP).build();

    assertTrue(bot.checkLocality(Trio.of(groupQuery, groupAbility, TEXT)));
    assertFalse(bot.checkLocality(Trio.of(groupQuery, userAbility, TEXT)));
    assertTrue(bot.checkLocality(Trio.of(unknownQuery, allAbility, TEXT)));
    assertFalse(bot.checkLocality(Trio.of(unknownQuery, userAbility, TEXT)));
    assertFalse(bot.checkLocality(Trio.of(unknownQuery, groupAbility, TEXT)));
    assertTrue(bot.checkLocality(Trio.of(channelQuery, allAbility, TEXT)));
    assertFalse(bot.checkLocality(Trio.of(channelQuery, userAbility, TEXT)));
    assertFalse(bot.checkLocality(Trio.of(channelQuery, groupAbility, TEXT)));
  }

  @Test
  void inlineCallbackQueryLocalityRequiresAChatMessage() throws Exception {
    JsonMapper mapper = new JsonMapper();
    Update update = mapper.readValue("{\"update_id\":9,\"callback_query\":{\"id\":\"query\","
        + "\"from\":{\"id\":123,\"first_name\":\"A\",\"is_bot\":false},"
        + "\"inline_message_id\":\"inline-id\",\"chat_instance\":\"instance\",\"data\":\"x\"}}",
        Update.class);
    Ability allAbility = DefaultBot.getDefaultBuilder().locality(ALL).build();
    Ability userAbility = DefaultBot.getDefaultBuilder().locality(Locality.USER).build();
    Ability groupAbility = DefaultBot.getDefaultBuilder().locality(GROUP).build();

    assertTrue(bot.checkLocality(Trio.of(update, allAbility, TEXT)));
    assertFalse(bot.checkLocality(Trio.of(update, userAbility, TEXT)));
    assertFalse(bot.checkLocality(Trio.of(update, groupAbility, TEXT)));
  }

  @Test
  void rejectedInlineCallbackLocalityIsAcknowledged() throws Exception {
    JsonMapper mapper = new JsonMapper();
    Update update = mapper.readValue("{\"update_id\":9,\"callback_query\":{\"id\":\"query\","
        + "\"from\":{\"id\":123,\"first_name\":\"A\",\"is_bot\":false},"
        + "\"inline_message_id\":\"inline-id\",\"chat_instance\":\"instance\",\"data\":\"x\"}}",
        Update.class);

    assertFalse(bot.checkLocality(Trio.of(update, DefaultBot.getDefaultBuilder().locality(GROUP).build(), TEXT)));

    ArgumentCaptor<AnswerCallbackQuery> answer = ArgumentCaptor.forClass(AnswerCallbackQuery.class);
    verify(telegramClient).execute(answer.capture());
    assertEquals("query", answer.getValue().getCallbackQueryId());
  }

  @Test
  void rejectedInlineCallbackPrivacyAndInputAreAcknowledged() throws Exception {
    JsonMapper mapper = new JsonMapper();
    Update privacyUpdate = mapper.readValue("{\"update_id\":9,\"callback_query\":{\"id\":\"privacy-query\","
        + "\"from\":{\"id\":123,\"first_name\":\"A\",\"is_bot\":false},"
        + "\"inline_message_id\":\"inline-id\",\"chat_instance\":\"instance\",\"data\":\"x\"}}", Update.class);
    Update inputUpdate = mapper.readValue("{\"update_id\":10,\"callback_query\":{\"id\":\"input-query\","
        + "\"from\":{\"id\":123,\"first_name\":\"A\",\"is_bot\":false},"
        + "\"inline_message_id\":\"inline-id\",\"chat_instance\":\"instance\",\"data\":\"x\"}}", Update.class);

    assertFalse(bot.checkPrivacy(Trio.of(privacyUpdate, DefaultBot.getDefaultBuilder().privacy(ADMIN).build(), TEXT)));
    assertFalse(bot.checkInput(Trio.of(inputUpdate, DefaultBot.getDefaultBuilder().input(1).build(), EMPTY_ARRAY)));

    ArgumentCaptor<AnswerCallbackQuery> answers = ArgumentCaptor.forClass(AnswerCallbackQuery.class);
    verify(telegramClient, times(2)).execute(answers.capture());
    assertEquals(Set.of("privacy-query", "input-query"), answers.getAllValues().stream()
        .map(AnswerCallbackQuery::getCallbackQueryId).collect(java.util.stream.Collectors.toSet()));
  }

  @Test
  void unmatchedInlineCallbackIsAcknowledgedAndSkipsChatDependentDefault() throws Exception {
    CallbackTestBot callbackBot = new CallbackTestBot(telegramClient, db, false);
    callbackBot.silent = silent;
    callbackBot.onRegister();

    callbackBot.consume(inlineCallbackUpdate("unmatched-inline", false));

    ArgumentCaptor<AnswerCallbackQuery> answer = ArgumentCaptor.forClass(AnswerCallbackQuery.class);
    verify(telegramClient, times(1)).execute(answer.capture());
    assertEquals("unmatched-inline", answer.getValue().getCallbackQueryId());
    assertTrue(callbackBot.defaultChatIds.isEmpty());
    verify(db, times(1)).commit();
  }

  @Test
  void unmatchedInlineCallbackWithoutIdSkipsDefaultWithoutAcknowledging() throws Exception {
    CallbackTestBot callbackBot = new CallbackTestBot(telegramClient, db, false);
    callbackBot.silent = silent;
    callbackBot.onRegister();

    callbackBot.consume(inlineCallbackUpdate(null, false));

    verify(telegramClient, Mockito.never()).execute(any(AnswerCallbackQuery.class));
    assertTrue(callbackBot.defaultChatIds.isEmpty());
    verify(db, times(1)).commit();
  }

  @Test
  void unmatchedInlineCallbackWithoutDefaultAbilityIsAcknowledged() throws Exception {
    NoDefaultCallbackBot callbackBot = new NoDefaultCallbackBot(telegramClient, db);
    callbackBot.onRegister();

    callbackBot.consume(inlineCallbackUpdate("no-default-inline", false));

    ArgumentCaptor<AnswerCallbackQuery> answer = ArgumentCaptor.forClass(AnswerCallbackQuery.class);
    verify(telegramClient, times(1)).execute(answer.capture());
    assertEquals("no-default-inline", answer.getValue().getCallbackQueryId());
    verify(db, times(1)).commit();
  }

  @Test
  void explicitlyHandledInlineCallbackIsNotAutomaticallyAcknowledged() throws Exception {
    CallbackTestBot callbackBot = new CallbackTestBot(telegramClient, db, true);
    callbackBot.silent = silent;
    callbackBot.onRegister();

    callbackBot.consume(inlineCallbackUpdate("handled-inline", false));

    verify(telegramClient, Mockito.never()).execute(any(AnswerCallbackQuery.class));
    assertEquals(1, callbackBot.callbackReplies);
    assertTrue(callbackBot.defaultChatIds.isEmpty());
    verify(db, times(1)).commit();
  }

  @Test
  void messageBackedCallbacksAndOrdinaryDefaultsKeepTheirChatIds() throws Exception {
    CallbackTestBot callbackBot = new CallbackTestBot(telegramClient, db, false);
    callbackBot.silent = silent;
    callbackBot.onRegister();

    callbackBot.consume(inlineCallbackUpdate("message-backed", true));
    callbackBot.consume(mockFullUpdate(callbackBot, USER, "ordinary text"));

    assertEquals(Arrays.asList(123L, USER.getId()), callbackBot.defaultChatIds);
    verify(telegramClient, Mockito.never()).execute(any(AnswerCallbackQuery.class));
    verify(db, times(2)).commit();
  }

  private Update inlineCallbackUpdate(String callbackId, boolean messageBacked) {
    CallbackQuery callbackQuery = new CallbackQuery();
    callbackQuery.setId(callbackId);
    callbackQuery.setFrom(User.builder().id(123L).firstName("A").isBot(false).build());
    callbackQuery.setData("x");
    callbackQuery.setChatInstance("instance");
    if (messageBacked) {
      Message message = new Message();
      message.setChat(Chat.builder().id(123L).type("private").build());
      callbackQuery.setMessage(message);
    } else {
      callbackQuery.setInlineMessageId("inline-id");
    }

    Update update = new Update();
    update.setCallbackQuery(callbackQuery);
    return update;
  }

  private static class CallbackTestBot extends AbilityBot {
    private final boolean handlesCallbacks;
    private final java.util.List<Long> defaultChatIds = new java.util.ArrayList<>();
    private int callbackReplies;

    CallbackTestBot(TelegramClient telegramClient, DBContext db, boolean handlesCallbacks) {
      super(telegramClient, EMPTY, db);
      this.handlesCallbacks = handlesCallbacks;
    }

    @Override
    public long creatorId() {
      return CREATOR.getId();
    }

    public Ability defaultAbility() {
      Ability.AbilityBuilder builder = DefaultBot.getDefaultBuilder()
          .name(DEFAULT)
          .input(0)
          .action(context -> {
            long chatId = context.chatId();
            defaultChatIds.add(chatId);
          });
      if (handlesCallbacks) {
        builder.reply(Reply.of((bot, update) -> callbackReplies++, Flag.CALLBACK_QUERY));
      }
      return builder.build();
    }
  }

  private static class NoDefaultCallbackBot extends AbilityBot {
    NoDefaultCallbackBot(TelegramClient telegramClient, DBContext db) {
      super(telegramClient, EMPTY, db);
    }

    @Override
    public long creatorId() {
      return CREATOR.getId();
    }
  }

  @Test
  void widgetQueriesWithoutChatAreHandledSafelyByPrivacyChecks() throws Exception {
    JsonMapper mapper = new JsonMapper();
    String query = "\"id\":\"q\",\"from\":{\"id\":123,\"first_name\":\"A\",\"is_bot\":false},"
        + "\"chat_instance\":\"instance\",\"type\":{\"type\":\"data\"},\"data\":\"x\"";
    Update groupQuery = mapper.readValue("{\"update_id\":1,\"widget_query\":{" + query
        + ",\"chat_type\":\"group\"}}", Update.class);
    Update senderQuery = mapper.readValue("{\"update_id\":2,\"widget_query\":{" + query
        + ",\"chat_type\":\"sender\"}}", Update.class);
    Ability groupAdminAbility = DefaultBot.getDefaultBuilder().privacy(GROUP_ADMIN).build();
    Ability adminAbility = DefaultBot.getDefaultBuilder().privacy(ADMIN).build();
    Ability inputAbility = DefaultBot.getDefaultBuilder().build();

    assertFalse(bot.checkPrivacy(Trio.of(groupQuery, groupAdminAbility, TEXT)));
    assertFalse(bot.checkPrivacy(Trio.of(senderQuery, adminAbility, TEXT)));
    assertFalse(bot.checkInput(Trio.of(senderQuery, inputAbility, EMPTY_ARRAY)));
    verify(silent, org.mockito.Mockito.never()).send(anyString(), anyLong());
  }

  @Test
  void defaultWidgetViolationHandlersAnswerChatlessQueries() throws Exception {
    JsonMapper mapper = new JsonMapper();
    String query = "\"from\":{\"id\":123,\"first_name\":\"A\",\"is_bot\":false},"
        + "\"chat_instance\":\"instance\",\"type\":{\"type\":\"data\"},\"data\":\"x\"";
    Update privacyQuery = mapper.readValue("{\"update_id\":1,\"widget_query\":{\"id\":\"privacy\"," + query + "}}", Update.class);
    Update localityQuery = mapper.readValue("{\"update_id\":2,\"widget_query\":{\"id\":\"locality\"," + query
        + ",\"chat_type\":\"sender\"}}", Update.class);
    Update inputQuery = mapper.readValue("{\"update_id\":3,\"widget_query\":{\"id\":\"input\"," + query + "}}", Update.class);
    Update sharedQuery = mapper.readValue("{\"update_id\":4,\"shared_widget_query\":{\"id\":\"shared\","
        + "\"from\":{\"id\":123,\"first_name\":\"A\",\"is_bot\":false},\"widget_id\":\"w\","
        + "\"type\":{\"type\":\"data\"},\"data\":\"x\"}}", Update.class);

    assertFalse(bot.checkPrivacy(Trio.of(privacyQuery, DefaultBot.getDefaultBuilder().privacy(ADMIN).build(), TEXT)));
    assertFalse(bot.checkLocality(Trio.of(localityQuery, DefaultBot.getDefaultBuilder().locality(GROUP).build(), TEXT)));
    assertFalse(bot.checkInput(Trio.of(inputQuery, DefaultBot.getDefaultBuilder().input(1).build(), EMPTY_ARRAY)));
    assertFalse(bot.checkPrivacy(Trio.of(sharedQuery, DefaultBot.getDefaultBuilder().privacy(ADMIN).build(), TEXT)));

    ArgumentCaptor<AnswerWidgetQuery> answers = ArgumentCaptor.forClass(AnswerWidgetQuery.class);
    verify(telegramClient, times(4)).execute(answers.capture());
    assertEquals(Set.of("privacy", "locality", "input", "shared"), answers.getAllValues().stream()
        .map(AnswerWidgetQuery::getWidgetQueryId).collect(java.util.stream.Collectors.toSet()));
  }

  @Test
  void canRetrieveContext() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);
    Ability ability = DefaultBot.getDefaultBuilder().build();
    Trio<Update, Ability, String[]> trio = Trio.of(update, ability, TEXT);

    when(message.getChatId()).thenReturn(GROUP_ID);
    mockUser(update, message, USER);

    Pair<MessageContext, Ability> actualPair = bot.getContext(trio);
    Pair<MessageContext, Ability> expectedPair = Pair.of(newContext(update, USER, GROUP_ID, bot, TEXT), ability);

    assertEquals(expectedPair, actualPair, "Unexpected result when fetching for context");
  }

  @Test
  void defaultGlobalFlagIsTrue() {
    Update update = mock(Update.class);
    assertTrue(bot.checkGlobalFlags(update), "Unexpected result when checking for the default global flags");
  }

  @SuppressWarnings({"NumericOverflow", "divzero"})
  @Test
  void canConsumeUpdate() {
    Ability ability = DefaultBot.getDefaultBuilder()
        .action((context) -> {
          int x = 1 / 0;
        }).build();
    MessageContext context = mock(MessageContext.class);

    Pair<MessageContext, Ability> pair = Pair.of(context, ability);

    Assertions.assertThrows(ArithmeticException.class, () -> bot.consumeUpdate(pair));
  }

  @Test
  void canFetchAbility() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);

    String text = "/test";
    when(update.hasMessage()).thenReturn(true);
    when(update.getMessage()).thenReturn(message);
    when(update.getMessage().hasText()).thenReturn(true);
    when(message.getText()).thenReturn(text);

    Trio<Update, Ability, String[]> trio = bot.getAbility(update);

    Ability expected = bot.testAbility();
    Ability actual = trio.b();

    assertEquals(expected, actual, "Wrong ability was fetched");
  }

  @Test
  void canFetchAbilityCaseInsensitive() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);

    String text = "/tESt";
    when(update.hasMessage()).thenReturn(true);
    when(update.getMessage()).thenReturn(message);
    when(update.getMessage().hasText()).thenReturn(true);
    when(message.getText()).thenReturn(text);

    Trio<Update, Ability, String[]> trio = bot.getAbility(update);

    Ability expected = bot.testAbility();
    Ability actual = trio.b();

    assertEquals(expected, actual, "Wrong ability was fetched");
  }

  @Test
  void canFetchDefaultAbility() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);

    String text = "test tags";
    when(update.getMessage()).thenReturn(message);
    when(message.getText()).thenReturn(text);

    Trio<Update, Ability, String[]> trio = bot.getAbility(update);

    Ability expected = bot.defaultAbility();
    Ability actual = trio.b();

    assertEquals(expected, actual, "Wrong ability was fetched");
  }

  @Test
  void canCheckAbilityFlags() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);

    when(update.hasMessage()).thenReturn(true);
    when(update.getMessage()).thenReturn(message);
    when(message.hasDocument()).thenReturn(false);
    when(message.hasText()).thenReturn(true);

    Ability documentAbility = DefaultBot.getDefaultBuilder().flag(DOCUMENT, MESSAGE).build();
    Ability textAbility = DefaultBot.getDefaultBuilder().flag(Flag.TEXT, MESSAGE).build();

    Trio<Update, Ability, String[]> docTrio = Trio.of(update, documentAbility, TEXT);
    Trio<Update, Ability, String[]> textTrio = Trio.of(update, textAbility, TEXT);

    assertFalse(bot.checkMessageFlags(docTrio), "Unexpected result when checking for message flags");
    assertTrue(bot.checkMessageFlags(textTrio), "Unexpected result when checking for message flags");
  }

  @Test
  void canReportCommands() {
    MessageContext context = mockContext(USER, GROUP_ID);

    defaultAbs.reportCommands().action().accept(context);

    verify(silent, times(1)).send("default - dis iz default command", GROUP_ID);
  }

  @Test
  void canPrintCommandsBasedOnPrivacy() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);

    when(update.hasMessage()).thenReturn(true);
    when(update.getMessage()).thenReturn(message);
    when(message.hasText()).thenReturn(true);
    MessageContext creatorCtx = newContext(update, CREATOR, GROUP_ID, bot);

    defaultAbs.commands().action().accept(creatorCtx);

    String expected = "PUBLIC\n/commands\n/count\n/customlocality\n/default - dis iz default command\n/group\n/test\nADMIN\n/admin\n/ban\n/demote\n/promote\n/stats\n/unban\nCREATOR\n/backup\n/claim\n/recover\n/report";
    verify(silent, times(1)).send(expected, GROUP_ID);
  }

  @Test
  void printsOnlyPublicCommandsForNormalUser() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);

    when(update.hasMessage()).thenReturn(true);
    when(update.getMessage()).thenReturn(message);
    when(message.hasText()).thenReturn(true);

    MessageContext userCtx = newContext(update, USER, GROUP_ID, bot);

    defaultAbs.commands().action().accept(userCtx);

    String expected = "PUBLIC\n/commands\n/count\n/customlocality\n/default - dis iz default command\n/group\n/test";
    verify(silent, times(1)).send(expected, GROUP_ID);
  }

  @Test
  void canProcessChannelPosts() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);
    when(message.getChatId()).thenReturn(1L);

    when(update.getChannelPost()).thenReturn(message);
    when(update.hasChannelPost()).thenReturn(true);

    bot.consume(update);

    String expected = "test channel post";
    verify(silent, times(1)).send(expected, 1);
  }

  @Test
  void canProcessRepliesRegisteredInCollection() {
    Update firstUpdate = mock(Update.class);
    Message firstMessage = mock(Message.class);
    when(firstMessage.getText()).thenReturn(DefaultBot.FIRST_REPLY_KEY_MESSAGE);
    when(firstMessage.getChatId()).thenReturn(1L);

    Update secondUpdate = mock(Update.class);
    Message secondMessage = mock(Message.class);
    when(secondMessage.getText()).thenReturn(DefaultBot.SECOND_REPLY_KEY_MESSAGE);
    when(secondMessage.getChatId()).thenReturn(1L);

    mockUser(firstUpdate, firstMessage, USER);
    mockUser(secondUpdate, secondMessage, USER);


    bot.consume(firstUpdate);
    bot.consume(secondUpdate);

    verify(silent, times(2)).send(anyString(), anyLong());
    verify(silent, times(1)).send("first reply answer", 1);
    verify(silent, times(1)).send("second reply answer", 1);
  }

  private void handlesAllUpdates(Consumer<Update> utilMethod) {
    Arrays.stream(Update.class.getMethods())
        // filter to all these methods of hasXXX (hasPoll, hasMessage, etc...)
        .filter(method -> method.getName().startsWith("has"))
        // Gotta filter out hashCode
        .filter(method -> method.getReturnType().getName().equals("boolean"))
        .forEach(method -> {
          Update update = mock(Update.class);
          try {
            // Mock the method and make sure it returns true so that it gets processed by the following method
            when(method.invoke(update)).thenReturn(true);
            // Call the function, throws an IllegalStateException if there's an update that can't be processed
            utilMethod.accept(update);
          } catch (IllegalStateException e) {
            throw new RuntimeException(
                format("Found an update variation that is not handled by the getChatId util method [%s]", method.getName()), e);
          } catch (NullPointerException | ReflectiveOperationException e) {
            // This is fine, the mock isn't complete and we're only
            // looking for IllegalStateExceptions thrown by the method
          }
        });
  }

  private void mockUser(Update update, Message message, User user) {
    when(update.hasMessage()).thenReturn(true);
    when(update.getMessage()).thenReturn(message);
    when(message.getFrom()).thenReturn(user);
  }

  private void mockAlternateUser(Update update, Message message, User user) {
    when(message.getFrom()).thenReturn(user);
    when(update.hasMessage()).thenReturn(true);
    when(update.getMessage()).thenReturn(message);
  }

  private Update mockBackupUpdate() {
    Update update = mock(Update.class);
    Message message = mock(Message.class);
    Message botMessage = mock(Message.class);
    Document document = mock(Document.class);

    when(document.getFileId()).thenReturn("FAKEFILEID");
    when(message.getFrom()).thenReturn(CREATOR);
    when(update.getMessage()).thenReturn(message);
    when(message.getDocument()).thenReturn(document);
    when(botMessage.getText()).thenReturn(RECOVERY_MESSAGE);
    when(message.isReply()).thenReturn(true);
    when(update.hasMessage()).thenReturn(true);
    when(message.hasDocument()).thenReturn(true);
    when(message.getReplyToMessage()).thenReturn(botMessage);
    when(message.getChatId()).thenReturn(GROUP_ID);
    return update;
  }

  private Object getDbBackup() {
    db.getSet(TEST).add(TEST);
    Object backup = db.backup();
    db.clear();
    return backup;
  }

  private java.io.File createBackupFile(Object backup) throws IOException {
    java.io.File backupFile = new java.io.File(TEST);
    BufferedWriter writer = Files.newWriter(backupFile, Charset.defaultCharset());
    writer.write(backup.toString());
    writer.flush();
    writer.close();
    return backupFile;
  }
}
