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
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVideo;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;

/**
 * @author Ruben Bermudez
 * @version 10.2
 * A block with a video, corresponding to the HTML tag &lt;video&gt;.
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
public class InputRichBlockVideo implements InputRichBlock {
    private static final long serialVersionUID = 5567064393826390280L;
    public static final String TYPE = "video";
    private static final String TYPE_FIELD = "type";
    private static final String VIDEO_FIELD = "video";
    private static final String CAPTION_FIELD = "caption";

    /**
     * Type of the block, always "video"
     */
    @JsonProperty(TYPE_FIELD)
    private final String type = TYPE;

    /**
     * The video. Caption is ignored.
     */
    @JsonProperty(VIDEO_FIELD)
    @NonNull
    private InputMediaVideo video;

    /**
     * Optional. Caption of the block
     */
    @JsonProperty(CAPTION_FIELD)
    private RichBlockCaption caption;

    @Override
    public void validate() throws TelegramApiValidationException {
        InputRichBlockValidation.validateMedia(video, this);
        InputRichBlockValidation.validateCaption(caption, this);
    }
}
