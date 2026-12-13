package org.telegram.telegrambots.client.okhttp;

import lombok.NonNull;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.apache.commons.io.FileUtils;
import org.telegram.telegrambots.client.AbstractTelegramClient;
import org.telegram.telegrambots.client.TelegramMultipartBuilder;
import org.telegram.telegrambots.client.ThrowingConsumer;
import org.telegram.telegrambots.meta.TelegramUrl;
import org.telegram.telegrambots.meta.api.methods.SetMyProfilePhoto;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.botapimethods.PartialBotApiMethod;
import org.telegram.telegrambots.meta.api.methods.business.SetBusinessAccountProfilePhoto;
import org.telegram.telegrambots.meta.api.methods.groupadministration.SetChatPhoto;
import org.telegram.telegrambots.meta.api.methods.send.CallbackReplyMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.methods.send.SendAudio;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.send.SendLivePhoto;
import org.telegram.telegrambots.meta.api.methods.send.SendMediaBotMethod;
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
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaAnimation;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaAudio;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaDocument;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaLivePhoto;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVideo;
import org.telegram.telegrambots.meta.api.objects.media.paid.InputPaidMedia;
import org.telegram.telegrambots.meta.api.objects.media.paid.InputPaidMediaLivePhoto;
import org.telegram.telegrambots.meta.api.objects.media.paid.InputPaidMediaVideo;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.message.SendMessageResult;
import org.telegram.telegrambots.meta.api.objects.photo.input.InputProfilePhotoAnimated;
import org.telegram.telegrambots.meta.api.objects.photo.input.InputProfilePhotoStatic;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlock;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockAudio;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockAnimation;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockBlockQuotation;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockCollage;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockDetails;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockDocument;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockExpandableBlockQuotation;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockList;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockListItem;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockPhoto;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockSlideshow;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockVideo;
import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockVoiceNote;
import org.telegram.telegrambots.meta.api.objects.richtext.InputRichMessage;
import org.telegram.telegrambots.meta.api.objects.richtext.InputRichMessageMedia;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.BiFunction;
import java.util.stream.Stream;

public class OkHttpTelegramClient extends AbstractTelegramClient {
    final OkHttpClient client;
    private final String botToken;
    private final TelegramUrl telegramUrl;
    private final JsonMapper jsonMapper;

    public OkHttpTelegramClient(@NonNull JsonMapper jsonMapper, @NonNull OkHttpClient client, @NonNull String botToken, @NonNull TelegramUrl telegramUrl) {
        this.jsonMapper = jsonMapper;
        this.client = client;
        this.botToken = botToken;
        this.telegramUrl = telegramUrl;
    }

    public OkHttpTelegramClient(OkHttpClient client, String botToken, TelegramUrl telegramUrl) {
        this(new JsonMapper(), client, botToken, telegramUrl);
    }

    public OkHttpTelegramClient(OkHttpClient client, String botToken) {
        this(client, botToken, TelegramUrl.DEFAULT_URL);
    }

    public OkHttpTelegramClient(String botToken, TelegramUrl telegramUrl) {
        this(new OkHttpClient.Builder().build(), botToken, telegramUrl);
    }

    public OkHttpTelegramClient(String botToken) {
        this(new OkHttpClient.Builder().build(), botToken);
    }

    @Override
    public <T extends Serializable, Method extends BotApiMethod<T>> T execute(Method method) throws TelegramApiException {
        if (method == null) {
            throw new TelegramApiException("Parameter method can not be null");
        }
        return super.execute(method);
    }

    @Override
    public <T extends Serializable, Method extends BotApiMethod<T>> CompletableFuture<T> executeAsync(Method method) throws TelegramApiException {
        if (method == null) {
            throw new TelegramApiException("Parameter method can not be null");
        }
        method.validate();

        try {
            Request request = buildJsonRequest(method);
            CallbackReplyMethod.rejectCallbackOnly(method, Boolean.TRUE.equals(request.tag(Boolean.class)));
            return sendRequest(method, request);
        } catch (JacksonException e) {
            throw new TelegramApiException("Unable to execute " + method.getMethod() + " method", e);
        }
    }

    @Override
    public SendMessageResult executeWithResult(CallbackReplyMethod method) throws TelegramApiException {
        try {
            return executeWithResultAsync(method).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TelegramApiException("Interrupted while executing method", e);
        } catch (ExecutionException e) {
            if (e.getCause() instanceof TelegramApiException exception) {
                throw exception;
            }
            throw new TelegramApiException("Unable to execute method", e.getCause());
        }
    }

    @Override
    public CompletableFuture<SendMessageResult> executeWithResultAsync(CallbackReplyMethod method) throws TelegramApiException {
        if (!(method instanceof PartialBotApiMethod<?> partialMethod)) {
            throw new TelegramApiException("Parameter method must be a non-null Bot API method");
        }
        if (method instanceof SendRichMessage rich) return executeAsync(rich, this::sendResultRequest, true);
        if (method instanceof SendDocument document) return executeAsync(document, this::sendResultRequest, true);
        if (method instanceof SendPhoto photo) return executeAsync(photo, this::sendResultRequest, true);
        if (method instanceof SendVideo video) return executeAsync(video, this::sendResultRequest, true);
        if (method instanceof SendVideoNote videoNote) return executeAsync(videoNote, this::sendResultRequest, true);
        if (method instanceof SendSticker sticker) return executeAsync(sticker, this::sendResultRequest, true);
        if (method instanceof SendAudio audio) return executeAsync(audio, this::sendResultRequest, true);
        if (method instanceof SendVoice voice) return executeAsync(voice, this::sendResultRequest, true);
        if (method instanceof SendAnimation animation) return executeAsync(animation, this::sendResultRequest, true);
        if (method instanceof SendLivePhoto livePhoto) return executeAsync(livePhoto, this::sendResultRequest, true);
        if (!(partialMethod instanceof BotApiMethod<?>)) {
            throw new TelegramApiException("Unsupported callback reply method: " + partialMethod.getMethod());
        }
        partialMethod.validate();
        try {
            return sendResultRequest(partialMethod, buildJsonRequest(partialMethod));
        } catch (JacksonException e) {
            throw new TelegramApiException("Unable to execute " + partialMethod.getMethod() + " method", e);
        }
    }

