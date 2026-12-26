package org.telegram.telegrambots.client;

import org.apache.commons.io.IOUtils;
import org.telegram.telegrambots.meta.api.methods.SetMyProfilePhoto;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.business.SetBusinessAccountProfilePhoto;
import org.telegram.telegrambots.meta.api.methods.groupadministration.SetChatPhoto;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.methods.send.SendAudio;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.send.SendLivePhoto;
import org.telegram.telegrambots.meta.api.methods.send.SendMediaGroup;
import org.telegram.telegrambots.meta.api.methods.send.SendPaidMedia;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.send.SendRichMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendSticker;
import org.telegram.telegrambots.meta.api.methods.send.SendVideo;
import org.telegram.telegrambots.meta.api.methods.send.SendVideoNote;
import org.telegram.telegrambots.meta.api.methods.send.SendVoice;
import org.telegram.telegrambots.meta.api.methods.stickers.AddStickerToSet;
import org.telegram.telegrambots.meta.api.methods.stickers.CreateNewStickerSet;
import org.telegram.telegrambots.meta.api.methods.stickers.ReplaceStickerInSet;
import org.telegram.telegrambots.meta.api.methods.stickers.SetStickerSetThumbnail;
import org.telegram.telegrambots.meta.api.methods.stickers.UploadStickerFile;
import org.telegram.telegrambots.meta.api.methods.updates.SetWebhook;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditEphemeralMessageMedia;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageMedia;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlock;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockAudio;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockPhoto;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockVideo;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockVoiceNote;
import org.telegram.telegrambots.meta.api.objects.richtext.InputRichMessage;
import org.telegram.telegrambots.meta.api.objects.richtext.InputRichMessageMedia;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.stream.Stream;

/**
 * Abstract client implementation which delegates all synchronous methods to the async methods. Preferable for implementations
 */
public abstract class AbstractTelegramClient implements TelegramClient {
    @Override
    public <T extends Serializable, Method extends BotApiMethod<T>> T execute(Method method) throws TelegramApiException {
        try {
            return executeAsync(method).get();
        } catch (Exception e) {
            throw mapException(e, method.getMethod());
        }
    }

    @Override
    public Message execute(SendRichMessage sendRichMessage) throws TelegramApiException {
        try {
            return executeAsync(sendRichMessage).get();
        } catch (Exception e) {
            throw mapException(e, sendRichMessage.getMethod());
        }
    }

    @Override
    public Message execute(SendDocument sendDocument) throws TelegramApiException {
        try {
            return executeAsync(sendDocument).get();
        } catch (Exception e) {
            throw mapException(e, sendDocument.getMethod());
        }
    }

    @Override
    public Message execute(SendPhoto sendPhoto) throws TelegramApiException {
        try {
            return executeAsync(sendPhoto).get();
        } catch (Exception e) {
            throw mapException(e, sendPhoto.getMethod());
        }
    }

    @Override
    public Boolean execute(SetWebhook setWebhook) throws TelegramApiException {
        try {
            return executeAsync(setWebhook).get();
        } catch (Exception e) {
            throw mapException(e, setWebhook.getMethod());
        }
    }

    @Override
    public Message execute(SendVideo sendVideo) throws TelegramApiException {
        try {
            return executeAsync(sendVideo).get();
        } catch (Exception e) {
            throw mapException(e, sendVideo.getMethod());
        }
    }

    @Override
    public Message execute(SendVideoNote sendVideoNote) throws TelegramApiException {
        try {
            return executeAsync(sendVideoNote).get();
        } catch (Exception e) {
            throw mapException(e, sendVideoNote.getMethod());
        }
    }

    @Override
    public Message execute(SendSticker sendSticker) throws TelegramApiException {
        try {
            return executeAsync(sendSticker).get();
        } catch (Exception e) {
            throw mapException(e, sendSticker.getMethod());
        }
    }

    @Override
    public Boolean execute(SetBusinessAccountProfilePhoto setBusinessAccountProfilePhoto) throws TelegramApiException {
        try {
            return executeAsync(setBusinessAccountProfilePhoto).get();
        } catch (Exception e) {
            throw mapException(e, setBusinessAccountProfilePhoto.getMethod());
        }
    }

    @Override
    public Boolean execute(SetMyProfilePhoto setMyProfilePhoto) throws TelegramApiException {
        try {
            return executeAsync(setMyProfilePhoto).get();
        } catch (Exception e) {
            throw mapException(e, setMyProfilePhoto.getMethod());
        }
    }

