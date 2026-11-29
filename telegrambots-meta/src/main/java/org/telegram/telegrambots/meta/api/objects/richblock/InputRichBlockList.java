package org.telegram.telegrambots.meta.api.objects.richblock;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;

import java.util.List;

/**
 * @author Ruben Bermudez
 * @version 10.2
 * A list of blocks, corresponding to the HTML tag &lt;ul&gt; or &lt;ol&gt;
 * with multiple nested tags &lt;li&gt;.
 */
@EqualsAndHashCode(callSuper = false)
@Getter
@Setter
@ToString
@RequiredArgsConstructor
@SuperBuilder
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InputRichBlockList implements InputRichBlock {
    private static final long serialVersionUID = -2339181834383704535L;
    public static final String TYPE = "list";
    private static final String TYPE_FIELD = "type";
    private static final String ITEMS_FIELD = "items";

    /**
     * Type of the block, always "list"
     */
    @JsonProperty(TYPE_FIELD)
    private final String type = TYPE;

    /**
     * Items of the list
     */
    @JsonProperty(ITEMS_FIELD)
    @NonNull
    private List<InputRichBlockListItem> items;

    @Override
    public void validate() throws TelegramApiValidationException {
        if (items == null) {
            throw new TelegramApiValidationException("List items cannot be null", this);
        }
        for (InputRichBlockListItem item : items) {
            if (item == null) {
                throw new TelegramApiValidationException("List item cannot be null", this);
            }
            item.validate();
        }
    }
}
