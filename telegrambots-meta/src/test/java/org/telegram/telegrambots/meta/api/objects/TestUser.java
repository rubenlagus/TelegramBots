package org.telegram.telegrambots.meta.api.objects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Ruben Bermudez
 * @version 9.4
 */
@SuppressWarnings("removal")
public class TestUser {

    @Test
    public void testUserWithAllowsUsersToCreateTopics() {
        User user = User.builder()
                .id(12345L)
                .firstName("Test")
                .isBot(true)
                .allowsUsersToCreateTopics(true)
                .build();

        assertNotNull(user);
        assertEquals(12345L, user.getId());
        assertEquals("Test", user.getFirstName());
        assertTrue(user.getIsBot());
        assertTrue(user.getAllowsUsersToCreateTopics());
    }

    @Test
    public void testUserBuilderWithAllFields() {
        User user = User.builder()
                .id(12345L)
                .firstName("Test")
                .lastName("Bot")
                .userName("testbot")
                .isBot(true)
                .languageCode("en")
                .canJoinGroups(true)
                .canReadAllGroupMessages(false)
                .supportInlineQueries(true)
                .isPremium(false)
                .addedToAttachmentMenu(false)
                .canConnectToBusiness(true)
                .hasMainWebApp(false)
                .hasTopicsEnabled(true)
                .allowsUsersToCreateTopics(true)
                .canManageBots(true)
                .build();

        assertEquals(12345L, user.getId());
        assertEquals("Test", user.getFirstName());
        assertEquals("Bot", user.getLastName());
        assertEquals("testbot", user.getUserName());
        assertTrue(user.getIsBot());
        assertEquals("en", user.getLanguageCode());
        assertTrue(user.getCanJoinGroups());
        assertTrue(user.getSupportInlineQueries());
        assertTrue(user.getCanConnectToBusiness());
        assertTrue(user.getHasTopicsEnabled());
        assertTrue(user.getAllowsUsersToCreateTopics());
        assertTrue(user.getCanManageBots());
    }

    @Test
    public void testUserSupportsJoinRequestQueries() {
        User user = User.builder()
                .id(12345L)
                .firstName("TestBot")
                .isBot(true)
                .supportsJoinRequestQueries(true)
                .build();

        assertTrue(user.getSupportsJoinRequestQueries());
    }

    @Test
    public void testUserSupportsJoinRequestQueriesNullByDefault() {
        User user = User.builder()
                .id(12345L)
                .firstName("TestBot")
                .isBot(true)
                .build();

        assertNull(user.getSupportsJoinRequestQueries());
    }

    @Test
    public void testLegacyUserConstructorAndBuilderRemainAvailable() {
        User user = new User(12345L, "Test", true, "Bot", "testbot", "en", true, false, true,
                false, false, true, false, true, true, true, true, true);
        User builtUser = User.builder()
                .id(12345L)
                .firstName("Test")
                .isBot(true)
                .canJoinGroups(true)
                .supportInlineQueries(true)
                .build();

        assertTrue(user.getCanJoinGroups());
        assertTrue(user.getSupportInlineQueries());
        assertTrue(builtUser.getCanJoinGroups());
        assertTrue(builtUser.getSupportInlineQueries());
    }

    @Test
    public void testDeprecatedUserSettingsAreAvailableWithoutDeprecationOnBotFullInfo() throws Exception {
        assertTrue(User.class.getMethod("getCanJoinGroups").isAnnotationPresent(Deprecated.class));
        assertTrue(User.class.getMethod("setCanJoinGroups", Boolean.class).isAnnotationPresent(Deprecated.class));
        assertTrue(User.UserBuilder.class.getMethod("canJoinGroups", Boolean.class).isAnnotationPresent(Deprecated.class));
        assertFalse(User.class.getMethod("getCanJoinGroups").getAnnotation(Deprecated.class).forRemoval());
        assertFalse(User.class.getMethod("setCanJoinGroups", Boolean.class).getAnnotation(Deprecated.class).forRemoval());
        assertFalse(User.UserBuilder.class.getMethod("canJoinGroups", Boolean.class)
                .getAnnotation(Deprecated.class).forRemoval());
        assertFalse(BotFullInfo.class.getMethod("getCanJoinGroups").isAnnotationPresent(Deprecated.class));
        assertFalse(BotFullInfo.class.getMethod("setCanJoinGroups", Boolean.class).isAnnotationPresent(Deprecated.class));
        assertFalse(BotFullInfo.BotFullInfoBuilder.class.getMethod("canJoinGroups", Boolean.class).isAnnotationPresent(Deprecated.class));
        assertFalse(BotFullInfo.class.getMethod("getSupportsInlineQueries").isAnnotationPresent(Deprecated.class));
        assertFalse(BotFullInfo.BotFullInfoBuilder.class.getMethod("supportsInlineQueries", Boolean.class).isAnnotationPresent(Deprecated.class));

        BotFullInfo botFullInfo = BotFullInfo.builder()
                .id(12345L)
                .firstName("Test")
                .isBot(true)
                .canJoinGroups(true)
                .supportsInlineQueries(true)
                .build();
        assertTrue(botFullInfo.getCanJoinGroups());
        assertTrue(botFullInfo.getSupportsInlineQueries());
    }
}