    @Override
    public Message execute(SendAudio sendAudio) throws TelegramApiException {
        try {
            return executeAsync(sendAudio).get();
        } catch (Exception e) {
            throw mapException(e, sendAudio.getMethod());
        }
    }

    @Override
    public Message execute(SendVoice sendVoice) throws TelegramApiException {
        try {
            return executeAsync(sendVoice).get();
        } catch (Exception e) {
            throw mapException(e, sendVoice.getMethod());
        }
    }

    @Override
    public List<Message> execute(SendMediaGroup sendMediaGroup) throws TelegramApiException {
        try {
            return executeAsync(sendMediaGroup).get();
        } catch (Exception e) {
            throw mapException(e, sendMediaGroup.getMethod());
        }
    }

    @Override
    public Message execute(SendPaidMedia sendPaidMedia) throws TelegramApiException {
        try {
            return executeAsync(sendPaidMedia).get();
        } catch (Exception e) {
            throw mapException(e, sendPaidMedia.getMethod());
        }
    }

    @Override
    public Boolean execute(SetChatPhoto setChatPhoto) throws TelegramApiException {
        try {
            return executeAsync(setChatPhoto).get();
        } catch (Exception e) {
            throw mapException(e, setChatPhoto.getMethod());
        }
    }

    @Override
    public Boolean execute(AddStickerToSet addStickerToSet) throws TelegramApiException {
        try {
            return executeAsync(addStickerToSet).get();
        } catch (Exception e) {
            throw mapException(e, addStickerToSet.getMethod());
        }
    }

    @Override
    public Boolean execute(ReplaceStickerInSet replaceStickerInSet) throws TelegramApiException {
        try {
            return executeAsync(replaceStickerInSet).get();
        } catch (Exception e) {
            throw mapException(e, replaceStickerInSet.getMethod());
        }
    }

    @Override
    public Boolean execute(SetStickerSetThumbnail setStickerSetThumbnail) throws TelegramApiException {
        try {
            return executeAsync(setStickerSetThumbnail).get();
        } catch (Exception e) {
            throw mapException(e, setStickerSetThumbnail.getMethod());
        }
    }

    @Override
    public Boolean execute(CreateNewStickerSet createNewStickerSet) throws TelegramApiException {
        try {
            return executeAsync(createNewStickerSet).get();
        } catch (Exception e) {
            throw mapException(e, createNewStickerSet.getMethod());
        }
    }

    @Override
    public File execute(UploadStickerFile uploadStickerFile) throws TelegramApiException {
        try {
            return executeAsync(uploadStickerFile).get();
        } catch (Exception e) {
            throw mapException(e, uploadStickerFile.getMethod());
        }
    }

    @Override
    public Serializable execute(EditMessageMedia editMessageMedia) throws TelegramApiException {
        try {
            return executeAsync(editMessageMedia).get();
        } catch (Exception e) {
            throw mapException(e, editMessageMedia.getMethod());
        }
    }

    @Override
    public Boolean execute(EditEphemeralMessageMedia editEphemeralMessageMedia) throws TelegramApiException {
        try {
            return executeAsync(editEphemeralMessageMedia).get();
        } catch (Exception e) {
            throw mapException(e, editEphemeralMessageMedia.getMethod());
        }
    }

    @Override
    public Message execute(SendAnimation sendAnimation) throws TelegramApiException {
        try {
            return executeAsync(sendAnimation).get();
        } catch (Exception e) {
            throw mapException(e, sendAnimation.getMethod());
        }
    }

    @Override
    public Message execute(SendLivePhoto sendLivePhoto) throws TelegramApiException {
        try {
            return executeAsync(sendLivePhoto).get();
        } catch (Exception e) {
            throw mapException(e, sendLivePhoto.getMethod());
        }
    }

    @Override
    public java.io.File downloadFile(File file) throws TelegramApiException {
        try {
            return downloadFileAsync(file).get();
        } catch (Exception e) {
            throw mapException(e, " download file ");
        }
    }

    @Override
    public InputStream downloadFileAsStream(File file) throws TelegramApiException {
        try {
            return downloadFileAsStreamAsync(file).thenApply(is -> {
                try {
                    return IOUtils.toBufferedInputStream(is);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }).get();
        } catch (Exception e) {
            throw mapException(e, " download file ");
        }
    }

    public TelegramApiException mapException(Exception e, String method) {
        if (e instanceof ExecutionException) {
            if (e.getCause() instanceof TelegramApiException) {
                return (TelegramApiException) e.getCause();
            } else {
                return new TelegramApiException("Unable to execute " + method + " method", e.getCause());
            }
        } else {
            return new TelegramApiException("Unable to execute " + method + " method", e);
        }
    }
}
