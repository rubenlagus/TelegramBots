package org.telegram.telegrambots.meta.api.objects.inlinequery.inputmessagecontent;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.methods.AnswerInlineQuery;
import org.telegram.telegrambots.meta.api.objects.inlinequery.result.InlineQueryResultArticle;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaDocument;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockDocument;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockExpandableBlockQuotation;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockPhoto;
import org.telegram.telegrambots.meta.api.objects.richtext.InputRichMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.File;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Ruben Bermudez
 * @version 10.1
 */
public class TestInputRichMessageContent {
    private JsonMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new JsonMapper();
    }

    @Test
    public void testInputRichMessageContentValidation() {
        InputRichMessage richMessage = InputRichMessage.builder()
                .html("<p>Hello</p>")
                .build();
        InputRichMessageContent content = InputRichMessageContent.builder()
                .richMessage(richMessage)
                .build();

        assertDoesNotThrow(content::validate);
    }

    @Test
    public void testNestedRichMessageValidationPropagatesThroughInlineResults() {
        InputRichBlockDocument invalidDocument = InputRichBlockDocument.builder()
                .document(new InputMediaDocument(""))
                .build();
        InputRichMessage richMessage = InputRichMessage.builder()
                .blocks(List.of(InputRichBlockExpandableBlockQuotation.builder()
                        .blocks(List.of(invalidDocument))
                        .build()))
                .build();
        InputRichMessageContent content = InputRichMessageContent.builder().richMessage(richMessage).build();
        InlineQueryResultArticle article = InlineQueryResultArticle.builder()
                .id("result")
                .title("Result")
                .inputMessageContent(content)
                .build();
        AnswerInlineQuery answer = AnswerInlineQuery.builder()
                .inlineQueryId("query")
                .results(List.of(article))
                .build();

        assertThrows(TelegramApiValidationException.class, content::validate);
        assertThrows(TelegramApiValidationException.class, answer::validate);
    }

    @Test
    public void testInlineRichMessageRejectsNestedFileUploads() {
        InputRichMessage richMessage = InputRichMessage.builder()
                .blocks(List.of(InputRichBlockExpandableBlockQuotation.builder()
                        .blocks(List.of(InputRichBlockPhoto.builder()
                                .photo(new InputMediaPhoto(new File("photo.jpg"), "photo"))
                                .build()))
                        .build()))
                .build();
        InputRichMessageContent content = InputRichMessageContent.builder().richMessage(richMessage).build();
        InlineQueryResultArticle article = InlineQueryResultArticle.builder()
                .id("result")
                .title("Result")
                .inputMessageContent(content)
                .build();
        AnswerInlineQuery answer = AnswerInlineQuery.builder()
                .inlineQueryId("query")
                .results(List.of(article))
                .build();

        assertThrows(TelegramApiValidationException.class, content::validate);
        assertThrows(TelegramApiValidationException.class, answer::validate);

        InputRichMessage attachReference = InputRichMessage.builder()
                .blocks(List.of(InputRichBlockExpandableBlockQuotation.builder()
                        .blocks(List.of(InputRichBlockPhoto.builder()
                                .photo(new InputMediaPhoto("attach://photo"))
                                .build()))
                        .build()))
                .build();
        InputRichMessageContent attachContent = InputRichMessageContent.builder()
                .richMessage(attachReference)
                .build();
        assertThrows(TelegramApiValidationException.class, attachContent::validate);
    }

    @Test
    public void testTopLevelNullRichBlockUsesValidationException() {
        InputRichMessage richMessage = InputRichMessage.builder()
                .blocks(Collections.singletonList(null))
                .build();
        InputRichMessageContent content = InputRichMessageContent.builder().richMessage(richMessage).build();

        assertThrows(TelegramApiValidationException.class, richMessage::validate);
        assertThrows(TelegramApiValidationException.class, content::validate);
    }

    @Test
    public void testInputRichMessageContentNullRichMessageThrowsNPE() {
        InputRichMessageContent content = InputRichMessageContent.builder()
                .richMessage(InputRichMessage.builder().html("<p>Hello</p>").build())
                .build();

        assertThrows(NullPointerException.class, () -> content.setRichMessage(null));
    }

    @Test
    public void testInputRichMessageContentRichMessageField() {
        InputRichMessage richMessage = InputRichMessage.builder()
                .markdown("**Hello**")
                .build();
        InputRichMessageContent content = InputRichMessageContent.builder()
                .richMessage(richMessage)
                .build();

        assertEquals(richMessage, content.getRichMessage());
    }

    @Test
    public void testInputRichMessageContentDeserializesViaInputMessageContent() throws IOException {
        InputRichMessage richMessage = InputRichMessage.builder()
                .html("<p>Hello</p>")
                .build();
        InputRichMessageContent original = InputRichMessageContent.builder()
                .richMessage(richMessage)
                .build();

        String json = mapper.writeValueAsString(original);
        InputMessageContent deserialized = mapper.readValue(json, InputMessageContent.class);

        assertInstanceOf(InputRichMessageContent.class, deserialized);
        assertEquals(original, deserialized);
    }
}
