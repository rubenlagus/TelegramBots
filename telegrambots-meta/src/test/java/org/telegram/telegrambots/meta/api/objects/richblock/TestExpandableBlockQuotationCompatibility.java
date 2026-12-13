package org.telegram.telegrambots.meta.api.objects.richblock;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.LoginUrl;
import org.telegram.telegrambots.meta.api.objects.MessageEntity;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaDocument;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVideo;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextPlain;
import org.telegram.telegrambots.meta.api.objects.richtext.RichMessageButton;
import org.telegram.telegrambots.meta.compatibility.LegacyQuotationConstructorCalls;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("removal")
class TestExpandableBlockQuotationCompatibility {
    // Historical Java serialization streams produced from telegrambots-meta 10.4.0.
    private static final String LEGACY_INPUT_QUOTATION = "rO0ABXNyAFtvcmcudGVsZWdyYW0udGVsZWdyYW1ib3RzLm1ldGEuYXBpLm9iamVjdHMucmljaGJsb2NrLklucHV0UmljaEJsb2NrRXhwYW5kYWJsZUJsb2NrUXVvdGF0aW9uqzRoQg34JX0CAANMAAZjcmVkaXR0AD5Mb3JnL3RlbGVncmFtL3RlbGVncmFtYm90cy9tZXRhL2FwaS9vYmplY3RzL3JpY2h0ZXh0L1JpY2hUZXh0O0wABHRleHRxAH4AAUwABHR5cGV0ABJMamF2YS9sYW5nL1N0cmluZzt4cHNyAEFvcmcudGVsZWdyYW0udGVsZWdyYW1ib3RzLm1ldGEuYXBpLm9iamVjdHMucmljaHRleHQuUmljaFRleHRQbGFpbnwuoYK1r0StAgACTAAEdGV4dHEAfgACTAAEdHlwZXEAfgACeHB0AAxJbnB1dCBjcmVkaXR0AAVwbGFpbnNxAH4ABHQADExlZ2FjeSBpbnB1dHEAfgAHdAAVZXhwYW5kYWJsZV9ibG9ja3F1b3Rl";
    private static final String LEGACY_RICH_QUOTATION = "rO0ABXNyAFZvcmcudGVsZWdyYW0udGVsZWdyYW1ib3RzLm1ldGEuYXBpLm9iamVjdHMucmljaGJsb2NrLlJpY2hCbG9ja0V4cGFuZGFibGVCbG9ja1F1b3RhdGlvbi/tAO0vX8GaAgADTAAGY3JlZGl0dAA+TG9yZy90ZWxlZ3JhbS90ZWxlZ3JhbWJvdHMvbWV0YS9hcGkvb2JqZWN0cy9yaWNodGV4dC9SaWNoVGV4dDtMAAR0ZXh0cQB+AAFMAAR0eXBldAASTGphdmEvbGFuZy9TdHJpbmc7eHBzcgBBb3JnLnRlbGVncmFtLnRlbGVncmFtYm90cy5tZXRhLmFwaS5vYmplY3RzLnJpY2h0ZXh0LlJpY2hUZXh0UGxhaW58LqGCta9ErQIAAkwABHRleHRxAH4AAkwABHR5cGVxAH4AAnhwdAALUmljaCBjcmVkaXR0AAVwbGFpbnNxAH4ABHQAC0xlZ2FjeSByaWNocQB+AAd0ABVleHBhbmRhYmxlX2Jsb2NrcXVvdGU=";
    private final JsonMapper mapper = new JsonMapper();

    @Test
    void testRichQuotationSerializesNestedBlocksAndCredit() throws Exception {
        RichBlockExpandableBlockQuotation quotation = RichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(
                        RichBlockParagraph.builder().text(new RichTextPlain("Quoted")).build(),
                        RichBlockDivider.builder().build()))
                .credit(new RichTextPlain("The Author"))
                .build();

        JsonNode json = mapper.readTree(mapper.writeValueAsString(quotation));

