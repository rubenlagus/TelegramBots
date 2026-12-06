package org.telegram.telegrambots.meta.api.objects;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockParagraph;
import org.telegram.telegrambots.meta.api.objects.richtext.InputRichMessage;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextPlain;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

class TestBotApi105SerializationCompatibility {
    private static final String LEGACY_WRITE_ACCESS_ALLOWED = "rO0ABXNyAD1vcmcudGVsZWdyYW0udGVsZWdyYW1ib3RzLm1ldGEuYXBpLm9iamVjdHMuV3JpdGVBY2Nlc3NBbGxvd2VkTHlmWCgbfFkCAANMABJmcm9tQXR0YWNobWVudE1lbnV0ABNMamF2YS9sYW5nL0Jvb2xlYW47TAALZnJvbVJlcXVlc3RxAH4AAUwACndlYkFwcE5hbWV0ABJMamF2YS9sYW5nL1N0cmluZzt4cHNyABFqYXZhLmxhbmcuQm9vbGVhbs0gcoDVnPruAgABWgAFdmFsdWV4cABzcQB+AAQBdAAKTGVnYWN5IGFwcA==";
    private static final String LEGACY_INPUT_RICH_MESSAGE = "rO0ABXNyAERvcmcudGVsZWdyYW0udGVsZWdyYW1ib3RzLm1ldGEuYXBpLm9iamVjdHMucmljaHRleHQuSW5wdXRSaWNoTWVzc2FnZQzH9+H8MEDgAgAGTAAGYmxvY2tzdAAQTGphdmEvdXRpbC9MaXN0O0wABGh0bWx0ABJMamF2YS9sYW5nL1N0cmluZztMAAVpc1J0bHQAE0xqYXZhL2xhbmcvQm9vbGVhbjtMAAhtYXJrZG93bnEAfgACTAAFbWVkaWFxAH4AAUwAE3NraXBFbnRpdHlEZXRlY3Rpb25xAH4AA3hwcHQADTxwPkxlZ2FjeTwvcD5zcgARamF2YS5sYW5nLkJvb2xlYW7NIHKA1Zz67gIAAVoABXZhbHVleHABcHBw";
    private static final String LEGACY_INPUT_RICH_MESSAGE_WITH_PARAGRAPH = "rO0ABXNyAERvcmcudGVsZWdyYW0udGVsZWdyYW1ib3RzLm1ldGEuYXBpLm9iamVjdHMucmljaHRleHQuSW5wdXRSaWNoTWVzc2FnZQzH9+H8MEDgAgAGTAAGYmxvY2tzdAAQTGphdmEvdXRpbC9MaXN0O0wABGh0bWx0ABJMdmFqYS9sYW5nL1N0cmluZztMAAVpc1J0bHQAE0xqYXZhL2xhbmcvQm9vbGVhbjtMAAhtYXJrZG93bnEAfgACTAAFbWVkaWFxAH4AAUwAE3NraXBFbnRpdHlEZXRlY3Rpb25xAH4AA3hwc3IAEWphdmEudXRpbC5Db2xsU2VyV46rtjobqBEDAAFJAAN0YWd4cAAAAAF3BAAAAAFzcgBMb3JnLnRlbGVncmFtLnRlbGVncmFtYm90cy5tZXRhLmFwaS5vYmplY3RzLnJpY2hibG9jay5JbnB1dFJpY2hCbG9ja1BhcmFncmFwaBT9SWMwWKfnAgACTAAEdGV4dHQAPkxvcmcvdGVsZWdyYW0vdGVsZWdyYW1ib3RzL21ldGEvYXBpL29iamVjdHMvcmljaHRleHQvUmljaFRleHQ7TAAEdHlwZXEAfgACeHBzcgBBb3JnLnRlbGVncmFtLnRlbGVncmFtYm90cy5tZXRhLmFwaS5vYmplY3RzLnJpY2h0ZXh0LlJpY2hUZXh0UGxhaW58LqGCta9ErQIAAkwABHRleHRxAH4AAkwABHR5cGVxAH4AAnhwdAAQTGVnYWN5IHBhcmFncmFwaHQABXBsYWludAAJcGFyYWdyYXBoeHBwcHBw";

    @Test
    void legacyWriteAccessAllowedStreamRemainsReadable() throws Exception {
        WriteAccessAllowed value = deserialize(LEGACY_WRITE_ACCESS_ALLOWED);

        assertEquals(5510548147880557657L, ObjectStreamClass.lookup(WriteAccessAllowed.class).getSerialVersionUID());
        assertEquals(true, value.getFromRequest());
        assertEquals("Legacy app", value.getWebAppName());
        assertEquals(false, value.getFromAttachmentMenu());
        assertNull(value.getInviter());
    }

    @Test
    void legacyInputRichMessageStreamRemainsReadable() throws Exception {
        InputRichMessage value = deserialize(LEGACY_INPUT_RICH_MESSAGE);

        assertEquals(920977198791278816L, ObjectStreamClass.lookup(InputRichMessage.class).getSerialVersionUID());
        assertEquals("<p>Legacy</p>", value.getHtml());
        assertEquals(true, value.getIsRtl());
        assertNull(value.getBlocks());
    }

    @Test
    void legacyInputRichMessageWithParagraphStreamRemainsReadable() throws Exception {
        InputRichMessage value = deserialize(LEGACY_INPUT_RICH_MESSAGE_WITH_PARAGRAPH);

        assertEquals(920977198791278816L, ObjectStreamClass.lookup(InputRichMessage.class).getSerialVersionUID());
        assertEquals(1512445740228061159L,
                ObjectStreamClass.lookup(InputRichBlockParagraph.class).getSerialVersionUID());
        assertEquals(1, value.getBlocks().size());
        InputRichBlockParagraph paragraph = assertInstanceOf(InputRichBlockParagraph.class, value.getBlocks().get(0));
        assertEquals("Legacy paragraph", ((RichTextPlain) paragraph.getText()).getText());
    }

    @SuppressWarnings("unchecked")
    private <T> T deserialize(String fixture) throws Exception {
        try (ObjectInputStream input = new ObjectInputStream(
                new ByteArrayInputStream(Base64.getDecoder().decode(fixture)))) {
            return (T) input.readObject();
        }
    }
}