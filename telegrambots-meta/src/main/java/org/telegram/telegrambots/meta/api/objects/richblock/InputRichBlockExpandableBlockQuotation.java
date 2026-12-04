package org.telegram.telegrambots.meta.api.objects.richblock;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.telegram.telegrambots.meta.api.objects.richtext.RichText;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;
import java.util.Objects;

/**
 * @author Ruben Bermudez
 * @version 10.5
 * A block quotation, corresponding to the HTML tag &lt;blockquote&gt;
 * with custom attribute "expandable".
 *
 * @apiNote Deprecated {@code getText()} compatibility accessors can represent only a single paragraph; legacy
 * Java readers cannot recover multi-block quotations from this class.
 */
@EqualsAndHashCode(callSuper = false)
@Getter
@Setter
@ToString
@SuperBuilder
@Jacksonized
@JsonIgnoreProperties(value = "text", allowSetters = true, ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InputRichBlockExpandableBlockQuotation implements InputRichBlock {
    private static final long serialVersionUID = -6110144161523423875L;
    public static final String TYPE = "expandable_blockquote";
    private static final String TYPE_FIELD = "type";
    private static final String TEXT_FIELD = "text";
    private static final String BLOCKS_FIELD = "blocks";
    private static final String CREDIT_FIELD = "credit";

    /**
     * Type of the block, always "expandable_blockquote"
     */
    @JsonProperty(TYPE_FIELD)
    private final String type = TYPE;

    /**
     * Content of the block
     */
    @JsonProperty(BLOCKS_FIELD)
    @NonNull
    private List<InputRichBlock> blocks;

    /** Retained for compatibility with previously serialized Java objects. */
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private RichText text;

    public InputRichBlockExpandableBlockQuotation(List<InputRichBlock> blocks, RichText credit,
                                                  Object... compatibilityMarker) {
        this.blocks = Objects.requireNonNull(blocks, "blocks cannot be null");
        this.credit = credit;
    }

    /**
     * Optional. Credit of the block
     */
    @JsonProperty(CREDIT_FIELD)
    private RichText credit;

    /**
     * @deprecated Use {@link #InputRichBlockExpandableBlockQuotation(List, RichText)} with paragraph blocks.
     */
    @Deprecated(forRemoval = true)
    public InputRichBlockExpandableBlockQuotation(RichText text) {
        this(text, null);
    }

    /**
     * @deprecated Use {@link #InputRichBlockExpandableBlockQuotation(List, RichText)} with paragraph blocks.
     */
    @Deprecated(forRemoval = true)
    public InputRichBlockExpandableBlockQuotation(RichText text, RichText credit) {
        this(legacyTextAsBlocks(text), credit);
    }

    /**
     * @deprecated Returns text only when this quotation contains exactly one paragraph.
     */
    @Deprecated(forRemoval = true)
    @JsonIgnore
    public RichText getText() {
        if (blocks == null || blocks.size() != 1 || !(blocks.get(0) instanceof InputRichBlockParagraph)) {
            return null;
        }
        return ((InputRichBlockParagraph) blocks.get(0)).getText();
    }

    /**
     * @deprecated Replaces the quotation contents with a single paragraph block.
     */
    @Deprecated(forRemoval = true)
    @JsonProperty(TEXT_FIELD)
    public void setText(@NonNull RichText text) {
        this.blocks = legacyTextAsBlocks(text);
    }

    private static List<InputRichBlock> legacyTextAsBlocks(RichText text) {
        return List.of(InputRichBlockParagraph.builder()
                .text(Objects.requireNonNull(text, "text cannot be null"))
                .build());
    }

    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        input.defaultReadObject();
        if (blocks == null && text != null) {
            blocks = legacyTextAsBlocks(text);
        }
        text = null;
    }

    private void writeObject(ObjectOutputStream output) throws IOException {
        ObjectOutputStream.PutField fields = output.putFields();
        fields.put("type", type);
        fields.put("blocks", blocks);
        fields.put("text", getText());
        fields.put("credit", credit);
        output.writeFields();
    }

    @Override
    public void validate() throws TelegramApiValidationException {
        InputRichBlockValidation.validateBlocks(blocks, this);
        if (credit != null) {
            InputRichBlockValidation.validateRichText(credit, this);
        }
    }

    public static abstract class InputRichBlockExpandableBlockQuotationBuilder<C extends InputRichBlockExpandableBlockQuotation,
            B extends InputRichBlockExpandableBlockQuotationBuilder<C, B>> {
        private boolean blocksExplicitlySet;

        @JsonProperty(BLOCKS_FIELD)
        public B blocks(@NonNull List<InputRichBlock> blocks) {
            this.blocks = Objects.requireNonNull(blocks, "blocks cannot be null");
            this.blocksExplicitlySet = true;
            return self();
        }

        /**
         * @deprecated Use {@link #blocks(List)} with paragraph blocks.
         */
        @Deprecated(forRemoval = true)
        @JsonProperty(TEXT_FIELD)
        public B text(RichText text) {
            if (!blocksExplicitlySet && text != null) {
                this.blocks = legacyTextAsBlocks(text);
            }
            return self();
        }
    }
}
