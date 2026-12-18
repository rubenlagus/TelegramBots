package org.telegram.telegrambots.abilitybots.api.objects;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.MapMaker;
import org.telegram.telegrambots.abilitybots.api.bot.BaseAbilityBot;
import org.telegram.telegrambots.abilitybots.api.db.DBContext;
import org.telegram.telegrambots.abilitybots.api.util.AbilityUtils;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static com.google.common.collect.Lists.newArrayList;

/**
 * A reply consists of update conditionals and an action to be applied on the update.
 * <p>
 * If an update satisfies the {@link Reply#conditions} set by the reply, then it's safe to {@link Reply#actOn(BaseAbilityBot, Update)}.
 * Reply flows retain callback-key resolution between direct {@link #isOkFor(Update)} and {@link #actOn(BaseAbilityBot, Update)} calls
 * using the same update object; invoking {@link #conditions()} or {@link #action()} directly bypasses that scope.
 *
 * @author Abbas Abou Daya
 */
public class Reply {
  public final List<Predicate<Update>> conditions;
  public final BiConsumer<BaseAbilityBot, Update> action;
  private boolean statsEnabled;
  private String name;
  private DBContext replyFlowDb;
  private final ConcurrentMap<Update, AbilityUtils.ReplyFlowKeySnapshot> matchedReplyFlowKeys =
      new MapMaker().weakKeys().makeMap();

  Reply(List<Predicate<Update>> conditions, BiConsumer<BaseAbilityBot, Update> action) {
    this.conditions = ImmutableList.<Predicate<Update>>builder()
            .addAll(conditions)
            .build();
    this.action = action;
    statsEnabled = false;
  }

  Reply(List<Predicate<Update>> conditions, BiConsumer<BaseAbilityBot, Update> action, String name) {
    this(conditions, action);
    if (Objects.nonNull(name)) {
      enableStats(name);
    }
  }

  public static Reply of(BiConsumer<BaseAbilityBot, Update> action, List<Predicate<Update>> conditions) {
    return new Reply(conditions, action);
  }

  @SafeVarargs
  public static Reply of(BiConsumer<BaseAbilityBot, Update> action, Predicate<Update>... conditions) {
    return Reply.of(action, newArrayList(conditions));
  }

  public boolean isOkFor(Update update) {
    if (replyFlowDb != null && Flag.CALLBACK_QUERY.test(update)) {
      matchedReplyFlowKeys.remove(update);
      if (AbilityUtils.hasReplyFlowKeyScope(update)) {
        return matchesConditions(update);
      }
      try (AbilityUtils.ReplyFlowKeyScope ignored = AbilityUtils.pinReplyFlowKey(
          update, replyFlowDb, replyFlowDb.<Serializable, Integer>getMap(ReplyFlow.ReplyFlowBuilder.STATES))) {
        boolean matches = matchesConditions(update);
        if (matches) {
          AbilityUtils.ReplyFlowKeySnapshot snapshot = AbilityUtils.snapshotReplyFlowKey(update);
          if (snapshot != null) {
            matchedReplyFlowKeys.put(update, snapshot);
          }
        }
        return matches;
      }
    }
    return matchesConditions(update);
  }

  private boolean matchesConditions(Update update) {
    // The following variable is required to avoid bug #JDK-8044546
    BiFunction<Boolean, Predicate<Update>, Boolean> stateAnd = (state, cond) -> state && cond.test(update);
    return conditions.stream().reduce(true, stateAnd, Boolean::logicalAnd);
  }

  public void actOn(BaseAbilityBot bot, Update update) {
    if (replyFlowDb != null && Flag.CALLBACK_QUERY.test(update)) {
      if (AbilityUtils.hasReplyFlowKeyScope(update)) {
        matchedReplyFlowKeys.remove(update);
        action.accept(bot, update);
        return;
      }
      AbilityUtils.ReplyFlowKeySnapshot snapshot = matchedReplyFlowKeys.remove(update);
      if (snapshot != null) {
        try (AbilityUtils.ReplyFlowKeyScope ignored = AbilityUtils.restoreReplyFlowKey(update, snapshot)) {
          AbilityUtils.commitReplyFlowKey(update);
          action.accept(bot, update);
        }
        return;
      }
    }
    action.accept(bot, update);
  }

  void configureReplyFlow(DBContext db) {
    replyFlowDb = db;
  }

  public List<Predicate<Update>> conditions() {
    return conditions;
  }

  public BiConsumer<BaseAbilityBot, Update> action() {
    return action;
  }

  public Stream<Reply> stream(){
    return Stream.of(this);
  }

  public Reply enableStats(String name) {
    this.name = name;
    statsEnabled = true;
    return this;
  }

  public boolean statsEnabled() {
    return statsEnabled;
  }

  public String name() {
    return name;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;

    Reply reply = (Reply) o;
    return Objects.equals(conditions, reply.conditions) &&
        Objects.equals(action, reply.action);
  }

  @Override
  public int hashCode() {
    return Objects.hash(conditions, action);
  }

  @Override
  public String toString() {
    return MoreObjects.toStringHelper(this)
        .add("conditions", conditions)
        .add("action", action)
        .toString();
  }
}
