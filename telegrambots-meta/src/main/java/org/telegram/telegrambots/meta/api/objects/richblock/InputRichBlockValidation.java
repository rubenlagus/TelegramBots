package org.telegram.telegrambots.meta.api.objects.richblock;

import org.telegram.telegrambots.meta.api.interfaces.BotApiObject;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaAnimation;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaAudio;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaDocument;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVideo;
import org.telegram.telegrambots.meta.api.objects.richtext.RichMessageButton;
import org.telegram.telegrambots.meta.api.objects.richtext.RichText;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextButton;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextConcat;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;

import java.util.List;

public final class InputRichBlockValidation {
    private InputRichBlockValidation() {
    }

    static void validateBlocks(List<InputRichBlock> blocks, BotApiObject parent) throws TelegramApiValidationException {
        if (blocks == null) {
            throw new TelegramApiValidationException("Block contents cannot be null", parent);
        }
        for (InputRichBlock block : blocks) {
            if (block == null) {
                throw new TelegramApiValidationException("Block content cannot be null", parent);
            }
            block.validate();
        }
    }

    static void validateMedia(InputMedia media, BotApiObject parent) throws TelegramApiValidationException {
        if (media == null) {
            throw new TelegramApiValidationException("Block media cannot be null", parent);
        }
        media.validateForRichBlock();
    }

    static void validateRichText(RichText text, BotApiObject parent) throws TelegramApiValidationException {
        if (text == null) {
            throw new TelegramApiValidationException("Rich text cannot be null", parent);
        }
        if (text instanceof RichTextButton richTextButton) {
            RichMessageButton button = richTextButton.getButton();
            if (button == null) {
                throw new TelegramApiValidationException("Rich text button cannot be null", parent);
            }
            button.validate();
        } else if (text instanceof RichTextConcat concat) {
            if (concat.getTexts() == null) {
                throw new TelegramApiValidationException("Rich text contents cannot be null", parent);
            }
            for (RichText child : concat.getTexts()) {
                validateRichText(child, parent);
            }
        }
    }

    public static void validateNoUploads(List<InputRichBlock> blocks, BotApiObject parent)
            throws TelegramApiValidationException {
        if (blocks == null) {
            return;
        }
        for (InputRichBlock block : blocks) {
            validateNoUpload(block, parent);
        }
    }

    public static void validateNoUpload(InputMedia media, BotApiObject parent)
            throws TelegramApiValidationException {
        if (media == null) {
            return;
        }
        String mediaReference = media.getMedia();
        if (media.isNewMedia() || (mediaReference != null && (mediaReference.startsWith("attach://")
                || mediaReference.regionMatches(true, 0, "http://", 0, 7)
                || mediaReference.regionMatches(true, 0, "https://", 0, 8)))) {
            throw new TelegramApiValidationException("Inline rich messages cannot upload media", parent);
        }
        if (media instanceof InputMediaVideo video) {
            validateNoUpload(video.getCover(), parent);
            validateNoUpload(video.getThumbnail(), parent);
        } else if (media instanceof InputMediaAnimation animation) {
            validateNoUpload(animation.getThumbnail(), parent);
        } else if (media instanceof InputMediaAudio audio) {
            validateNoUpload(audio.getThumbnail(), parent);
        } else if (media instanceof InputMediaDocument document) {
            validateNoUpload(document.getThumbnail(), parent);
        }
    }

    private static void validateNoUpload(InputRichBlock block, BotApiObject parent)
            throws TelegramApiValidationException {
        if (block == null) {
            return;
        }
        if (block instanceof InputRichBlockPhoto photo) {
            validateNoUpload(photo.getPhoto(), parent);
        } else if (block instanceof InputRichBlockVideo video) {
            validateNoUpload(video.getVideo(), parent);
        } else if (block instanceof InputRichBlockAnimation animation) {
            validateNoUpload(animation.getAnimation(), parent);
        } else if (block instanceof InputRichBlockAudio audio) {
            validateNoUpload(audio.getAudio(), parent);
        } else if (block instanceof InputRichBlockDocument document) {
            validateNoUpload(document.getDocument(), parent);
        } else if (block instanceof InputRichBlockVoiceNote voiceNote) {
            validateNoUpload(voiceNote.getVoiceNote(), parent);
        } else if (block instanceof InputRichBlockExpandableBlockQuotation quotation) {
            validateNoUploads(quotation.getBlocks(), parent);
        } else if (block instanceof InputRichBlockBlockQuotation quotation) {
            validateNoUploads(quotation.getBlocks(), parent);
        } else if (block instanceof InputRichBlockDetails details) {
            validateNoUploads(details.getBlocks(), parent);
        } else if (block instanceof InputRichBlockCollage collage) {
            validateNoUploads(collage.getBlocks(), parent);
        } else if (block instanceof InputRichBlockSlideshow slideshow) {
            validateNoUploads(slideshow.getBlocks(), parent);
        } else if (block instanceof InputRichBlockList list) {
            for (InputRichBlockListItem item : list.getItems()) {
                validateNoUploads(item.getBlocks(), parent);
            }
        }
    }

    private static void validateNoUpload(InputFile file, BotApiObject parent)
            throws TelegramApiValidationException {
        String fileReference = file == null ? null : file.getAttachName();
        if (file != null && (file.isNew() || (fileReference != null && (fileReference.startsWith("attach://")
                || fileReference.regionMatches(true, 0, "http://", 0, 7)
                || fileReference.regionMatches(true, 0, "https://", 0, 8))))) {
            throw new TelegramApiValidationException("Inline rich messages cannot upload media", parent);
        }
    }
}
