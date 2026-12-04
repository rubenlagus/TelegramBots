package org.telegram.telegrambots.meta.api.methods;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.BotFullInfo;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.exceptions.TelegramApiRequestException;

/**
 * @deprecated Use {@link GetMeFullInfo} instead.
 * @author Ruben Bermudez
 * @version 1.0
 * A simple method for testing your bot's auth token. Requires no parameters.
 * Returns full bot information.
 */
@Deprecated
@EqualsAndHashCode(callSuper = false)
@Getter
@Setter
@ToString
@AllArgsConstructor
@Builder
public class GetMe extends BotApiMethod<User> {
    public static final String PATH = "getme";

    @Override
    public String getMethod() {
        return PATH;
    }

    @Override
    public User deserializeResponse(String answer) throws TelegramApiRequestException {
        return deserializeResponse(answer, User.class);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public User deserializeResponse(String answer, Class<User> returnClass) throws TelegramApiRequestException {
        return super.deserializeResponse(answer, (Class<User>) (Class<?>) BotFullInfo.class);
    }
}
