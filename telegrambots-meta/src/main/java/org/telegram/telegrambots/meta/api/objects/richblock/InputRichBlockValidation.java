package org.telegram.telegrambots.meta.api.objects.richblock;

import org.telegram.telegrambots.meta.api.interfaces.BotApiObject;
import org.telegram.telegrambots.meta.api.methods.botapimethods.PartialBotApiMethod;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaAnimation;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaAudio;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaDocument;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVideo;
import org.telegram.telegrambots.meta.api.objects.richtext.InputRichMessage;
import org.telegram.telegrambots.meta.api.objects.richtext.RichMessageButton;
import org.telegram.telegrambots.meta.api.objects.richtext.RichText;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextButton;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextAnchorLink;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextBankCardNumber;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextBold;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextBotCommand;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextCashtag;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextCode;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextConcat;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextCustomEmoji;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextDateTime;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextEmailAddress;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextHashtag;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextItalic;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextMarked;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextMention;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextPhoneNumber;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextPlain;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextReference;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextReferenceLink;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextSpoiler;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextStrikethrough;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextSubscript;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextSuperscript;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextTextMention;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextTonAddress;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextUnderline;
import org.telegram.telegrambots.meta.api.objects.richtext.RichTextUrl;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;

import java.util.List;
import java.util.regex.Pattern;

public final class InputRichBlockValidation {
    private static final Pattern REMOTE_HTML_MEDIA = Pattern.compile(
            "(?is)<(?:img|video|audio|source|tg-document)\\b[^>]*\\bsrc\\s*=\\s*(['\\\"]?)(?:https?://|attach://)[^\\s>]*\\1");
    private static final Pattern REMOTE_MARKDOWN_IMAGE = Pattern.compile(
            "(?is)!\\[[^]]*]\\(\\s*<?(?:https?://|attach://)");
    private static final Pattern MARKDOWN_FENCED_CODE = Pattern.compile("(?s)(`{3,}|~{3,}).*?(?:\\1|\\z)");
    private static final Pattern MARKDOWN_INLINE_CODE = Pattern.compile(
            "(?s)(?<!`)(?<ticks>`++)(?!`).*?(?<!`)\\k<ticks>(?!`)");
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

    public static void validateRichText(RichText text, BotApiObject parent) throws TelegramApiValidationException {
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
        } else if (text instanceof RichTextBold wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextItalic wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextUnderline wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextStrikethrough wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextSpoiler wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextSubscript wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextSuperscript wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextMarked wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextCode wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextAnchorLink wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextBankCardNumber wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextBotCommand wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextCashtag wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextDateTime wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextEmailAddress wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextHashtag wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextMention wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextPhoneNumber wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextReference wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextReferenceLink wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextTextMention wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextTonAddress wrapper) {
            validateRichText(wrapper.getText(), parent);
        } else if (text instanceof RichTextUrl wrapper) {
            validateRichText(wrapper.getText(), parent);
        }
    }

    static void validateCaption(RichBlockCaption caption, BotApiObject parent)
            throws TelegramApiValidationException {
        if (caption != null) {
            validateRichText(caption.getText(), parent);
            if (caption.getCredit() != null) {
                validateRichText(caption.getCredit(), parent);
            }
        }
    }

    public static void validateButtonText(RichText text, BotApiObject parent)
            throws TelegramApiValidationException {
        if (text == null) {
            throw new TelegramApiValidationException("Button text cannot be null", parent);
        }
        if (text instanceof RichTextConcat concat) {
            if (concat.getTexts() == null) {
                throw new TelegramApiValidationException("Button text contents cannot be null", parent);
            }
            for (RichText child : concat.getTexts()) {
                validateButtonText(child, parent);
            }
        } else if (!(text instanceof RichTextPlain)
                && !(text instanceof RichTextCustomEmoji)
                && !(text instanceof RichTextDateTime)) {
            throw new TelegramApiValidationException("Button text can contain only plain text, custom emoji and date/time", parent);
        } else {
            validateRichText(text, parent);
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

    public static void validateNoUploads(InputRichMessage richMessage, BotApiObject parent)
            throws TelegramApiValidationException {
        if (richMessage == null) {
            return;
        }
        if (richMessage.getMedia() != null) {
            for (var item : richMessage.getMedia()) {
                if (item != null) {
                    validateNoUpload(item.getMedia(), parent);
                }
            }
        }
        validateNoUploads(richMessage.getBlocks(), parent);
        String markdown = richMessage.getMarkdown() == null ? null : stripMarkdownCode(richMessage.getMarkdown());
        if ((richMessage.getHtml() != null && REMOTE_HTML_MEDIA.matcher(richMessage.getHtml()).find())
                || (markdown != null && (REMOTE_HTML_MEDIA.matcher(markdown).find()
                || REMOTE_MARKDOWN_IMAGE.matcher(markdown).find()))) {
            throw new TelegramApiValidationException("Inline rich messages cannot upload media", parent);
        }
    }

    private static String stripMarkdownCode(String markdown) {
        return MARKDOWN_INLINE_CODE.matcher(MARKDOWN_FENCED_CODE.matcher(markdown).replaceAll("")).replaceAll("");
    }

    public static void validateNoUploadsFromMethod(InputRichMessage richMessage, PartialBotApiMethod<?> parent)
            throws TelegramApiValidationException {
        try {
            validateNoUploads(richMessage, (BotApiObject) null);
        } catch (TelegramApiValidationException exception) {
            throw new TelegramApiValidationException(exception.getMessage(), parent);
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
