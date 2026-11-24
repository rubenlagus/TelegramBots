package org.telegram.telegrambots.meta.api.objects.richblock;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.LoginUrl;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextPlain;
import org.telegram.telegrambots.meta.api.objects.richtext.RichMessageButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("removal")
class TestExpandableBlockQuotationCompatibility {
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
}