    private Request buildJsonRequest(PartialBotApiMethod<?> method) throws JacksonException {
        String body = jsonMapper.writeValueAsString(method);
        boolean callbackOnlyExpected = CallbackReplyMethod.isCallbackOnlyRequest(body, jsonMapper);
        Headers headers = new Headers.Builder()
                .add("charset", StandardCharsets.UTF_8.name())
                .add("content-type", "application/json").build();
        return new Request.Builder()
                .url(buildUrl(method.getMethod()))
                .headers(headers)
                .tag(Boolean.class, callbackOnlyExpected)
                .post(RequestBody.create(body, MediaType.parse("application/json")))
                .build();
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendRichMessage sendRichMessage) {
        return executeAsync(sendRichMessage, this::sendRequest, false);
    }

    private <T> CompletableFuture<T> executeAsync(SendRichMessage sendRichMessage,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender, boolean withResult) {
        try {
            assertParamNotNull(sendRichMessage, "sendRichMessage");
            sendRichMessage.validate();

            HttpUrl url = buildUrl(sendRichMessage.getMethod());
            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addPart(SendRichMessage.CHAT_ID_FIELD, sendRichMessage.getChatId())
                    .addPart(SendRichMessage.BUSINESS_CONNECTION_ID_FIELD, sendRichMessage.getBusinessConnectionId())
                    .addPart(SendRichMessage.MESSAGE_THREAD_ID_FIELD, sendRichMessage.getMessageThreadId())
                    .addPart(SendRichMessage.DIRECT_MESSAGES_TOPIC_ID_FIELD, sendRichMessage.getDirectMessagesTopicId())
                    .addPart(SendRichMessage.DISABLE_NOTIFICATION_FIELD, sendRichMessage.getDisableNotification())
                    .addPart(SendRichMessage.PROTECT_CONTENT_FIELD, sendRichMessage.getProtectContent())
                    .addPart(SendRichMessage.ALLOW_PAID_BROADCAST_FIELD, sendRichMessage.getAllowPaidBroadcast())
                    .addPart(SendRichMessage.MESSAGE_EFFECT_ID_FIELD, sendRichMessage.getMessageEffectId())
                    .addJsonPart(SendRichMessage.SUGGESTED_POST_PARAMETERS_FIELD, sendRichMessage.getSuggestedPostParameters())
                    .addJsonPart(SendRichMessage.REPLY_PARAMETERS_FIELD, sendRichMessage.getReplyParameters())
                    .addJsonPart(SendRichMessage.REPLY_MARKUP_FIELD, sendRichMessage.getReplyMarkup())
                    .addJsonPart(SendRichMessage.RICH_MESSAGE_FIELD, sendRichMessage.getRichMessage());

            String ephemeralParameters = builder.addJsonPartAndGetValue(
                    SendRichMessage.EPHEMERAL_MESSAGE_PARAMETERS_FIELD, sendRichMessage.getEphemeralMessageParameters());
            boolean callbackOnlyExpected = CallbackReplyMethod.isCallbackOnlyParameters(ephemeralParameters, jsonMapper);
            if (!withResult) CallbackReplyMethod.rejectCallbackOnly(sendRichMessage, callbackOnlyExpected);

            List<InputMedia> media = extractMedia(sendRichMessage.getRichMessage());
            addInputData(builder, InputRichMessage.MEDIA_FIELD, media);

            Request httpPost = new Request.Builder().url(url).tag(Boolean.class, callbackOnlyExpected).post(builder.build()).build();
            return sender.apply(sendRichMessage, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + sendRichMessage.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<Boolean> executeAsync(SetBusinessAccountProfilePhoto setBusinessAccountProfilePhoto) {
        try {
            assertParamNotNull(setBusinessAccountProfilePhoto, "setBusinessAccountProfilePhoto");
            setBusinessAccountProfilePhoto.validate();

            HttpUrl url = buildUrl(setBusinessAccountProfilePhoto.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addPart(SetBusinessAccountProfilePhoto.BUSINESS_CONNECTION_ID_FIELD, setBusinessAccountProfilePhoto.getBusinessConnectionId())
                    .addPart(SetBusinessAccountProfilePhoto.IS_PUBLIC_FIELD, setBusinessAccountProfilePhoto.getIsPublic());

            if (InputProfilePhotoStatic.TYPE.equals(setBusinessAccountProfilePhoto.getPhoto().getType())) {
                InputProfilePhotoStatic photo = (InputProfilePhotoStatic) setBusinessAccountProfilePhoto.getPhoto();
                builder.addJsonPart(SetBusinessAccountProfilePhoto.PHOTO_FIELD, photo)
                        .addInputFile(InputProfilePhotoStatic.PHOTO_FIELD, photo.getPhoto(), false);
            } else if (InputProfilePhotoAnimated.TYPE.equals(setBusinessAccountProfilePhoto.getPhoto().getType())) {
                InputProfilePhotoAnimated photo = (InputProfilePhotoAnimated) setBusinessAccountProfilePhoto.getPhoto();
                builder.addJsonPart(SetBusinessAccountProfilePhoto.PHOTO_FIELD, photo)
                        .addInputFile(InputProfilePhotoAnimated.ANIMATION_FIELD, photo.getAnimation(), false);
            }

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();
            return sendRequest(setBusinessAccountProfilePhoto, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + setBusinessAccountProfilePhoto.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<Boolean> executeAsync(SetMyProfilePhoto setMyProfilePhoto) {
        try {
            assertParamNotNull(setMyProfilePhoto, "setMyProfilePhoto");
            setMyProfilePhoto.validate();

            HttpUrl url = buildUrl(setMyProfilePhoto.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            if (InputProfilePhotoStatic.TYPE.equals(setMyProfilePhoto.getPhoto().getType())) {
                InputProfilePhotoStatic photo = (InputProfilePhotoStatic) setMyProfilePhoto.getPhoto();
                builder.addJsonPart(SetMyProfilePhoto.PHOTO_FIELD, photo)
                        .addInputFile(InputProfilePhotoStatic.PHOTO_FIELD, photo.getPhoto(), false);
            } else if (InputProfilePhotoAnimated.TYPE.equals(setMyProfilePhoto.getPhoto().getType())) {
                InputProfilePhotoAnimated photo = (InputProfilePhotoAnimated) setMyProfilePhoto.getPhoto();
                builder.addJsonPart(SetMyProfilePhoto.PHOTO_FIELD, photo)
                        .addInputFile(InputProfilePhotoAnimated.ANIMATION_FIELD, photo.getAnimation(), false);
            }

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();
            return sendRequest(setMyProfilePhoto, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + setMyProfilePhoto.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendDocument sendDocument) {
        return executeAsync(sendDocument, this::sendRequest, false);
    }

    private <T> CompletableFuture<T> executeAsync(SendDocument sendDocument,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender, boolean withResult) {
        return executeMediaMethod(sendDocument, sender, withResult, builder -> {
            builder.addPart(SendDocument.CAPTION_FIELD, sendDocument.getCaption())
                    .addPart(SendDocument.PARSEMODE_FIELD, sendDocument.getParseMode())
                    .addPart(SendDocument.DISABLECONTENTTYPEDETECTION_FIELD, sendDocument.getDisableContentTypeDetection())
                    .addPart(SendDocument.BUSINESS_CONNECTION_ID_FIELD, sendDocument.getBusinessConnectionId())
                    .addJsonPart(SendDocument.CAPTION_ENTITIES_FIELD, sendDocument.getCaptionEntities());

            if (sendDocument.getThumbnail() != null) {
                builder.addInputFile(SendDocument.THUMBNAIL_FIELD, sendDocument.getThumbnail(), false);
                builder.addPart(SendDocument.THUMBNAIL_FIELD, sendDocument.getThumbnail().getAttachName());
            }
        });
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendPhoto sendPhoto) {
        return executeAsync(sendPhoto, this::sendRequest, false);
    }

    private <T> CompletableFuture<T> executeAsync(SendPhoto sendPhoto,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender, boolean withResult) {
        return executeMediaMethod(sendPhoto, sender, withResult, builder -> builder
                .addPart(SendPhoto.CAPTION_FIELD, sendPhoto.getCaption())
                .addPart(SendPhoto.PARSE_MODE_FIELD, sendPhoto.getParseMode())
                .addPart(SendPhoto.HAS_SPOILER_FIELD, sendPhoto.getHasSpoiler())
                .addPart(SendPhoto.BUSINESS_CONNECTION_ID_FIELD, sendPhoto.getBusinessConnectionId())
                .addPart(SendPhoto.SHOW_CAPTION_ABOVE_MEDIA_FIELD, sendPhoto.getShowCaptionAboveMedia())
                .addJsonPart(SendPhoto.CAPTION_ENTITIES_FIELD, sendPhoto.getCaptionEntities()));
    }

    @Override
    public CompletableFuture<Boolean> executeAsync(SetWebhook setWebhook) {
        try {
            assertParamNotNull(setWebhook, "method");

            setWebhook.validate();

            HttpUrl url = buildUrl(setWebhook.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addPart(SetWebhook.URL_FIELD, setWebhook.getUrl())
                    .addPart(SetWebhook.MAX_CONNECTIONS_FIELD, setWebhook.getMaxConnections())
                    .addJsonPart(SetWebhook.ALLOWED_UPDATES_FIELD, setWebhook.getAllowedUpdates())
                    .addPart(SetWebhook.IP_ADDRESS_FIELD, setWebhook.getIpAddress())
                    .addPart(SetWebhook.DROP_PENDING_UPDATES_FIELD, setWebhook.getDropPendingUpdates())
                    .addPart(SetWebhook.SECRET_TOKEN_FIELD, setWebhook.getSecretToken());

            builder.addInputFile(SetWebhook.CERTIFICATE_FIELD, setWebhook.getCertificate(), true);

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();

            return sendRequest(setWebhook, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + setWebhook.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendVideo sendVideo) {
        return executeAsync(sendVideo, this::sendRequest, false);
    }

    private <T> CompletableFuture<T> executeAsync(SendVideo sendVideo,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender, boolean withResult) {
        return executeMediaMethod(sendVideo, sender, withResult, builder -> {
            builder
                    .addPart(SendVideo.CAPTION_FIELD, sendVideo.getCaption())
                    .addPart(SendVideo.PARSE_MODE_FIELD, sendVideo.getParseMode())
                    .addPart(SendVideo.SUPPORTS_STREAMING_FIELD, sendVideo.getSupportsStreaming())
                    .addPart(SendVideo.DURATION_FIELD, sendVideo.getDuration())
                    .addPart(SendVideo.WIDTH_FIELD, sendVideo.getWidth())
                    .addPart(SendVideo.HEIGHT_FIELD, sendVideo.getHeight())
                    .addPart(SendVideo.HAS_SPOILER_FIELD, sendVideo.getHasSpoiler())
                    .addPart(SendVideo.BUSINESS_CONNECTION_ID_FIELD, sendVideo.getBusinessConnectionId())
                    .addPart(SendVideo.SHOW_CAPTION_ABOVE_MEDIA_FIELD, sendVideo.getShowCaptionAboveMedia())
                    .addPart(SendVideo.START_TIMESTAMP_FIELD, sendVideo.getStartTimestamp())
                    .addJsonPart(SendVideo.CAPTION_ENTITIES_FIELD, sendVideo.getCaptionEntities());

            if (sendVideo.getThumbnail() != null) {
                builder.addInputFile(SendVideo.THUMBNAIL_FIELD, sendVideo.getThumbnail(), false);
                builder.addPart(SendVideo.THUMBNAIL_FIELD, sendVideo.getThumbnail().getAttachName());
            }
            if (sendVideo.getCover() != null) {
                builder.addInputFile(SendVideo.COVER_FIELD, sendVideo.getCover(), false);
                builder.addPart(SendVideo.COVER_FIELD, sendVideo.getCover().getAttachName());
            }
        });
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendVideoNote sendVideoNote) {
        return executeAsync(sendVideoNote, this::sendRequest, false);
    }

    private <T> CompletableFuture<T> executeAsync(SendVideoNote sendVideoNote,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender, boolean withResult) {
        return executeMediaMethod(sendVideoNote, sender, withResult, builder -> {
            builder
                    .addPart(SendVideoNote.DURATION_FIELD, sendVideoNote.getDuration())
                    .addPart(SendVideoNote.LENGTH_FIELD, sendVideoNote.getLength())
                    .addPart(SendVideoNote.BUSINESS_CONNECTION_ID_FIELD, sendVideoNote.getBusinessConnectionId());

            if (sendVideoNote.getThumbnail() != null) {
                builder.addInputFile(SendVideoNote.THUMBNAIL_FIELD, sendVideoNote.getThumbnail(), false);
                builder.addPart(SendVideoNote.THUMBNAIL_FIELD, sendVideoNote.getThumbnail().getAttachName());
            }
        });
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendSticker sendSticker) {
        return executeAsync(sendSticker, this::sendRequest, false);
    }

    private <T> CompletableFuture<T> executeAsync(SendSticker sendSticker,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender, boolean withResult) {
        return executeMediaMethod(
                sendSticker, sender, withResult,
                builder -> builder
                        .addPart(SendSticker.EMOJI_FIELD, sendSticker.getEmoji())
                        .addPart(SendSticker.BUSINESS_CONNECTION_ID_FIELD, sendSticker.getBusinessConnectionId())
        );
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendAudio sendAudio) {
        return executeAsync(sendAudio, this::sendRequest, false);
    }

    private <T> CompletableFuture<T> executeAsync(SendAudio sendAudio,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender, boolean withResult) {
        return executeMediaMethod(sendAudio, sender, withResult, builder -> {
            builder
                    .addPart(SendAudio.PERFORMER_FIELD, sendAudio.getPerformer())
                    .addPart(SendAudio.TITLE_FIELD, sendAudio.getTitle())
                    .addPart(SendAudio.DURATION_FIELD, sendAudio.getDuration())
                    .addPart(SendAudio.CAPTION_FIELD, sendAudio.getCaption())
                    .addPart(SendAudio.PARSE_MODE_FIELD, sendAudio.getParseMode())
                    .addPart(SendAudio.BUSINESS_CONNECTION_ID_FIELD, sendAudio.getBusinessConnectionId())
                    .addJsonPart(SendAudio.CAPTION_ENTITIES_FIELD, sendAudio.getCaptionEntities());

            if (sendAudio.getThumbnail() != null) {
                builder.addInputFile(SendAudio.THUMBNAIL_FIELD, sendAudio.getThumbnail(), false);
                builder.addPart(SendAudio.THUMBNAIL_FIELD, sendAudio.getThumbnail().getAttachName());
            }
        });
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendVoice sendVoice) {
        return executeAsync(sendVoice, this::sendRequest, false);
    }

    private <T> CompletableFuture<T> executeAsync(SendVoice sendVoice,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender, boolean withResult) {
        return executeMediaMethod(sendVoice, sender, withResult, builder -> builder
                .addPart(SendVoice.DURATION_FIELD, sendVoice.getDuration())
                .addPart(SendVoice.CAPTION_FIELD, sendVoice.getCaption())
                .addPart(SendVoice.PARSE_MODE_FIELD, sendVoice.getParseMode())
                .addPart(SendVoice.BUSINESS_CONNECTION_ID_FIELD, sendVoice.getBusinessConnectionId())
                .addPart(SendVoice.SHOW_CAPTION_ABOVE_MEDIA_FIELD, sendVoice.getShowCaptionAboveMedia())
                .addJsonPart(SendVoice.CAPTION_ENTITIES_FIELD, sendVoice.getCaptionEntities()));
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendPaidMedia sendPaidMedia) {
        try {
            assertParamNotNull(sendPaidMedia, "sendPaidMedia");
            sendPaidMedia.validate();

            HttpUrl url = buildUrl(sendPaidMedia.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            addPaidInputData(builder, SendPaidMedia.MEDIA_FIELD, sendPaidMedia.getMedia());

            builder.addPart(SendPaidMedia.CHAT_ID_FIELD, sendPaidMedia.getChatId())
                    .addPart(SendPaidMedia.STAR_COUNT_FIELD, sendPaidMedia.getStarCount())
                    .addPart(SendPaidMedia.CAPTION_FIELD, sendPaidMedia.getCaption())
                    .addPart(SendPaidMedia.PARSE_MODE_FIELD, sendPaidMedia.getParseMode())
                    .addPart(SendPaidMedia.SHOW_CAPTION_ABOVE_MEDIA_FIELD, sendPaidMedia.getShowCaptionAboveMedia())
                    .addPart(SendPaidMedia.DISABLE_NOTIFICATION_FIELD, sendPaidMedia.getDisableNotification())
                    .addPart(SendPaidMedia.PROTECT_CONTENT_FIELD, sendPaidMedia.getProtectContent())
                    .addPart(SendPaidMedia.BUSINESS_CONNECTION_ID_FIELD, sendPaidMedia.getBusinessConnectionId())
                    .addPart(SendPaidMedia.PAYLOAD_FIELD, sendPaidMedia.getPayload())
                    .addPart(SendPaidMedia.ALLOW_PAID_BROADCAST_FIELD, sendPaidMedia.getAllowPaidBroadcast())
                    .addPart(SendPaidMedia.DIRECT_MESSAGES_TOPIC_ID_FIELD, sendPaidMedia.getDirectMessagesTopicId())
                    .addJsonPart(SendPaidMedia.CAPTION_ENTITIES_FIELD, sendPaidMedia.getCaptionEntities())
                    .addJsonPart(SendPaidMedia.REPLY_MARKUP_FIELD, sendPaidMedia.getReplyMarkup())
                    .addJsonPart(SendPaidMedia.REPLY_PARAMETERS_FIELD, sendPaidMedia.getReplyParameters())
                    .addJsonPart(SendPaidMedia.SUGGESTED_POST_PARAMETERS_FIELD, sendPaidMedia.getSuggestedPostParameters());


            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();

            //For some reason java is having problem with casting ArrayList to List here
            return sendRequest(sendPaidMedia, httpPost).thenApply(list -> list);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + sendPaidMedia.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<List<Message>> executeAsync(SendMediaGroup sendMediaGroup) {
        try {
            assertParamNotNull(sendMediaGroup, "sendMediaGroup");
            sendMediaGroup.validate();

            HttpUrl url = buildUrl(sendMediaGroup.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            addInputData(builder, SendMediaGroup.MEDIA_FIELD, sendMediaGroup.getMedias());

            builder.addPart(SendMediaGroup.CHAT_ID_FIELD, sendMediaGroup.getChatId())
                    .addPart(SendMediaGroup.DISABLE_NOTIFICATION_FIELD, sendMediaGroup.getDisableNotification())
                    .addPart(SendMediaGroup.MESSAGE_THREAD_ID_FIELD, sendMediaGroup.getMessageThreadId())
                    .addPart(SendMediaGroup.PROTECT_CONTENT_FIELD, sendMediaGroup.getProtectContent())
                    .addPart(SendMediaGroup.BUSINESS_CONNECTION_ID_FIELD, sendMediaGroup.getBusinessConnectionId())
                    .addPart(SendMediaGroup.MESSAGE_EFFECT_ID_FIELD, sendMediaGroup.getMessageEffectId())
                    .addPart(SendMediaGroup.ALLOW_PAID_BROADCAST_FIELD, sendMediaGroup.getAllowPaidBroadcast())
                    .addPart(SendMediaGroup.DIRECT_MESSAGES_TOPIC_ID_FIELD, sendMediaGroup.getDirectMessagesTopicId())
                    .addJsonPart(SendMediaGroup.REPLY_MARKUP_FIELD, sendMediaGroup.getReplyMarkup())
                    .addJsonPart(SendMediaGroup.REPLY_PARAMETERS_FIELD, sendMediaGroup.getReplyParameters());

            if (sendMediaGroup.getReplyParameters() == null) {
                builder.addPart(SendMediaGroup.REPLY_TO_MESSAGE_ID_FIELD, sendMediaGroup.getReplyToMessageId())
                        .addPart(SendMediaGroup.ALLOW_SENDING_WITHOUT_REPLY_FIELD, sendMediaGroup.getAllowSendingWithoutReply());
            }


            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();

            //For some reason java is having problem with casting ArrayList to List here
            return sendRequest(sendMediaGroup, httpPost).thenApply(list -> list);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + sendMediaGroup.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendAnimation sendAnimation) {
        return executeAsync(sendAnimation, this::sendRequest, false);
    }

    private <T> CompletableFuture<T> executeAsync(SendAnimation sendAnimation,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender, boolean withResult) {
        return executeMediaMethod(sendAnimation, sender, withResult, builder -> {
                    builder.addPart(SendAnimation.DURATION_FIELD, sendAnimation.getDuration())
                            .addPart(SendAnimation.WIDTH_FIELD, sendAnimation.getWidth())
                            .addPart(SendAnimation.HEIGHT_FIELD, sendAnimation.getHeight())
                            .addPart(SendAnimation.CAPTION_FIELD, sendAnimation.getCaption())
                            .addJsonPart(SendAnimation.CAPTION_ENTITIES_FIELD, sendAnimation.getCaptionEntities())
                            .addPart(SendAnimation.PARSE_MODE_FIELD, sendAnimation.getParseMode())
                            .addPart(SendAnimation.HAS_SPOILER_FIELD, sendAnimation.getHasSpoiler())
                            .addPart(SendAnimation.BUSINESS_CONNECTION_ID_FIELD, sendAnimation.getBusinessConnectionId())
                            .addPart(SendAnimation.SHOW_CAPTION_ABOVE_MEDIA_FIELD, sendAnimation.getShowCaptionAboveMedia());

                    if (sendAnimation.getThumbnail() != null) {
                        builder.addInputFile(SendAnimation.THUMBNAIL_FIELD, sendAnimation.getThumbnail(), false);
                        builder.addPart(SendAnimation.THUMBNAIL_FIELD, sendAnimation.getThumbnail().getAttachName());
                    }
                }

        );
    }

    @Override
    public Message execute(SendLivePhoto sendLivePhoto) throws TelegramApiException {
        try {
            return executeAsync(sendLivePhoto).get();
        } catch (Exception e) {
            if (e instanceof java.util.concurrent.ExecutionException) {
                if (e.getCause() instanceof TelegramApiException) {
                    throw (TelegramApiException) e.getCause();
                } else {
                    throw new TelegramApiException("Unable to execute " + sendLivePhoto.getMethod() + " method", e.getCause());
                }
            } else {
                throw new TelegramApiException("Unable to execute " + sendLivePhoto.getMethod() + " method", e);
            }
        }
    }

    @Override
    public CompletableFuture<Message> executeAsync(SendLivePhoto sendLivePhoto) {
        return executeAsync(sendLivePhoto, this::sendRequest, false);
    }

    private <T> CompletableFuture<T> executeAsync(SendLivePhoto sendLivePhoto,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender, boolean withResult) {
        InputFile livePhotoFile = sendLivePhoto.getFile();
        InputFile photoFile = sendLivePhoto.getPhoto();
        boolean sharedAttachment = livePhotoFile == photoFile && livePhotoFile != null && livePhotoFile.isNew();
        if (!sharedAttachment && livePhotoFile != null && photoFile != null
                && livePhotoFile.isNew() && photoFile.isNew()
                && livePhotoFile.getMediaName().equals(photoFile.getMediaName())) {
            livePhotoFile = copyInputFile(livePhotoFile, "live_photo_upload");
            photoFile = copyInputFile(photoFile, "photo_upload");
        }
        InputFile finalPhotoFile = photoFile;
        boolean useSharedAttachment = sharedAttachment;
        return executeMediaMethod(sendLivePhoto, sender, withResult, livePhotoFile, builder -> {
                    builder.addPart(SendLivePhoto.CAPTION_FIELD, sendLivePhoto.getCaption())
                            .addJsonPart(SendLivePhoto.CAPTION_ENTITIES_FIELD, sendLivePhoto.getCaptionEntities())
                            .addPart(SendLivePhoto.PARSE_MODE_FIELD, sendLivePhoto.getParseMode())
                            .addPart(SendLivePhoto.HAS_SPOILER_FIELD, sendLivePhoto.getHasSpoiler())
                            .addPart(SendLivePhoto.BUSINESS_CONNECTION_ID_FIELD, sendLivePhoto.getBusinessConnectionId())
                            .addPart(SendLivePhoto.SHOW_CAPTION_ABOVE_MEDIA_FIELD, sendLivePhoto.getShowCaptionAboveMedia());

                    if (useSharedAttachment) {
                        builder.addPart(SendLivePhoto.PHOTO_FIELD, sendLivePhoto.getFile().getAttachName());
                    } else {
                        builder.addInputFile(SendLivePhoto.PHOTO_FIELD, finalPhotoFile, true);
                    }
                }

        );
    }

    private InputFile copyInputFile(InputFile inputFile, String mediaName) {
        if (inputFile.getNewMediaFile() != null) {
            return new InputFile(inputFile.getNewMediaFile(), mediaName);
        }
        return new InputFile(inputFile.getNewMediaStream(), mediaName);
    }

    @Override
    public CompletableFuture<Boolean> executeAsync(SetChatPhoto setChatPhoto) {
        try {
            assertParamNotNull(setChatPhoto, "setChatPhoto");
            setChatPhoto.validate();

            HttpUrl url = buildUrl(setChatPhoto.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addPart(SetChatPhoto.CHATID_FIELD, setChatPhoto.getChatId());

            builder.addInputFile(SetChatPhoto.PHOTO_FIELD, setChatPhoto.getPhoto(), false);

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();
            return sendRequest(setChatPhoto, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + setChatPhoto.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<Boolean> executeAsync(AddStickerToSet addStickerToSet) {
        try {
            assertParamNotNull(addStickerToSet, "addStickerToSet");
            addStickerToSet.validate();

            HttpUrl url = buildUrl(addStickerToSet.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addPart(AddStickerToSet.USERID_FIELD, addStickerToSet.getUserId())
                    .addPart(AddStickerToSet.NAME_FIELD, addStickerToSet.getName());

            builder.addInputSticker(AddStickerToSet.STICKER_FIELD, addStickerToSet.getSticker());

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();
            return sendRequest(addStickerToSet, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + addStickerToSet.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<Boolean> executeAsync(ReplaceStickerInSet replaceStickerInSet) {
        try {
            assertParamNotNull(replaceStickerInSet, "replaceStickerInSet");
            replaceStickerInSet.validate();

            HttpUrl url = buildUrl(replaceStickerInSet.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addPart(ReplaceStickerInSet.USERID_FIELD, replaceStickerInSet.getUserId())
                    .addPart(ReplaceStickerInSet.OLD_STICKER_FIELD, replaceStickerInSet.getOldSticker())
                    .addPart(ReplaceStickerInSet.NAME_FIELD, replaceStickerInSet.getName());

            builder.addInputSticker(ReplaceStickerInSet.STICKER_FIELD, replaceStickerInSet.getSticker());

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();
            return sendRequest(replaceStickerInSet, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + replaceStickerInSet.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<Boolean> executeAsync(SetStickerSetThumbnail setStickerSetThumbnail) {
        try {
            assertParamNotNull(setStickerSetThumbnail, "setStickerSetThumbail");
            setStickerSetThumbnail.validate();

            HttpUrl url = buildUrl(setStickerSetThumbnail.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addPart(SetStickerSetThumbnail.USER_ID_FIELD, setStickerSetThumbnail.getUserId())
                    .addPart(SetStickerSetThumbnail.NAME_FIELD, setStickerSetThumbnail.getName())
                    .addPart(SetStickerSetThumbnail.FORMAT_FIELD, setStickerSetThumbnail.getFormat())
                    .addPart(SetStickerSetThumbnail.THUMBNAIL_FIELD, setStickerSetThumbnail.getThumbnail());

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();
            return sendRequest(setStickerSetThumbnail, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    @Override
    public CompletableFuture<Boolean> executeAsync(CreateNewStickerSet createNewStickerSet) {
        try {
            assertParamNotNull(createNewStickerSet, "createNewStickerSet");
            createNewStickerSet.validate();

            HttpUrl url = buildUrl(createNewStickerSet.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addPart(CreateNewStickerSet.USER_ID_FIELD, createNewStickerSet.getUserId())
                    .addPart(CreateNewStickerSet.NAME_FIELD, createNewStickerSet.getName())
                    .addPart(CreateNewStickerSet.TITLE_FIELD, createNewStickerSet.getTitle())
                    .addPart(CreateNewStickerSet.STICKER_TYPE_FIELD, createNewStickerSet.getStickerType())
                    .addPart(CreateNewStickerSet.NEEDS_REPAINTING_FIELD, createNewStickerSet.getNeedsRepainting())
                    .addInputStickers(CreateNewStickerSet.STICKERS_FIELD, createNewStickerSet.getStickers());

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();
            return sendRequest(createNewStickerSet, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + createNewStickerSet.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<File> executeAsync(UploadStickerFile uploadStickerFile) {
        try {
            assertParamNotNull(uploadStickerFile, "uploadStickerFile");
            uploadStickerFile.validate();

            HttpUrl url = buildUrl(uploadStickerFile.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder
                    .addPart(UploadStickerFile.USERID_FIELD, uploadStickerFile.getUserId())
                    .addPart(UploadStickerFile.STICKER_FORMAT_FIELD, uploadStickerFile.getStickerFormat())
                    .addInputFile(UploadStickerFile.STICKER_FIELD, uploadStickerFile.getSticker(), true);

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();
            return sendRequest(uploadStickerFile, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + uploadStickerFile.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<Serializable> executeAsync(EditMessageMedia editMessageMedia) {
        try {
            assertParamNotNull(editMessageMedia, "editMessageMedia");
            editMessageMedia.validate();

            HttpUrl url = buildUrl(editMessageMedia.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addPart(EditMessageMedia.CHAT_ID_FIELD, editMessageMedia.getChatId())
                    .addPart(EditMessageMedia.MESSAGE_ID_FIELD, editMessageMedia.getMessageId())
                    .addPart(EditMessageMedia.INLINE_MESSAGE_ID_FIELD, editMessageMedia.getInlineMessageId())
                    .addPart(EditMessageMedia.BUSINESS_CONNECTION_ID_FIELD, editMessageMedia.getBusinessConnectionId())
                    .addJsonPart(EditMessageMedia.REPLY_MARKUP_FIELD, editMessageMedia.getReplyMarkup());

            addInputData(builder, EditMessageMedia.MEDIA_FIELD, editMessageMedia.getMedia(), true);

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();
            return sendRequest(editMessageMedia, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + editMessageMedia.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<Boolean> executeAsync(EditEphemeralMessageMedia editEphemeralMessageMedia) {
        try {
            assertParamNotNull(editEphemeralMessageMedia, "editEphemeralMessageMedia");
            editEphemeralMessageMedia.validate();

            HttpUrl url = buildUrl(editEphemeralMessageMedia.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addPart(EditEphemeralMessageMedia.CHAT_ID_FIELD, editEphemeralMessageMedia.getChatId())
                    .addPart(EditEphemeralMessageMedia.RECEIVER_USER_ID_FIELD, editEphemeralMessageMedia.getReceiverUserId())
                    .addPart(EditEphemeralMessageMedia.EPHEMERAL_MESSAGE_ID_FIELD, editEphemeralMessageMedia.getEphemeralMessageId())
                    .addJsonPart(EditEphemeralMessageMedia.REPLY_MARKUP_FIELD, editEphemeralMessageMedia.getReplyMarkup());

            addInputData(builder, EditEphemeralMessageMedia.MEDIA_FIELD, editEphemeralMessageMedia.getMedia(), true);

            Request httpPost = new Request.Builder().url(url).post(builder.build()).build();
            return sendRequest(editEphemeralMessageMedia, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + editEphemeralMessageMedia.getMethod(), e));
        }
    }

    @Override
    public CompletableFuture<java.io.File> downloadFileAsync(File file) {
        return downloadFileAsStreamAsync(file).thenApply(stream -> {
            try {
                java.io.File outputFile = getTempFile();
                FileUtils.copyInputStreamToFile(stream, outputFile);
                return outputFile;
            } catch (IOException e) {
                throw new RuntimeException("Unable to write file to disk", e);
            } catch (TelegramApiException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public CompletableFuture<InputStream> downloadFileAsStreamAsync(File file) {
        try {
            if (file == null) {
                throw new TelegramApiException("Parameter file can not be null");
            }
            if (file.getFilePath() == null || file.getFilePath().isEmpty()) {
                throw new TelegramApiException("Parameter file path can not be null or empty");
            }
            Request request = new Request.Builder()
                    .url(buildFileUrl(file.getFilePath()))
                    .get()
                    .build();

            OkHttpFutureDownloadCallback callback = new OkHttpFutureDownloadCallback();
            client.newCall(request).enqueue(callback);
            return callback;
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    private <T extends Serializable, Method extends PartialBotApiMethod<T>> OkHttpFutureCallback<T, Method> sendRequest(
            Method method, Request request
    ) {
        OkHttpFutureCallback<T, Method> callback = new OkHttpFutureCallback<>(method);
        client.newCall(request).enqueue(callback);

        return callback;
    }

    private CompletableFuture<SendMessageResult> sendResultRequest(PartialBotApiMethod<?> method, Request request) {
        CompletableFuture<SendMessageResult> result = new CompletableFuture<>();
        boolean callbackOnlyExpected = Boolean.TRUE.equals(request.tag(Boolean.class));
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException exception) {
                result.completeExceptionally(exception);
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                try (ResponseBody body = response.body()) {
                    if (body == null) {
                        result.completeExceptionally(new TelegramApiException("Telegram api returned empty response"));
                    } else {
                        result.complete(SendMessageResult.deserializeResponse(body.string(), method, callbackOnlyExpected));
                    }
                } catch (Exception e) {
                    result.completeExceptionally(e);
                }
            }
        });
        return result;
    }

    /**
     * execute a SendMediaBotMethod and adds the following fields:
     * <ul>
     *     <li>chat_id</li>
     *     <li>chat_id</li>
     *     <li>message_thread_id</li>
     *     <li>reply_to_message_id</li>
     *     <li>disable_notification</li>
     *     <li>protect_content</li>
     *     <li>allow_sending_without_reply</li>
     * </ul>
     *
     * @param method the method so execute
     * @param setup  a lambda to add additional fields to the multipart request
     */
    private <T> CompletableFuture<T> executeMediaMethod(
            SendMediaBotMethod<Message> method,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender,
            boolean withResult,
            ThrowingConsumer<TelegramMultipartBuilder, IOException> setup
    ) {
        return executeMediaMethod(method, sender, withResult, method.getFile(), setup);
    }

    private <T> CompletableFuture<T> executeMediaMethod(
            SendMediaBotMethod<Message> method,
            BiFunction<PartialBotApiMethod<Message>, Request, CompletableFuture<T>> sender,
            boolean withResult,
            InputFile primaryFile,
            ThrowingConsumer<TelegramMultipartBuilder, IOException> setup
    ) {
        try {
            assertParamNotNull(method, "method");
            assertParamNotNull(setup, "setup");

            method.validate();

            HttpUrl url = buildUrl(method.getMethod());

            TelegramMultipartBuilder builder = new TelegramMultipartBuilder(jsonMapper);

            builder.addInputFile(method.getFileField(), primaryFile, true);

            builder.addPart(SendMediaBotMethod.CHAT_ID_FIELD, method.getChatId())
                    .addPart(SendMediaBotMethod.MESSAGE_THREAD_ID_FIELD, method.getMessageThreadId())
                    .addPart(SendMediaBotMethod.DISABLE_NOTIFICATION_FIELD, method.getDisableNotification())
                    .addPart(SendMediaBotMethod.PROTECT_CONTENT_FIELD, method.getProtectContent())
                    .addPart(SendMediaBotMethod.MESSAGE_EFFECT_ID_FIELD, method.getMessageEffectId())
                    .addPart(SendMediaBotMethod.ALLOW_PAID_BROADCAST_FIELD, method.getAllowPaidBroadcast())
                    .addPart(SendMediaBotMethod.DIRECT_MESSAGES_TOPIC_ID_FIELD, method.getDirectMessagesTopicId())
                    .addJsonPart(SendMediaBotMethod.SUGGESTED_POST_PARAMETERS_FIELD, method.getSuggestedPostParameters())
                    .addJsonPart(SendMediaBotMethod.REPLY_PARAMETERS_FIELD, method.getReplyParameters())
                    .addJsonPart(SendMediaBotMethod.REPLY_MARKUP_FIELD, method.getReplyMarkup());

            String ephemeralParameters = builder.addJsonPartAndGetValue(
                    SendMediaBotMethod.EPHEMERAL_MESSAGE_PARAMETERS_FIELD, method.getEphemeralMessageParameters());
            boolean callbackOnlyExpected = CallbackReplyMethod.isCallbackOnlyParameters(ephemeralParameters, jsonMapper);
            if (!withResult) CallbackReplyMethod.rejectCallbackOnly(method, callbackOnlyExpected);

            if (method.getReplyParameters() == null) {
                builder.addPart(SendMediaBotMethod.REPLY_TO_MESSAGE_ID_FIELD, method.getReplyToMessageId())
                        .addPart(SendMediaBotMethod.ALLOW_SENDING_WITHOUT_REPLY_FIELD, method.getAllowSendingWithoutReply());
            }

            setup.accept(builder);

            Request httpPost = new Request.Builder().url(url).tag(Boolean.class, callbackOnlyExpected).post(builder.build()).build();

            return sender.apply(method, httpPost);
        } catch (TelegramApiException e) {
            return CompletableFuture.failedFuture(e);
        } catch (IOException | JacksonException e) {
            return CompletableFuture.failedFuture(new TelegramApiException("Unable to execute " + method.getMethod(), e));
        }
    }

    private HttpUrl buildFileUrl(@NonNull String filePath) {
        HttpUrl.Builder builder = new HttpUrl
                .Builder()
                .scheme(telegramUrl.getSchema())
                .host(telegramUrl.getHost())
                .port(telegramUrl.getPort())
                .addPathSegment("file")
                .addPathSegment("bot" + botToken);

        if (telegramUrl.isTestServer()) {
            builder.addPathSegment("test");
        }

        // addPathSegments keeps the slashes in multi-segment paths like "photos/file_0.jpg"
        builder.addPathSegments(filePath.startsWith("/") ? filePath.substring(1) : filePath);

        return builder.build();
    }

    private HttpUrl buildUrl(String methodPath) {
        HttpUrl.Builder builder = new HttpUrl
                .Builder()
                .scheme(telegramUrl.getSchema())
                .host(telegramUrl.getHost())
                .port(telegramUrl.getPort())
                .addPathSegment("bot" + botToken);

        if (telegramUrl.isTestServer()) {
            builder.addPathSegment("test");
        }

        builder.addPathSegment(methodPath);

        return builder.build();
    }

    private void addInputData(TelegramMultipartBuilder builder, String mediaField, InputMedia media, boolean addField) throws IOException, JacksonException {
        if (media.isNewMedia()) {
            builder.addMedia(media);
        }

        if (media instanceof InputMediaAudio audio) {
            if (audio.getThumbnail() != null) {
                builder.addInputFile(InputMediaAudio.THUMBNAIL_FIELD,audio.getThumbnail(),  false);
            }
        } else if (media instanceof InputMediaDocument document) {
            if (document.getThumbnail() != null) {
                builder.addInputFile(InputMediaDocument.THUMBNAIL_FIELD, document.getThumbnail(), false);
            }
        } else if (media instanceof InputMediaVideo video) {
            if (video.getThumbnail() != null) {
                builder.addInputFile(InputMediaVideo.THUMBNAIL_FIELD, video.getThumbnail(), false);
            }
            if (video.getCover() != null) {
                builder.addInputFile(InputMediaVideo.COVER_FIELD, video.getCover(), false);
            }
        } else if (media instanceof InputMediaAnimation animation) {
            if (animation.getThumbnail() != null) {
                builder.addInputFile(InputMediaAnimation.THUMBNAIL_FIELD, animation.getThumbnail(), false);
            }
        } else if (media instanceof InputMediaLivePhoto livePhoto) {
            builder.addInputFile("photo", new InputFile(livePhoto.getPhoto()), false);
        }

        if (addField) {
            builder.addJsonPart(mediaField, media);
        }
    }

    private void addInputData(TelegramMultipartBuilder builder, String mediaField, InputPaidMedia media, boolean addField) throws IOException, JacksonException {
        if (media.isNewMedia()) {
            builder.addMedia(media);
        }

        if (media instanceof InputPaidMediaVideo video) {
            if (video.getThumbnail() != null) {
                builder.addInputFile(InputPaidMediaVideo.THUMBNAIL_FIELD, video.getThumbnail(), false);
            }
            if (video.getCover() != null) {
                builder.addInputFile(InputPaidMediaVideo.COVER_FIELD, video.getCover(), false);
            }

        } else if (media instanceof InputPaidMediaLivePhoto livePhoto) {
            builder.addInputFile("photo", new InputFile(livePhoto.getPhoto()), false);
        }

        if (addField) {
            builder.addJsonPart(mediaField, media);
        }
    }

    private void addPaidInputData(TelegramMultipartBuilder builder, String mediaField, List<InputPaidMedia> media) throws IOException, JacksonException {
        for (InputPaidMedia inputMedia : media) {
            addInputData(builder, null, inputMedia, false);
        }

        builder.addJsonPart(mediaField, media);
    }

    private void addInputData(TelegramMultipartBuilder builder, String mediaField, List<InputMedia> media) throws IOException, JacksonException {
        for (InputMedia inputMedia : media) {
            addInputData(builder, null, inputMedia, false);
        }

        builder.addJsonPart(mediaField, media);
    }

    private void assertParamNotNull(Object param, String paramName) throws TelegramApiException {
        if (param == null) {
            throw new TelegramApiException("Parameter " + paramName + " can not be null");
        }
    }

    private java.io.File getTempFile() throws TelegramApiException {
        try {
            return java.io.File.createTempFile(Long.toString(System.currentTimeMillis()), ".tmp");
        } catch (IOException e) {
            throw new TelegramApiException("Error downloading file", e);
        }
    }

    private List<InputMedia> extractMedia(InputRichMessage inputRichMessage) {
        List<InputMedia> mediaFromField = (inputRichMessage.getMedia() == null
                ? Stream.<InputRichMessageMedia>empty() : inputRichMessage.getMedia().stream())
                .map(InputRichMessageMedia::getMedia)
                .toList();

        List<InputMedia> mediaFromBlocks = extractMedia(inputRichMessage.getBlocks());

        return Stream.concat(mediaFromField.stream(), mediaFromBlocks.stream())
                .toList();
    }

    private List<InputMedia> extractMedia(List<InputRichBlock> blocks) {
        List<InputMedia> media = new ArrayList<>();

        if (Objects.isNull(blocks) || blocks.isEmpty()) {
            return media;
        }

        for (InputRichBlock block : blocks) {
            if (block instanceof InputRichBlockPhoto photo) {
                media.add(photo.getPhoto());
            } else if (block instanceof InputRichBlockAudio audio) {
                media.add(audio.getAudio());
            } else if (block instanceof InputRichBlockVideo video) {
                media.add(video.getVideo());
            } else if (block instanceof InputRichBlockVoiceNote voiceNote) {
                media.add(voiceNote.getVoiceNote());
            } else if (block instanceof InputRichBlockAnimation animation) {
                media.add(animation.getAnimation());
            } else if (block instanceof InputRichBlockDocument document) {
                media.add(document.getDocument());
            } else if (block instanceof InputRichBlockBlockQuotation quotation) {
                media.addAll(extractMedia(quotation.getBlocks()));
            } else if (block instanceof InputRichBlockExpandableBlockQuotation quotation) {
                media.addAll(extractMedia(quotation.getBlocks()));
            } else if (block instanceof InputRichBlockCollage collage) {
                media.addAll(extractMedia(collage.getBlocks()));
            } else if (block instanceof InputRichBlockDetails details) {
                media.addAll(extractMedia(details.getBlocks()));
            } else if (block instanceof InputRichBlockSlideshow slideshow) {
                media.addAll(extractMedia(slideshow.getBlocks()));
            } else if (block instanceof InputRichBlockList list) {
                for (InputRichBlockListItem item : list.getItems()) {
                    media.addAll(extractMedia(item.getBlocks()));
                }
            }
        }

        return media;
    }
}
