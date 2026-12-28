package org.telegram.telegrambots.longpolling;

import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import org.telegram.telegrambots.longpolling.interfaces.BackOff;
import org.telegram.telegrambots.longpolling.interfaces.BotSessionSupplier;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.util.DefaultGetUpdatesGenerator;
import org.telegram.telegrambots.longpolling.util.ExponentialBackOff;
import org.telegram.telegrambots.longpolling.util.TelegramOkHttpClientFactory;
import org.telegram.telegrambots.meta.TelegramUrl;
import org.telegram.telegrambots.meta.api.methods.updates.GetUpdates;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Application entry point for long polling bots.
 *
 * <p>Each registered bot gets its own {@link OkHttpClient} and {@link ScheduledExecutorService},
 * obtained from the corresponding {@link Supplier}s. Each {@code Supplier} must return a new
 * instance on every call: the produced resources are owned by the {@link BotSession} and are
 * released (shut down) when the bot is unregistered or the application is closed.</p>
 */
@Slf4j
public class TelegramBotsLongPollingApplication implements AutoCloseable {
    private final AtomicBoolean isAppRunning = new AtomicBoolean(true);

    private final Supplier<JsonMapper> jsonMapperSupplier;
    private final Supplier<OkHttpClient> okHttpClientCreator;
    private final Supplier<ScheduledExecutorService> executorSupplier;
    private final Supplier<BackOff> backOffSupplier;
    private final BotSessionSupplier botSessionSupplier;


    private final ConcurrentHashMap<String, BotSession> botSessions = new ConcurrentHashMap<>();

    public TelegramBotsLongPollingApplication() {
        this(JsonMapper::new);
    }

    public TelegramBotsLongPollingApplication(Supplier<JsonMapper> jsonMapperSupplier) {
        this(jsonMapperSupplier, new TelegramOkHttpClientFactory.DefaultOkHttpClientCreator());
    }

    public TelegramBotsLongPollingApplication(Supplier<JsonMapper> jsonMapperSupplier, Supplier<OkHttpClient> okHttpClientCreator) {
        this(jsonMapperSupplier, okHttpClientCreator, Executors::newSingleThreadScheduledExecutor);
    }

    public TelegramBotsLongPollingApplication(
            Supplier<JsonMapper> jsonMapperSupplier,
                                              Supplier<OkHttpClient> okHttpClientCreator,
                                              Supplier<ScheduledExecutorService> executorSupplier) {
        this(jsonMapperSupplier, okHttpClientCreator, executorSupplier, ExponentialBackOff::new);
    }

    public TelegramBotsLongPollingApplication(
            Supplier<JsonMapper> jsonMapperSupplier,
                                              Supplier<OkHttpClient> okHttpClientCreator,
                                              Supplier<ScheduledExecutorService> executorSupplier,
                                              Supplier<BackOff> backOffSupplier) {
        this(jsonMapperSupplier, okHttpClientCreator, executorSupplier, backOffSupplier, BotSession::new);
    }

    public TelegramBotsLongPollingApplication(
            Supplier<JsonMapper> jsonMapperSupplier,
                                              Supplier<OkHttpClient> okHttpClientCreator,
                                              Supplier<ScheduledExecutorService> executorSupplier,
                                              Supplier<BackOff> backOffSupplier,
                                              BotSessionSupplier botSessionSupplier) {
        this.jsonMapperSupplier = jsonMapperSupplier;
        this.okHttpClientCreator = okHttpClientCreator;
        this.executorSupplier = executorSupplier;
        this.backOffSupplier = backOffSupplier;
        this.botSessionSupplier = botSessionSupplier;
    }

    public BotSession registerBot(String botToken, LongPollingUpdateConsumer updatesConsumer) throws TelegramApiException {
        return registerBot(botToken, () -> TelegramUrl.DEFAULT_URL, new DefaultGetUpdatesGenerator(), updatesConsumer);
    }

    public BotSession registerBot(String botToken,
                                  Supplier<TelegramUrl> telegramUrlSupplier,
                                  Function<Integer, GetUpdates> getUpdatesGenerator,
                                  LongPollingUpdateConsumer updatesConsumer) throws TelegramApiException {
        return registerBot(botToken, telegramUrlSupplier, getUpdatesGenerator, updatesConsumer, botSessionSupplier);
    }

    public BotSession registerBot(String botToken,
                                  Supplier<TelegramUrl> telegramUrlSupplier,
                                  Function<Integer, GetUpdates> getUpdatesGenerator,
                                  LongPollingUpdateConsumer updatesConsumer,
                                  BotSessionSupplier botSessionSupplier) throws TelegramApiException {
        if (botSessions.containsKey(botToken)) {
            throw new TelegramApiException("Bot is already registered");
        } else {
            BotSession botSession = botSessionSupplier.get(
                    jsonMapperSupplier.get(),
                    okHttpClientCreator.get(),
                    executorSupplier.get(),
                    botToken,
                    telegramUrlSupplier,
                    getUpdatesGenerator,
                    backOffSupplier,
                    updatesConsumer
                    );
            botSessions.put(botToken, botSession);
            if (isAppRunning.get()) {
                botSession.start();
            }
            return botSession;
        }
    }

    public void unregisterBot(String botToken) throws TelegramApiException {
        if (botSessions.containsKey(botToken)) {
            BotSession botSession = botSessions.remove(botToken);
            botSession.close();
        } else {
            throw new TelegramApiException("Bot is not registered");
        }
    }

    public boolean isRunning() {
        return isAppRunning.get() && botSessions.values().stream().allMatch(BotSession::isRunning);
    }

    public void start() throws TelegramApiException {
        if (isAppRunning.get()) {
            throw new TelegramApiException("App is already running");
        }
        if (!botSessions.isEmpty() && botSessions.values().stream().allMatch(BotSession::isRunning)) {
            throw new TelegramApiException("All bots already running");
        }
        isAppRunning.set(true);
        for (BotSession botSession : botSessions.values()) {
            if (!botSession.isRunning()) {
                botSession.start();
            }
        }
    }

    public void stop() throws TelegramApiException {
        if (!isAppRunning.get()) {
            throw new TelegramApiException("App is not running");
        }
        if (!botSessions.isEmpty() && botSessions.values().stream().noneMatch(BotSession::isRunning)) {
            throw new TelegramApiException("All bots already stopped");
        }
        isAppRunning.set(false);
        for (BotSession botSession : botSessions.values()) {
            if (botSession.isRunning()) {
                botSession.stop();
            }
        }
    }

    @Override
    public void close() throws Exception {
        isAppRunning.set(false);
        for (BotSession botSession : botSessions.values()) {
            if (botSession != null) {
                botSession.close();
            }
        }
    }
}
