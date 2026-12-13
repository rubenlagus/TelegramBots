package org.telegram.telegrambots.meta.api.objects.richtext;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.methods.send.SendRichMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendRichMessageDraft;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.LoginUrl;
import org.telegram.telegrambots.meta.api.objects.MessageEntity;
import org.telegram.telegrambots.meta.api.objects.inlinequery.inputmessagecontent.InputRichMessageContent;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaAudio;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaLocation;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVideo;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVoiceNote;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockAudio;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockBlockQuotation;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockButtons;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockDetails;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockExpandableBlockQuotation;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockCollage;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockFooter;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockPhoto;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockParagraph;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockPreformatted;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockPullQuotation;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockSectionHeading;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockSlideshow;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockTable;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockThinking;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockVideo;
import org.telegram.telegrambots.meta.api.objects.richblock.RichBlockCaption;
import org.telegram.telegrambots.meta.api.objects.richblock.RichBlockTableCell;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.File;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Ruben Bermudez
 * @version 10.1
 */
public class TestInputRichMessage {

    @Test
    public void testInputRichMessageWithHtml() {
        InputRichMessage message = InputRichMessage.builder()
                .html("<p>Hello</p>")
                .build();

        assertEquals("<p>Hello</p>", message.getHtml());
        assertNull(message.getMarkdown());
    }

    @Test
    public void testInputRichMessageWithMarkdown() {
        InputRichMessage message = InputRichMessage.builder()
                .markdown("**Hello**")
                .build();

        assertEquals("**Hello**", message.getMarkdown());
        assertNull(message.getHtml());
    }

    @Test
    public void testInputRichMessageWithIsRtl() {
        InputRichMessage message = InputRichMessage.builder()
                .html("<p>مرحبا</p>")
                .isRtl(true)
                .build();

        assertEquals("<p>مرحبا</p>", message.getHtml());
        assertTrue(message.getIsRtl());
    }

    @Test
    public void testInputRichMessageWithSkipEntityDetection() {
        InputRichMessage message = InputRichMessage.builder()
                .html("<p>https://example.com</p>")
                .skipEntityDetection(true)
                .build();

        assertTrue(message.getSkipEntityDetection());
    }

    @Test
    public void testInputRichMessageOptionalFieldsAreNull() {
        InputRichMessage message = InputRichMessage.builder()
                .html("<p>Hello</p>")
                .build();

        assertNull(message.getIsRtl());
        assertNull(message.getSkipEntityDetection());
    }

    @Test
    public void testInputRichMessageDefaultConstructor() {
        InputRichMessage message = new InputRichMessage();

        assertNull(message.getHtml());
        assertNull(message.getMarkdown());
        assertNull(message.getIsRtl());
        assertNull(message.getSkipEntityDetection());
    }

    @Test
    public void testValidateWithHtmlPasses() {
        InputRichMessage message = InputRichMessage.builder()
                .html("<p>Hello</p>")
                .build();

        assertDoesNotThrow(message::validate);
    }

    @Test
    public void testValidateWithMarkdownPasses() {
        InputRichMessage message = InputRichMessage.builder()
                .markdown("**Hello**")
                .build();

        assertDoesNotThrow(message::validate);
    }

    @Test
    public void testValidateWithNeitherHtmlNorMarkdownThrows() {
        InputRichMessage message = new InputRichMessage();

        TelegramApiValidationException ex = assertThrows(TelegramApiValidationException.class, message::validate);
        assertEquals("Exactly one of html, markdown or blocks parameter must be provided", ex.getMessage());
    }

    @Test
    public void testValidateWithBothHtmlAndMarkdownThrows() {
        InputRichMessage message = InputRichMessage.builder()
                .html("<p>Hello</p>")
                .markdown("**Hello**")
                .build();

        TelegramApiValidationException ex = assertThrows(TelegramApiValidationException.class, message::validate);
        assertEquals("Only one of html, markdown or blocks parameter can be provided", ex.getMessage());
    }

