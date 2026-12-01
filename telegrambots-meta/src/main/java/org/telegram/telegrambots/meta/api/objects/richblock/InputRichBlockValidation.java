package org.telegram.telegrambots.meta.api.objects.richblock;

import org.telegram.telegrambots.meta.api.interfaces.BotApiObject;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVideo;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVoiceNote;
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
        if (media.isNewMedia() || (media.getMedia() != null && media.getMedia().startsWith("attach://"))) {
            throw new TelegramApiValidationException("Inline rich messages cannot upload media", parent);
        }
        if (media instanceof InputMediaVideo video) {
            validateNoUpload(video.getCover(), parent);
            validateNoUpload(video.getThumbnail(), parent);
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
        if (file != null && (file.isNew()
                || (file.getAttachName() != null && file.getAttachName().startsWith("attach://")))) {
            throw new TelegramApiValidationException("Inline rich messages cannot upload media", parent);
        }
    }
}
