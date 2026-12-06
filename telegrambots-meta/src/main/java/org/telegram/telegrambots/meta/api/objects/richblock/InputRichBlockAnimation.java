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
import org.telegram.telegrambots.meta.api.objects.media.InputMediaAnimation;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;

/**
 * @author Ruben Bermudez
 * @version 10.2
 * A block with an animation, corresponding to the HTML tag &lt;video&gt;.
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
public class InputRichBlockAnimation implements InputRichBlock {
    private static final long serialVersionUID = -5984550473230549849L;
    public static final String TYPE = "animation";
    private static final String TYPE_FIELD = "type";
    private static final String ANIMATION_FIELD = "animation";
    private static final String CAPTION_FIELD = "caption";

    /**
     * Type of the block, always "animation"
     */
    @JsonProperty(TYPE_FIELD)
    private final String type = TYPE;

    /**
     * The animation. Caption is ignored.
     */
    @JsonProperty(ANIMATION_FIELD)
    @NonNull
    private InputMediaAnimation animation;

    /**
     * Optional. Caption of the block
     */
    @JsonProperty(CAPTION_FIELD)
    private RichBlockCaption caption;

    @Override
    public void validate() throws TelegramApiValidationException {
        InputRichBlockValidation.validateMedia(animation, this);
        InputRichBlockValidation.validateCaption(caption, this);
    }
}