    @Test
    public void testValidateWithEmptyHtmlThrows() {
        InputRichMessage message = InputRichMessage.builder()
                .html("")
                .build();

        TelegramApiValidationException ex = assertThrows(TelegramApiValidationException.class, message::validate);
        assertTrue(ex.getMessage().contains("Exactly one of html, markdown or blocks"));
    }

    @Test
    public void testValidateWithOnlyBlocksDoesNotThrow() {
        InputRichMessage message = InputRichMessage.builder()
                .blocks(List.of(new InputRichBlockParagraph(new RichTextPlain("Hello"))))
                .build();

        assertDoesNotThrow(message::validate);
    }

    @Test
    public void testValidateWithBlocksAndHtmlThrows() {
        InputRichMessage message = InputRichMessage.builder()
                .html("<p>Hello</p>")
                .blocks(List.of(new InputRichBlockParagraph(new RichTextPlain("Hello"))))
                .build();

        TelegramApiValidationException ex = assertThrows(TelegramApiValidationException.class, message::validate);
        assertEquals("Only one of html, markdown or blocks parameter can be provided", ex.getMessage());
    }

    @Test
    public void testEmptyAlternativeFormatDoesNotConflictWithNonEmptyBlocks() {
        InputRichMessage message = InputRichMessage.builder()
                .html("")
                .markdown("")
                .blocks(List.of(new InputRichBlockParagraph(new RichTextPlain("Hello"))))
                .build();

        assertDoesNotThrow(message::validate);
        JsonNode json = new JsonMapper().valueToTree(message);
        assertFalse(json.has("html"));
        assertFalse(json.has("markdown"));
        assertTrue(json.has("blocks"));
        assertThrows(TelegramApiValidationException.class,
                () -> InputRichMessage.builder().html("").build().validate());
    }

    @Test
    public void testValidateAcceptsVoiceNoteMedia() {
        InputRichMessage message = InputRichMessage.builder()
                .html("<img src=\"tg://voice_note?id=voice\">")
                .media(List.of(new InputRichMessageMedia("voice", new InputMediaVoiceNote("voice-file-id"))))
                .build();

        assertDoesNotThrow(message::validate);
    }

    @Test
    public void testValidateRejectsDuplicateMediaIds() {
        InputRichMessage message = InputRichMessage.builder()
                .html("<img src=\"tg://photo?id=photo\">")
                .media(List.of(
                        new InputRichMessageMedia("photo", new InputMediaPhoto("photo-file-id")),
                        new InputRichMessageMedia("photo", new InputMediaPhoto("another-photo-file-id"))))
                .build();

        assertThrows(TelegramApiValidationException.class, message::validate);
    }

