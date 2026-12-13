package org.telegram.telegrambots.abilitybots.api.objects;

import org.jetbrains.annotations.NotNull;
import org.telegram.telegrambots.abilitybots.api.bot.BaseAbilityBot;
import org.telegram.telegrambots.abilitybots.api.db.DBContext;
import org.telegram.telegrambots.abilitybots.api.util.AbilityUtils;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static com.google.common.collect.Lists.newArrayList;

public class ReplyFlow extends Reply {

  private final Set<Reply> nextReplies;
  private final Function<Update, Long> callbackQueryChatIdResolver;

  private ReplyFlow(List<Predicate<Update>> conditions, BiConsumer<BaseAbilityBot, Update> action,
                    Set<Reply> nextReplies, String name, Function<Update, Long> callbackQueryChatIdResolver) {
    super(conditions, action, name);
    this.nextReplies = nextReplies;
    this.callbackQueryChatIdResolver = callbackQueryChatIdResolver;
  }

  public static ReplyFlowBuilder builder(DBContext db) {
    return new ReplyFlowBuilder(db);
  }

  public static ReplyFlowBuilder builder(DBContext db, int id) {
    return new ReplyFlowBuilder(db, id);
  }

  public Set<Reply> nextReplies() {
    return nextReplies;
  }

  @Override
  public Stream<Reply> stream() {
    return Stream.concat(Stream.of(this), nextReplies.stream().flatMap(Reply::stream));
  }

  public static class ReplyFlowBuilder {
    public static final String STATES = "user_state_replies";
    private static AtomicInteger replyCounter = new AtomicInteger();
    private final DBContext db;
    private final int id;
    private List<Predicate<Update>> conds;
    private BiConsumer<BaseAbilityBot, Update> action;
    private Set<Reply> nextReplies;
    private String name;
    private Predicate<Update> validator;
    private BiConsumer<BaseAbilityBot, Update> failureAction;
    private Function<Update, Long> callbackQueryChatIdResolver;

    private ReplyFlowBuilder(DBContext db, int id) {
      conds = new ArrayList<>();
      nextReplies = new HashSet<>();
      this.db = db;
      this.id = id;
    }

    private ReplyFlowBuilder(DBContext db) {
      this(db, replyCounter.getAndIncrement());
    }

    public ReplyFlowBuilder action(BiConsumer<BaseAbilityBot, Update> action) {
      this.action = action;
      return this;
    }

    /**
     * This is validation step of the flow
     * <p>
     * Executes by the folloiwng steps {@code onlyIf} -> {@code validate} -> {@code action}
     * </p>
     * <p>
     * Behavior:
     * <ul>
     * <li>If {@code validator} returns {@code true}:  flow proceeds normally (executes main action, updates state).</li>
     * <li>If {@code validator} returns {@code false}: The {@code failureAction} is executed, the main action is skipped,
     * and the user's state remains unchanged (it is <b>NOT</b> updated to the new state ID).</li>
     * </ul>
     * </p>
     *
     * @param validator     a predicate to check the update (like verifying a password).
     * @param failureAction the callback to execute if validation fails (like sending an error message to the user).
     * @return current {@link ReplyFlowBuilder} instance for chaining
     */
    public ReplyFlowBuilder validate(Predicate<Update> validator, BiConsumer<BaseAbilityBot, Update> failureAction) {
      this.validator = validator;
      this.failureAction = failureAction;
      return this;
    }

    public ReplyFlowBuilder enableStats(String name) {
      this.name = name;
      return this;
    }

    public ReplyFlowBuilder onlyIf(Predicate<Update> pred) {
      conds.add(pred);
      return this;
    }

    /**
     * Supplies a secure mapping for inline-only callback queries that cannot otherwise be correlated to a chat.
     * The resolver must return a chat ID only when the application can reliably identify the originating chat.
     *
     * @param resolver callback query to originating chat ID resolver
     * @return current {@link ReplyFlowBuilder} instance for chaining
     */
    public ReplyFlowBuilder callbackQueryChatIdResolver(Function<Update, Long> resolver) {
      this.callbackQueryChatIdResolver = resolver;
      return this;
    }

    public ReplyFlowBuilder next(Reply nextReply) {
      List<Predicate<Update>> statefulConditions = toStateful(nextReply.conditions(),
          () -> callbackQueryChatIdResolver);
      BiConsumer<BaseAbilityBot, Update> statefulAction = nextReply.action().andThen((unused, upd) -> {
        AbilityUtils.migrateReplyFlowKeyToMessageChat(upd, db, db.getMap(STATES));
        Serializable stateKey = stateKey(upd, id);
        if (stateKey != null) {
          Map<Serializable, Integer> states = db.getMap(STATES);
          states.remove(stateKey);
          AbilityUtils.cleanupReplyFlowChatInstanceKeys(db, states);
        }
      });

      Reply statefulReply = new Reply(statefulConditions, statefulAction, nextReply.name());
      statefulReply.configureReplyFlow(db);
      nextReplies.add(statefulReply);
      return this;
    }