        assertEquals("expandable_blockquote", json.get("type").stringValue());
        assertFalse(json.has("text"));
        assertEquals(2, json.get("blocks").size());
        assertEquals("paragraph", json.get("blocks").get(0).get("type").stringValue());
        assertEquals("The Author", json.get("credit").stringValue());

        RichBlock parsed = mapper.readValue(json.toString(), RichBlock.class);
        RichBlockExpandableBlockQuotation parsedQuotation = assertInstanceOf(RichBlockExpandableBlockQuotation.class, parsed);
        assertInstanceOf(RichBlockParagraph.class, parsedQuotation.getBlocks().get(0));
        assertInstanceOf(RichBlockDivider.class, parsedQuotation.getBlocks().get(1));
        assertEquals("The Author", ((RichTextPlain) parsedQuotation.getCredit()).getText());
        assertNull(parsedQuotation.getText());
    }

    @Test
    void testInputQuotationSerializesAndRoundTripsNestedBlocksAndCredit() throws Exception {
        InputRichBlockExpandableBlockQuotation quotation = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(
                        InputRichBlockParagraph.builder().text(new RichTextPlain("Quoted")).build(),
                        InputRichBlockDivider.builder().build()))
                .credit(new RichTextPlain("The Author"))
                .build();

        JsonNode json = mapper.readTree(mapper.writeValueAsString(quotation));

        assertEquals("expandable_blockquote", json.get("type").stringValue());
        assertFalse(json.has("text"));
        assertEquals(2, json.get("blocks").size());
        assertEquals("paragraph", json.get("blocks").get(0).get("type").stringValue());
        assertEquals("The Author", json.get("credit").stringValue());

        InputRichBlock parsed = mapper.readValue(json.toString(), InputRichBlock.class);
        InputRichBlockExpandableBlockQuotation parsedQuotation = assertInstanceOf(InputRichBlockExpandableBlockQuotation.class, parsed);
        assertInstanceOf(InputRichBlockParagraph.class, parsedQuotation.getBlocks().get(0));
        assertInstanceOf(InputRichBlockDivider.class, parsedQuotation.getBlocks().get(1));
        assertEquals("The Author", ((RichTextPlain) parsedQuotation.getCredit()).getText());
        assertNull(parsedQuotation.getText());
    }

    @Test
    void testRecursiveQuotationRoundTripsPreserveNestedContent() throws Exception {
        RichBlockExpandableBlockQuotation richChild = RichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(RichBlockParagraph.builder().text(new RichTextPlain("Nested")).build()))
                .build();
        RichBlockExpandableBlockQuotation richRoot = RichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(richChild))
                .build();
        RichBlockExpandableBlockQuotation parsedRich = assertInstanceOf(RichBlockExpandableBlockQuotation.class,
                mapper.readValue(mapper.writeValueAsString(richRoot), RichBlock.class));
        RichBlockExpandableBlockQuotation parsedRichChild = assertInstanceOf(RichBlockExpandableBlockQuotation.class,
                parsedRich.getBlocks().get(0));
        RichBlockParagraph parsedRichParagraph = assertInstanceOf(RichBlockParagraph.class,
                parsedRichChild.getBlocks().get(0));
        assertEquals("Nested", ((RichTextPlain) parsedRichParagraph.getText()).getText());

        InputRichBlockExpandableBlockQuotation inputChild = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(InputRichBlockParagraph.builder().text(new RichTextPlain("Nested input")).build()))
                .build();
        InputRichBlockExpandableBlockQuotation inputRoot = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(inputChild))
                .build();
        InputRichBlockExpandableBlockQuotation parsedInput = assertInstanceOf(InputRichBlockExpandableBlockQuotation.class,
                mapper.readValue(mapper.writeValueAsString(inputRoot), InputRichBlock.class));
        InputRichBlockExpandableBlockQuotation parsedInputChild = assertInstanceOf(InputRichBlockExpandableBlockQuotation.class,
                parsedInput.getBlocks().get(0));
        InputRichBlockParagraph parsedInputParagraph = assertInstanceOf(InputRichBlockParagraph.class,
                parsedInputChild.getBlocks().get(0));
        assertEquals("Nested input", ((RichTextPlain) parsedInputParagraph.getText()).getText());
    }

    @Test
    void testLegacyRichTextConstructorBuilderSetterAndAccessor() {
        RichTextPlain text = new RichTextPlain("Legacy");
        RichBlockExpandableBlockQuotation fromConstructor = new RichBlockExpandableBlockQuotation(text,
                new RichTextPlain("Credit"));
        RichBlockExpandableBlockQuotation fromBuilder = RichBlockExpandableBlockQuotation.builder()
                .text(text)
                .build();

        assertEquals(1, fromConstructor.getBlocks().size());
        assertEquals("Legacy", ((RichTextPlain) fromConstructor.getText()).getText());
        assertEquals("Credit", ((RichTextPlain) fromConstructor.getCredit()).getText());
        assertEquals("Legacy", ((RichTextPlain) fromBuilder.getText()).getText());

        fromBuilder.setBlocks(List.of(
                RichBlockParagraph.builder().text(new RichTextPlain("first")).build(),
                RichBlockDivider.builder().build()));
        assertNull(fromBuilder.getText());
        fromBuilder.setText(new RichTextPlain("Replaced"));
        assertEquals(1, fromBuilder.getBlocks().size());
        assertEquals("Replaced", ((RichTextPlain) fromBuilder.getText()).getText());
    }

    @Test
    void testLegacyInputRichTextConstructorBuilderSetterAndAccessor() {
        RichTextPlain text = new RichTextPlain("Legacy");
        InputRichBlockExpandableBlockQuotation fromConstructor = new InputRichBlockExpandableBlockQuotation(text,
                new RichTextPlain("Credit"));
        InputRichBlockExpandableBlockQuotation fromBuilder = InputRichBlockExpandableBlockQuotation.builder()
                .text(text)
                .build();

        assertEquals(1, fromConstructor.getBlocks().size());
        assertEquals("Legacy", ((RichTextPlain) fromConstructor.getText()).getText());
        assertEquals("Credit", ((RichTextPlain) fromConstructor.getCredit()).getText());
        assertEquals("Legacy", ((RichTextPlain) fromBuilder.getText()).getText());

        fromBuilder.setBlocks(List.of(
                InputRichBlockParagraph.builder().text(new RichTextPlain("first")).build(),
                InputRichBlockDivider.builder().build()));
        assertNull(fromBuilder.getText());
        fromBuilder.setText(new RichTextPlain("Replaced"));
        assertEquals(1, fromBuilder.getBlocks().size());
        assertEquals("Replaced", ((RichTextPlain) fromBuilder.getText()).getText());
    }

    @Test
    void testExplicitRichBlocksTakePrecedenceOverLegacyTextRegardlessOfCallOrder() {
        RichBlockParagraph paragraph = RichBlockParagraph.builder().text(new RichTextPlain("Blocks")).build();
        RichBlockExpandableBlockQuotation textThenBlocks = RichBlockExpandableBlockQuotation.builder()
                .text(new RichTextPlain("Legacy"))
                .blocks(List.of(paragraph))
                .build();
        RichBlockExpandableBlockQuotation blocksThenText = RichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(paragraph))
                .text(new RichTextPlain("Legacy"))
                .build();

        assertEquals(List.of(paragraph), textThenBlocks.getBlocks());
        assertEquals(List.of(paragraph), blocksThenText.getBlocks());
    }

    @Test
    void testExplicitInputRichBlocksTakePrecedenceOverLegacyTextRegardlessOfCallOrder() {
        InputRichBlockParagraph paragraph = InputRichBlockParagraph.builder().text(new RichTextPlain("Blocks")).build();
        InputRichBlockExpandableBlockQuotation textThenBlocks = InputRichBlockExpandableBlockQuotation.builder()
                .text(new RichTextPlain("Legacy"))
                .blocks(List.of(paragraph))
                .build();
        InputRichBlockExpandableBlockQuotation blocksThenText = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(paragraph))
                .text(new RichTextPlain("Legacy"))
                .build();

        assertEquals(List.of(paragraph), textThenBlocks.getBlocks());
        assertEquals(List.of(paragraph), blocksThenText.getBlocks());
    }

    @Test
    void testOldRichTextWireFormatIsAcceptedButNotReemitted() throws Exception {
        RichBlock parsed = mapper.readValue(
                "{\"type\":\"expandable_blockquote\",\"text\":\"Legacy\",\"credit\":\"Credit\"}",
                RichBlock.class);
        RichBlockExpandableBlockQuotation quotation = assertInstanceOf(RichBlockExpandableBlockQuotation.class, parsed);

        assertEquals("Legacy", ((RichTextPlain) quotation.getText()).getText());
        assertFalse(mapper.readTree(mapper.writeValueAsString(quotation)).has("text"));
        assertTrue(mapper.readTree(mapper.writeValueAsString(quotation)).has("blocks"));
    }

    @Test
    void testOldInputRichTextWireFormatIsAcceptedButNotReemitted() throws Exception {
        InputRichBlock parsed = mapper.readValue(
                "{\"type\":\"expandable_blockquote\",\"text\":\"Legacy\",\"credit\":\"Credit\"}",
                InputRichBlock.class);
        InputRichBlockExpandableBlockQuotation quotation = assertInstanceOf(InputRichBlockExpandableBlockQuotation.class, parsed);

        assertEquals("Legacy", ((RichTextPlain) quotation.getText()).getText());
        assertFalse(mapper.readTree(mapper.writeValueAsString(quotation)).has("text"));
        assertTrue(mapper.readTree(mapper.writeValueAsString(quotation)).has("blocks"));
    }

    @Test
    void testNonNullLegacyTextAndBlocksJsonPreferBlocksRegardlessOfOrder() throws Exception {
        String blocks = "\"blocks\":[{\"type\":\"paragraph\",\"text\":\"Blocks\"}]";
        String legacyText = "\"text\":\"Legacy\"";

        for (String fields : List.of(legacyText + "," + blocks, blocks + "," + legacyText)) {
            RichBlockExpandableBlockQuotation rich = assertInstanceOf(RichBlockExpandableBlockQuotation.class,
                    mapper.readValue("{\"type\":\"expandable_blockquote\"," + fields + "}", RichBlock.class));
            InputRichBlockExpandableBlockQuotation input = assertInstanceOf(InputRichBlockExpandableBlockQuotation.class,
                    mapper.readValue("{\"type\":\"expandable_blockquote\"," + fields + "}", InputRichBlock.class));

            RichBlockParagraph richParagraph = assertInstanceOf(RichBlockParagraph.class, rich.getBlocks().get(0));
            InputRichBlockParagraph inputParagraph = assertInstanceOf(InputRichBlockParagraph.class,
                    input.getBlocks().get(0));
            assertEquals("Blocks", ((RichTextPlain) richParagraph.getText()).getText());
            assertEquals("Blocks", ((RichTextPlain) inputParagraph.getText()).getText());
        }
    }

    @Test
    void testInputExpandableQuotationValidatesNestedBlocks() {
        InputRichBlockButtons invalidButtons = InputRichBlockButtons.builder()
                .buttons(List.of(RichMessageButton.builder()
                        .text(new RichTextPlain("x"))
                        .loginUrl(new LoginUrl(""))
                        .build()))
                .build();
        InputRichBlockExpandableBlockQuotation quotation = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(invalidButtons))
                .build();

        assertThrows(TelegramApiValidationException.class, quotation::validate);
    }

    @Test
    void testInputExpandableQuotationValidatesNestedMediaAndNullButtons() {
        InputRichBlockPhoto invalidPhoto = InputRichBlockPhoto.builder()
                .photo(new InputMediaPhoto(""))
                .build();
        InputRichBlockExpandableBlockQuotation quotationWithInvalidPhoto = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(invalidPhoto))
                .build();
        InputRichBlockButtons buttonsWithNull = InputRichBlockButtons.builder()
                .buttons(Collections.singletonList(null))
                .build();
        InputRichBlockExpandableBlockQuotation quotationWithNullButton = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(buttonsWithNull))
                .build();

        assertThrows(TelegramApiValidationException.class, quotationWithInvalidPhoto::validate);
        assertThrows(TelegramApiValidationException.class, quotationWithNullButton::validate);
    }

    @Test
    void testInputExpandableQuotationValidatesNestedDocumentsAndButtonCounts() {
        InputRichBlockDocument invalidDocument = InputRichBlockDocument.builder()
                .document(new InputMediaDocument(""))
                .build();
        InputRichBlockExpandableBlockQuotation quotationWithInvalidDocument = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(invalidDocument))
                .build();
        InputRichBlockButtons noButtons = InputRichBlockButtons.builder()
                .buttons(List.<RichMessageButton>of())
                .build();
        RichMessageButton validButton = RichMessageButton.builder()
                .text(new RichTextPlain("Button"))
                .callbackData("button")
                .build();
        InputRichBlockButtons oneButton = InputRichBlockButtons.builder()
                .buttons(List.of(validButton))
                .build();
        InputRichBlockButtons eightButtons = InputRichBlockButtons.builder()
                .buttons(Collections.nCopies(8, validButton))
                .build();
        InputRichBlockButtons tooManyButtons = InputRichBlockButtons.builder()
                .buttons(Collections.nCopies(9, validButton))
                .build();

        assertThrows(TelegramApiValidationException.class, quotationWithInvalidDocument::validate);
        assertThrows(TelegramApiValidationException.class, noButtons::validate);
        assertDoesNotThrow(oneButton::validate);
        assertDoesNotThrow(eightButtons::validate);
        assertThrows(TelegramApiValidationException.class, tooManyButtons::validate);
    }

    @Test
    void testRichBlockDocumentSerializationUidRemainsCompatible() {
        assertEquals(-7704263894079099803L,
                ObjectStreamClass.lookup(InputRichBlockDocument.class).getSerialVersionUID());
    }

    @Test
    void testRichBlockMediaIgnoresCaptionValidationOptions() {
        InputRichBlockPhoto photo = InputRichBlockPhoto.builder()
                .photo(InputMediaPhoto.builder()
                        .media("existing-file-id")
                        .parseMode("HTML")
                        .captionEntity(MessageEntity.builder().type("bold").offset(0).length(1).build())
                        .build())
                .build();

        assertDoesNotThrow(photo::validate);
    }

    @Test
    void testRichBlockSerializationUidsRemainCompatible() {
        assertEquals(-6110144161523423875L,
                ObjectStreamClass.lookup(InputRichBlockExpandableBlockQuotation.class).getSerialVersionUID());
        assertEquals(3453417507965092250L,
                ObjectStreamClass.lookup(RichBlockExpandableBlockQuotation.class).getSerialVersionUID());
        assertEquals(-2339181834383704535L,
                ObjectStreamClass.lookup(InputRichBlockList.class).getSerialVersionUID());
        assertEquals(3807185535350696111L,
                ObjectStreamClass.lookup(InputRichBlockListItem.class).getSerialVersionUID());
        assertEquals(8742413741092673213L,
                ObjectStreamClass.lookup(InputRichBlockBlockQuotation.class).getSerialVersionUID());
        assertEquals(457881261177048747L,
                ObjectStreamClass.lookup(InputRichBlockDetails.class).getSerialVersionUID());
        assertEquals(-6296509874562351408L,
                ObjectStreamClass.lookup(InputRichBlockCollage.class).getSerialVersionUID());
        assertEquals(6760481106338826067L,
                ObjectStreamClass.lookup(InputRichBlockSlideshow.class).getSerialVersionUID());
        assertEquals(-1568689185313825306L,
                ObjectStreamClass.lookup(InputRichBlockPhoto.class).getSerialVersionUID());
        assertEquals(-5984550473230549849L,
                ObjectStreamClass.lookup(InputRichBlockAnimation.class).getSerialVersionUID());
        assertEquals(7967677082271844820L,
                ObjectStreamClass.lookup(InputRichBlockAudio.class).getSerialVersionUID());
        assertEquals(5567064393826390280L,
                ObjectStreamClass.lookup(InputRichBlockVideo.class).getSerialVersionUID());
        assertEquals(7999685568307486990L,
                ObjectStreamClass.lookup(InputRichBlockVoiceNote.class).getSerialVersionUID());
        assertEquals(-5296417343662797815L, ObjectStreamClass.lookup(InputMedia.class).getSerialVersionUID());
        assertEquals(1186805954231285353L, ObjectStreamClass.lookup(InputMediaVideo.class).getSerialVersionUID());
    }

    @Test
    void testSerializedQuotationContainingMediaRoundTripsWithPinnedMediaIds() throws Exception {
        InputRichBlockPhoto photo = InputRichBlockPhoto.builder()
                .photo(new InputMediaPhoto("existing-photo"))
                .build();
        InputRichBlockExpandableBlockQuotation quotation = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(photo))
                .build();
        byte[] serialized = serialize(quotation);

        InputRichBlockExpandableBlockQuotation roundTrip = deserialize(serialized);
        InputRichBlockPhoto roundTripPhoto = assertInstanceOf(InputRichBlockPhoto.class, roundTrip.getBlocks().get(0));
        assertEquals("existing-photo", roundTripPhoto.getPhoto().getMedia());
    }

    @Test
    void testSingleParagraphQuotationRemainsReadableAfterJavaSerialization() throws Exception {
        InputRichBlockExpandableBlockQuotation input = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(InputRichBlockParagraph.builder().text(new RichTextPlain("Compatible text")).build()))
                .build();
        RichBlockExpandableBlockQuotation rich = RichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(RichBlockParagraph.builder().text(new RichTextPlain("Compatible text")).build()))
                .build();

        InputRichBlockExpandableBlockQuotation inputRoundTrip = deserialize(serialize(input));
        RichBlockExpandableBlockQuotation richRoundTrip = deserialize(serialize(rich));

        assertEquals("Compatible text", ((RichTextPlain) inputRoundTrip.getText()).getText());
        assertEquals("Compatible text", ((RichTextPlain) richRoundTrip.getText()).getText());
    }

    @Test
    void legacyNullConstructorCallsRemainSourceCompatible() {
        assertThrows(NullPointerException.class, LegacyQuotationConstructorCalls::constructLegacyInputNull);
        assertThrows(NullPointerException.class, LegacyQuotationConstructorCalls::constructLegacyInputNulls);
        assertThrows(NullPointerException.class, LegacyQuotationConstructorCalls::constructLegacyRichNull);
        assertThrows(NullPointerException.class, LegacyQuotationConstructorCalls::constructLegacyRichNulls);
    }

    @Test
    void testLegacyJavaSerializedQuotationsMigrateTextToParagraphBlocks() throws Exception {
        InputRichBlockExpandableBlockQuotation input = deserialize(LEGACY_INPUT_QUOTATION);
        RichBlockExpandableBlockQuotation rich = deserialize(LEGACY_RICH_QUOTATION);

        assertEquals("Legacy input", ((RichTextPlain) input.getText()).getText());
        assertEquals("Input credit", ((RichTextPlain) input.getCredit()).getText());
        assertEquals("Legacy rich", ((RichTextPlain) rich.getText()).getText());
        assertEquals("Rich credit", ((RichTextPlain) rich.getCredit()).getText());
    }

    @SuppressWarnings("unchecked")
    private <T> T deserialize(String fixture) throws Exception {
        try (ObjectInputStream input = new ObjectInputStream(
                new ByteArrayInputStream(Base64.getDecoder().decode(fixture)))) {
            return (T) input.readObject();
        }
    }

    private byte[] serialize(Object object) throws Exception {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(object);
            output.flush();
            return bytes.toByteArray();
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T deserialize(byte[] serialized) throws Exception {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(serialized))) {
            return (T) input.readObject();
        }
    }

    @Test
    void testInputExpandableQuotationValidatesDeeplyAndRejectsNullChildren() {
        InputRichBlockButtons invalidButtons = InputRichBlockButtons.builder()
                .buttons(List.of(RichMessageButton.builder()
                        .text(new RichTextPlain("x"))
                        .loginUrl(new LoginUrl(""))
                        .build()))
                .build();
        InputRichBlockDetails details = InputRichBlockDetails.builder()
                .summary(new RichTextPlain("Details"))
                .blocks(List.of(invalidButtons))
                .build();
        InputRichBlockExpandableBlockQuotation nestedQuotation = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(List.of(details))
                .build();
        InputRichBlockExpandableBlockQuotation nullChildQuotation = InputRichBlockExpandableBlockQuotation.builder()
                .blocks(Collections.singletonList(null))
                .build();

        assertThrows(TelegramApiValidationException.class, nestedQuotation::validate);
        assertThrows(TelegramApiValidationException.class, nullChildQuotation::validate);
    }

    @Test
    void testEveryInputBlockContainerValidatesNestedBlocks() {
        InputRichBlockButtons invalidButtons = InputRichBlockButtons.builder()
                .buttons(List.of(RichMessageButton.builder()
                        .text(new RichTextPlain("x"))
                        .loginUrl(new LoginUrl(""))
                        .build()))
                .build();
        InputRichBlockBlockQuotation blockQuotation = InputRichBlockBlockQuotation.builder()
                .blocks(List.of(invalidButtons))
                .build();
        InputRichBlockCollage collage = InputRichBlockCollage.builder()
                .blocks(List.of(invalidButtons))
                .build();
        InputRichBlockSlideshow slideshow = InputRichBlockSlideshow.builder()
                .blocks(List.of(invalidButtons))
                .build();
        InputRichBlockListItem item = InputRichBlockListItem.builder()
                .blocks(List.of(invalidButtons))
                .build();
        InputRichBlockList list = InputRichBlockList.builder()
                .items(List.of(item))
                .build();

        assertThrows(TelegramApiValidationException.class, blockQuotation::validate);
        assertThrows(TelegramApiValidationException.class, collage::validate);
        assertThrows(TelegramApiValidationException.class, slideshow::validate);
        assertThrows(TelegramApiValidationException.class, item::validate);
        assertThrows(TelegramApiValidationException.class, list::validate);
    }

    @Test
    void testInputExpandableQuotationRejectsUnknownNestedBlock() throws Exception {
        InputRichBlockExpandableBlockQuotation quotation = assertInstanceOf(InputRichBlockExpandableBlockQuotation.class,
                mapper.readValue("{\"type\":\"expandable_blockquote\",\"blocks\":[{\"type\":\"unknown\"}]}",
                        InputRichBlock.class));

        assertThrows(TelegramApiValidationException.class, quotation::validate);
    }

    @Test
    void testExplicitBlocksTakePrecedenceOverNullLegacyTextInJson() throws Exception {
        String block = "{\"type\":\"paragraph\",\"text\":\"Blocks\"}";
        String blocksThenText = "{\"type\":\"expandable_blockquote\",\"blocks\":[" + block + "],\"text\":null}";
        String textThenBlocks = "{\"type\":\"expandable_blockquote\",\"text\":null,\"blocks\":[" + block + "]}";

        RichBlock richBlocksThenText = mapper.readValue(blocksThenText, RichBlock.class);
        RichBlock richTextThenBlocks = mapper.readValue(textThenBlocks, RichBlock.class);
        InputRichBlock inputBlocksThenText = mapper.readValue(blocksThenText, InputRichBlock.class);
        InputRichBlock inputTextThenBlocks = mapper.readValue(textThenBlocks, InputRichBlock.class);

        assertEquals(1, ((RichBlockExpandableBlockQuotation) richBlocksThenText).getBlocks().size());
        assertEquals(1, ((RichBlockExpandableBlockQuotation) richTextThenBlocks).getBlocks().size());
        assertEquals(1, ((InputRichBlockExpandableBlockQuotation) inputBlocksThenText).getBlocks().size());
        assertEquals(1, ((InputRichBlockExpandableBlockQuotation) inputTextThenBlocks).getBlocks().size());
    }
}