    @Test
    public void testValidateFindsButtonsNestedInFormattingAndBlockTextFields() {
        RichTextButton invalidButton = RichTextButton.builder()
                .button(org.telegram.telegrambots.meta.api.objects.richtext.RichMessageButton.builder()
                        .text(new RichTextPlain("Button")).build())
                .build();
        List<InputRichMessage> messages = List.of(
                InputRichMessage.builder().blocks(List.of(new InputRichBlockParagraph(
                        new RichTextBold(invalidButton)))).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockDetails.builder()
                        .summary(invalidButton)
                        .blocks(List.of(new InputRichBlockParagraph(new RichTextPlain("Details"))))
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockPhoto.builder()
                        .photo(new InputMediaPhoto("photo-file-id"))
                        .caption(RichBlockCaption.builder().text(invalidButton).build())
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockBlockQuotation.builder()
                        .blocks(List.of(new InputRichBlockParagraph(new RichTextPlain("Quote"))))
                        .credit(invalidButton)
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockExpandableBlockQuotation.builder()
                        .blocks(List.of(new InputRichBlockSectionHeading(invalidButton, 1)))
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockExpandableBlockQuotation.builder()
                        .blocks(List.of(InputRichBlockFooter.builder().text(invalidButton).build()))
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockExpandableBlockQuotation.builder()
                        .blocks(List.of(InputRichBlockPreformatted.builder().text(invalidButton).build()))
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockExpandableBlockQuotation.builder()
                        .blocks(List.of(InputRichBlockPullQuotation.builder().text(invalidButton).build()))
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockExpandableBlockQuotation.builder()
                        .blocks(List.of(InputRichBlockThinking.builder().text(invalidButton).build()))
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockTable.builder()
                        .cells(List.of(List.of(RichBlockTableCell.builder()
                                .text(invalidButton).align("left").valign("top").build())))
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockTable.builder()
                        .cells(List.of(List.of(RichBlockTableCell.builder()
                                .text(new RichTextPlain("Cell")).align("left").valign("top").build())))
                        .caption(invalidButton)
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockCollage.builder()
                        .blocks(List.of(new InputRichBlockParagraph(new RichTextPlain("Photo"))))
                        .caption(RichBlockCaption.builder().text(invalidButton).build())
                        .build())).build(),
                InputRichMessage.builder().blocks(List.of(InputRichBlockSlideshow.builder()
                        .blocks(List.of(new InputRichBlockParagraph(new RichTextPlain("Photo"))))
                        .caption(RichBlockCaption.builder()
                                .text(new RichTextPlain("Caption")).credit(invalidButton).build())
                        .build())).build());

        for (InputRichMessage message : messages) {
            assertThrows(TelegramApiValidationException.class, message::validate);
        }
    }

    @Test
    public void testButtonValidationRejectsInvalidTextUrlAndLoginUsername() {
        RichMessageButton invalidText = RichMessageButton.builder()
                        .text(new RichTextBold(new RichTextPlain("Button")))
                        .callbackData("callback")
                        .build();
        RichMessageButton invalidUrl = RichMessageButton.builder()
                        .text(new RichTextPlain("Button"))
                        .url("ftp://example.com")
                        .build();
        RichMessageButton emptyUrl = RichMessageButton.builder()
                .text(new RichTextPlain("Button"))
                .url("")
                .build();
        RichMessageButton invalidLoginUrl = RichMessageButton.builder()
                        .text(new RichTextPlain("Button"))
                        .loginUrl(LoginUrl.builder().url("https://example.com").botUsername("other_bot").build())
                        .build();

        assertThrows(TelegramApiValidationException.class, invalidText::validate);
        assertThrows(TelegramApiValidationException.class, invalidUrl::validate);
        assertThrows(TelegramApiValidationException.class, emptyUrl::validate);
        assertThrows(TelegramApiValidationException.class, invalidLoginUrl::validate);
    }

    @Test
    public void testInlineRichMessageAcceptsRemoteMediaMarkupInHtml() {
        InputRichMessageContent content = InputRichMessageContent.builder()
                .richMessage(InputRichMessage.builder().html("<img src=\"https://example.com/photo.jpg\">").build())
                .build();

        assertDoesNotThrow(content::validate);
    }

    @Test
    public void testInlineRichMessageAcceptsRemoteMediaMarkupInMarkdown() {
        InputRichMessageContent content = InputRichMessageContent.builder()
                .richMessage(InputRichMessage.builder().markdown("![photo](https://example.com/photo.jpg)").build())
                .build();

        assertDoesNotThrow(content::validate);
    }

    @Test
    public void testInlineRichMessageAcceptsDocumentAndHtmlMediaMarkup() {
        InputRichMessageContent htmlContent = InputRichMessageContent.builder()
                .richMessage(InputRichMessage.builder().html("<tg-document src=\"https://example.com/a.zip\">File</tg-document>").build())
                .build();
        InputRichMessageContent markdownContent = InputRichMessageContent.builder()
                .richMessage(InputRichMessage.builder().markdown("<tg-collage><img src=\"https://example.com/a.jpg\"></tg-collage>").build())
                .build();

        assertDoesNotThrow(htmlContent::validate);
        assertDoesNotThrow(markdownContent::validate);
    }

    @Test
    public void testInlineRichMessageAcceptsRemoteMediaExamplesInsideMarkdownCode() {
        InputRichMessageContent inlineCode = InputRichMessageContent.builder()
                .richMessage(InputRichMessage.builder().markdown("`![photo](https://example.com/photo.jpg)`").build())
                .build();
        InputRichMessageContent fencedCode = InputRichMessageContent.builder()
                .richMessage(InputRichMessage.builder()
                        .markdown("```html\n<tg-document src=\"https://example.com/a.zip\">File</tg-document>\n```")
                        .build())
                .build();

        assertDoesNotThrow(inlineCode::validate);
        assertDoesNotThrow(fencedCode::validate);
    }

    @Test
    public void testDraftAcceptsRemoteMediaMarkupInRichMessageHtml() {
        SendRichMessageDraft draft = SendRichMessageDraft.builder()
                .chatId(1L)
                .draftId(1)
                .richMessage(InputRichMessage.builder().html("<img src=\"https://example.com/photo.jpg\">").build())
                .build();

        assertDoesNotThrow(draft::validate);
    }

    @Test
    public void testDraftAcceptsRemoteDocumentMarkupInRichMessageMarkdown() {
        SendRichMessageDraft draft = SendRichMessageDraft.builder()
                .chatId(1L)
                .draftId(1)
                .richMessage(InputRichMessage.builder()
                        .markdown("<tg-document src=\"https://example.com/a.zip\">File</tg-document>")
                        .build())
                .build();

        assertDoesNotThrow(draft::validate);
    }

    @Test
    public void testDraftRejectsDirectMediaUploadsInNestedBlocks() {
        SendRichMessageDraft draft = SendRichMessageDraft.builder()
                .chatId(1L)
                .draftId(1)
                .richMessage(InputRichMessage.builder().blocks(List.of(InputRichBlockExpandableBlockQuotation.builder()
                        .blocks(List.of(InputRichBlockPhoto.builder()
                                .photo(new InputMediaPhoto(new File("photo.jpg"), "photo"))
                                .build()))
                        .build())).build())
                .build();

        assertThrows(TelegramApiValidationException.class, draft::validate);
    }

    @Test
    public void testValidateRejectsInvalidMessageMediaEntries() {
        InputRichMessage nullMedia = InputRichMessage.builder().html("text")
                .media(Collections.singletonList(null)).build();
        InputRichMessage invalidMedia = InputRichMessage.builder().html("text")
                .media(List.of(new InputRichMessageMedia("bad id", new InputMediaPhoto("")))).build();

        assertThrows(TelegramApiValidationException.class, nullMedia::validate);
        assertThrows(TelegramApiValidationException.class, invalidMedia::validate);
    }

    @Test
    public void testValidateInlineRichMessageRejectsFileUploadsInNestedBlocks() {
        InputRichMessage message = InputRichMessage.builder()
                .blocks(List.of(InputRichBlockExpandableBlockQuotation.builder()
                        .blocks(List.of(InputRichBlockPhoto.builder()
                                .photo(new InputMediaPhoto(new File("photo.jpg"), "photo"))
                                .build()))
                        .build()))
                .build();

        InputRichMessageContent content = InputRichMessageContent.builder().richMessage(message).build();
        assertThrows(TelegramApiValidationException.class, content::validate);
    }

    @Test
    public void testValidateRejectsButtonsWithoutExactlyOneActionAndInvalidAlignment() {
        InputRichBlockButtons noAction = InputRichBlockButtons.builder()
                .buttons(List.of(RichMessageButton.builder().text(new RichTextPlain("Button")).build()))
                .build();
        InputRichBlockButtons multipleActions = InputRichBlockButtons.builder()
                .buttons(List.of(RichMessageButton.builder().text(new RichTextPlain("Button"))
                        .url("https://example.com").callbackData("callback").build()))
                .build();
        InputRichBlockButtons badAlignment = InputRichBlockButtons.builder()
                .buttons(List.of(RichMessageButton.builder().text(new RichTextPlain("Button"))
                        .callbackData("callback").build()))
                .align("middle")
                .build();

        assertThrows(TelegramApiValidationException.class, noAction::validate);
        assertThrows(TelegramApiValidationException.class, multipleActions::validate);
        assertThrows(TelegramApiValidationException.class, badAlignment::validate);
    }

    @Test
    public void testValidateIgnoresCaptionOptionsOnMessageMedia() {
        InputRichMessage message = InputRichMessage.builder()
                .html("text")
                .media(List.of(new InputRichMessageMedia("photo_1", InputMediaPhoto.builder()
                        .media("photo-file-id")
                        .parseMode("HTML")
                        .captionEntities(List.of(MessageEntity.builder().type("bold").offset(0).length(1).build()))
                        .build())))
                .build();

        assertDoesNotThrow(message::validate);
    }

    @Test
    public void testValidateInlineRichMessageRejectsUrlMediaAndNestedThumbnailUploads() {
        InputRichMessage urlMedia = InputRichMessage.builder()
                .blocks(List.of(InputRichBlockPhoto.builder()
                        .photo(new InputMediaPhoto("https://example.com/photo.jpg"))
                        .build()))
                .build();
        InputRichMessage thumbnailUpload = InputRichMessage.builder()
                .blocks(List.of(InputRichBlockAudio.builder()
                        .audio(InputMediaAudio.builder()
                                .media("audio-file-id")
                                .thumbnail(new InputFile(new File("thumbnail.jpg"), "thumbnail.jpg"))
                                .build())
                        .build()))
                .build();
        InputRichMessage urlVideoCover = InputRichMessage.builder()
                .blocks(List.of(InputRichBlockVideo.builder()
                        .video(InputMediaVideo.builder()
                                .media("video-file-id")
                                .cover(new InputFile("https://example.com/cover.jpg"))
                                .build())
                        .build()))
                .build();

        assertThrows(TelegramApiValidationException.class,
                () -> InputRichMessageContent.builder().richMessage(urlMedia).build().validate());
        assertThrows(TelegramApiValidationException.class,
                () -> InputRichMessageContent.builder().richMessage(thumbnailUpload).build().validate());
        assertThrows(TelegramApiValidationException.class,
                () -> InputRichMessageContent.builder().richMessage(urlVideoCover).build().validate());
    }

    @Test
    public void testValidateRejectsUnsupportedLocationMessageMedia() {
        InputRichMessage message = InputRichMessage.builder()
                .html("text")
                .media(List.of(new InputRichMessageMedia("location_1",
                        new InputMediaLocation(1.0, 2.0))))
                .build();

        assertThrows(TelegramApiValidationException.class, message::validate);
    }

    @Test
    public void testValidateNestedButtonsInParagraphsAndQuotationCredits() {
        RichTextButton invalidButton = new RichTextButton(
                RichMessageButton.builder().text(new RichTextPlain("Button")).build());
        InputRichBlockParagraph paragraph = InputRichBlockParagraph.builder().text(invalidButton).build();
        InputRichBlockExpandableBlockQuotation quotation = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(new InputRichBlockParagraph(new RichTextPlain("Quote"))))
                .credit(invalidButton)
                .build();

        assertThrows(TelegramApiValidationException.class, paragraph::validate);
        assertThrows(TelegramApiValidationException.class, quotation::validate);
    }

    @Test
    public void testValidateButtonCallbackDataByteLength() {
        RichMessageButton emptyCallback = RichMessageButton.builder()
                .text(new RichTextPlain("Button"))
                .callbackData("")
                .build();
        RichMessageButton oversizedCallback = RichMessageButton.builder()
                .text(new RichTextPlain("Button"))
                .callbackData("é".repeat(33))
                .build();
        RichMessageButton maximumCallback = RichMessageButton.builder()
                .text(new RichTextPlain("Button"))
                .callbackData("é".repeat(32))
                .build();

        assertThrows(TelegramApiValidationException.class, emptyCallback::validate);
        assertThrows(TelegramApiValidationException.class, oversizedCallback::validate);
        assertDoesNotThrow(maximumCallback::validate);
    }

    @Test
    public void testValidateWithEmptyBlocksThrows() {
        InputRichMessage message = InputRichMessage.builder()
                .blocks(List.of())
                .build();

        TelegramApiValidationException ex = assertThrows(TelegramApiValidationException.class, message::validate);
        assertEquals("Exactly one of html, markdown or blocks parameter must be provided", ex.getMessage());
    }

    @Test
    public void testSendRichMessageWithTableSerializesPlainCellTextAsBareString() throws Exception {
        // Issue #1599: a table whose cells hold RichTextBold(RichTextPlain(...)). Telegram rejected the
        // payload with "Can't parse PageBlockTableCell: Unsupported rich text type" because the plain
        // node was written as {"type":"plain","text":...} instead of a bare JSON string.
        InputRichBlockTable table = InputRichBlockTable.builder()
                .cells(List.of(
                        List.of(header("Иван")),
                        List.of(header("500"))
                ))
                .build();

        SendRichMessage sendRichMessage = SendRichMessage.builder()
                .chatId("12345")
                .richMessage(InputRichMessage.builder().blocks(List.of(table)).build())
                .build();

        assertDoesNotThrow(sendRichMessage::validate);

        JsonMapper mapper = new JsonMapper();
        String json = mapper.writeValueAsString(sendRichMessage);
        assertFalse(json.contains("\"plain\""), "plain is not a Bot API rich text type: " + json);
        JsonNode cells = mapper.readTree(json).at("/rich_message/blocks/0/cells");
        assertEquals(mapper.readTree(
                "{\"text\":{\"type\":\"bold\",\"text\":\"Иван\"},\"is_header\":true,\"align\":\"left\",\"valign\":\"middle\"}"),
                cells.at("/0/0"), json);
        assertEquals(mapper.readTree(
                "{\"text\":{\"type\":\"bold\",\"text\":\"500\"},\"is_header\":true,\"align\":\"left\",\"valign\":\"middle\"}"),
                cells.at("/1/0"), json);
    }

    private RichBlockTableCell header(String text) {
        return RichBlockTableCell.builder()
                .text(new RichTextBold(new RichTextPlain(text)))
                .isHeader(true)
                .align("left")
                .valign("middle")
                .build();
    }

    @Test
    public void testInputRichMessageWithMedia() {
        InputRichMessage message = InputRichMessage.builder()
                .html("<img src=\"tg://photo?id=pic1\"/>")
                .media(List.of(new InputRichMessageMedia("pic1", new InputMediaPhoto("fileId"))))
                .build();

        assertDoesNotThrow(message::validate);
        assertEquals(1, message.getMedia().size());
        assertEquals("pic1", message.getMedia().get(0).getId());
    }

    @Test
    public void testInlineRichMessageDoesNotParseMarkupForMediaReferences() {
        assertInlineRichMessageAllowed(InputRichMessage.builder()
                .markdown("![photo](https://example.com/photo.jpg)")
                .build());
        assertInlineRichMessageAllowed(InputRichMessage.builder()
                .markdown("![photo][remote]\n\n[remote]: https://example.com/photo.jpg")
                .build());
        assertInlineRichMessageAllowed(InputRichMessage.builder()
                .markdown("<tg-collage><img src='attach://photo'></tg-collage>")
                .build());
        assertInlineRichMessageAllowed(InputRichMessage.builder()
                .html("<img alt='photo' src=&#104;ttps://example.com/photo.jpg>")
                .build());
        assertInlineRichMessageAllowed(InputRichMessage.builder()
                .html("<video controls><source type='video/mp4' src=\"https&#58;//example.com/video.mp4\"></video>")
                .build());
    }

    @Test
    public void testInlineRichMessageAllowsEscapedAndCodeMediaExamples() {
        assertInlineRichMessageAllowed(InputRichMessage.builder()
                .markdown("\\![photo](https://example.com/photo.jpg)")
                .build());
        assertInlineRichMessageAllowed(InputRichMessage.builder()
                .markdown("`![photo](https://example.com/photo.jpg)`\n\n````\n<img src=\"https://example.com/photo.jpg\">\n````")
                .build());
        assertInlineRichMessageAllowed(InputRichMessage.builder()
                .html("<!-- <img src='https://example.com/photo.jpg'> -->&lt;img src='https://example.com/photo.jpg'&gt;")
                .build());
        assertInlineRichMessageAllowed(InputRichMessage.builder()
                .html("<div data-src='https://example.com/photo.jpg'>description</div>")
                .build());
        assertInlineRichMessageAllowed(InputRichMessage.builder()
                .html("<img src='tg://photo?id=pic1'>")
                .media(List.of(new InputRichMessageMedia("pic1", new InputMediaPhoto("fileId"))))
                .build());
    }

    private void assertInlineRichMessageAllowed(InputRichMessage message) {
        assertDoesNotThrow(() -> InputRichMessageContent.builder().richMessage(message).build().validate());
    }
}