    public ReplyFlowBuilder next(ReplyFlow nextReplyFlow) {
      List<Predicate<Update>> statefulConditions = toStateful(nextReplyFlow.conditions(),
          () -> callbackQueryChatIdResolver != null
              ? callbackQueryChatIdResolver : nextReplyFlow.callbackQueryChatIdResolver);

      ReplyFlow statefulReplyFlow = new ReplyFlow(statefulConditions, nextReplyFlow.action(), nextReplyFlow.nextReplies(),
          nextReplyFlow.name(), nextReplyFlow.callbackQueryChatIdResolver);
      statefulReplyFlow.configureReplyFlow(db);
      nextReplies.add(statefulReplyFlow);
      return this;
    }

    public ReplyFlow build() {
      if (action == null)
        action = (bot, upd) -> {};

      BiConsumer<BaseAbilityBot, Update> stateTransition;
      if (nextReplies.size() > 0) {
         stateTransition = (bot, upd) -> {
          AbilityUtils.migrateReplyFlowKeyToMessageChat(upd, db, db.getMap(STATES));
          Serializable stateKey = stateKey(upd, id);
          if (stateKey == null) {
            stateKey = stateKey(upd);
          }
          if (stateKey != null) {
            Map<Serializable, Integer> states = db.getMap(STATES);
            states.put(stateKey, id);
            stateKey(upd);
            AbilityUtils.pinReplyFlowKey(upd, stateKey);
            AbilityUtils.commitReplyFlowChatInstanceAssociation(upd, stateKey);
            AbilityUtils.cleanupReplyFlowChatInstanceKeys(db, states);
          }
        };
      } else {
        stateTransition = (bot, upd) -> {
          AbilityUtils.migrateReplyFlowKeyToMessageChat(upd, db, db.getMap(STATES));
          Serializable stateKey = stateKey(upd, id);
          if (stateKey == null) {
            stateKey = stateKey(upd);
          }
          if (stateKey != null) {
            Map<Serializable, Integer> states = db.getMap(STATES);
            states.remove(stateKey);
            AbilityUtils.cleanupReplyFlowChatInstanceKeys(db, states);
          }
        };
      }

      List<Predicate<Update>> flowConditions = new ArrayList<>(conds);
      if (!nextReplies.isEmpty()) {
        flowConditions.add(upd -> stateKey(upd) != null);
      }

      BiConsumer<BaseAbilityBot, Update> statefulAction = (bot, upd) -> {
        if (nextReplies.size() > 0 && stateKey(upd) == null) {
          return;
        }
        if (validator == null || validator.test(upd)) {
          action.accept(bot, upd);
          stateTransition.accept(bot, upd);
        } else {
          if (failureAction != null) {
            failureAction.accept(bot, upd);
          }
        }
      };

      ReplyFlow replyFlow = new ReplyFlow(flowConditions, statefulAction, nextReplies, name, callbackQueryChatIdResolver);
      replyFlow.configureReplyFlow(db);
      return replyFlow;
    }

    @NotNull
    private List<Predicate<Update>> toStateful(List<Predicate<Update>> conditions) {
      return toStateful(conditions, () -> callbackQueryChatIdResolver);
    }

    @NotNull
    private List<Predicate<Update>> toStateful(List<Predicate<Update>> conditions,
                                                Supplier<Function<Update, Long>> resolverSupplier) {
      List<Predicate<Update>> statefulConditions = newArrayList(conditions);
      statefulConditions.add(0, upd -> {
        Serializable stateKey = stateKey(upd, id, resolverSupplier.get());
        if (stateKey == null) {
          return false;
        }
        int stateId = db.<Serializable, Integer>getMap(STATES).getOrDefault(stateKey, -1);
        return id == stateId;
      });
      return statefulConditions;
    }

    private Serializable stateKey(Update update) {
      return AbilityUtils.getReplyFlowKey(update, db, db.<Serializable, Integer>getMap(STATES), null,
          callbackQueryChatIdResolver);
    }

    private Serializable stateKey(Update update, int expectedStateId) {
      return stateKey(update, expectedStateId, callbackQueryChatIdResolver);
    }

    private Serializable stateKey(Update update, int expectedStateId, Function<Update, Long> resolver) {
      return AbilityUtils.getReplyFlowKey(update, db, db.<Serializable, Integer>getMap(STATES), expectedStateId, resolver);
    }
  }
}
