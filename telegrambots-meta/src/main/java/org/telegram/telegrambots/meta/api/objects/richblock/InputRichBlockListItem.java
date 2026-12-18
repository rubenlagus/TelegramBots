package org.telegram.telegrambots.meta.api.objects.richblock;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.telegram.telegrambots.meta.api.interfaces.BotApiObject;
import org.telegram.telegrambots.meta.api.interfaces.Validable;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;

import java.util.List;

/**
 * @author Ruben Bermudez
 * @version 10.2
 * An item of a list to be sent.
 */
@EqualsAndHashCode(callSuper = false)
@Getter
@Setter
@ToString
@RequiredArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InputRichBlockListItem implements BotApiObject, Validable {
    private static final long serialVersionUID = 3807185535350696111L;
    private static final String BLOCKS_FIELD = "blocks";
    private static final String HAS_CHECKBOX_FIELD = "has_checkbox";
    private static final String IS_CHECKED_FIELD = "is_checked";
    private static final String VALUE_FIELD = "value";
    private static final String TYPE_FIELD = "type";

    /**
     * The content of the item
     */
    @JsonProperty(BLOCKS_FIELD)
    @NonNull
    private List<InputRichBlock> blocks;

    /**
     * Optional. Pass True if the item has a checkbox
     */
    @JsonProperty(HAS_CHECKBOX_FIELD)
    private Boolean hasCheckbox;

    /**
     * Optional. Pass True if the item has a checked checkbox
     */
    @JsonProperty(IS_CHECKED_FIELD)
    private Boolean isChecked;

    /**
     * Optional. For ordered lists, the numeric value of the item label
     */
    @JsonProperty(VALUE_FIELD)
    private Integer value;

    /**
     * Optional. For ordered lists, the type of the item label;
     * must be one of "a", "A", "i", "I", or "1"
     */
    @JsonProperty(TYPE_FIELD)
    private String type;

    @Override
    public void validate() throws TelegramApiValidationException {
        InputRichBlockValidation.validateBlocks(blocks, this);
    }
}
