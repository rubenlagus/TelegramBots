package org.telegram.telegrambots.client;

import lombok.NonNull;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okio.BufferedSink;
import okio.Okio;
import okio.Source;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.media.paid.InputPaidMedia;
import org.telegram.telegrambots.meta.api.objects.stickers.InputSticker;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class TelegramMultipartBuilder {
    private static final MediaType OCTET_STREAM = MediaType.parse("application/octet-stream");

    public final MultipartBody.Builder internalBuilder = new MultipartBody.Builder().setType(MultipartBody.FORM);
    private final JsonMapper mapper;

    public TelegramMultipartBuilder(JsonMapper mapper) {
        this.mapper = mapper;
    }

    public MultipartBody build() {
        return internalBuilder.build();
    }

    /**
     * Add field to the builder if value is not null
     * @param fieldName the field name to add to the multipart
     * @param value the nullable value to add
     * @return the builder
     */
    public TelegramMultipartBuilder addPart(String fieldName, String value) {
        if (value != null) {
            internalBuilder.addFormDataPart(fieldName, value);
        }
        return this;
    }

    /**
     * Add field to the builder if value is not null. The value is converted using toString()
     * @param fieldName the field name to add to the multipart
     * @param value the nullable value to add
     * @return the builder
     */
    public TelegramMultipartBuilder addPart(String fieldName, Object value) {
        if (value != null) {
            this.addPart(fieldName, value.toString());
        }
        return this;
    }

    /**
     * Add field to the builder if value is not null. The value is converted using JsonMapper.writeValueAsString()
     * @param fieldName the field name to add to the multipart
     * @param value the nullable value to add
     * @return the builder
     */
    public TelegramMultipartBuilder addJsonPart(String fieldName, Object value) throws JacksonException {
        addJsonPartAndGetValue(fieldName, value);
        return this;
    }

    public String addJsonPartAndGetValue(String fieldName, Object value) throws JacksonException {
        if (value != null) {
            String serializedValue = mapper.writeValueAsString(value);
            internalBuilder.addFormDataPart(fieldName, serializedValue);
            return serializedValue;
        }
        return null;
    }

    public TelegramMultipartBuilder addInputFile(String fileField, InputFile file, boolean addField) throws IOException {
        if (file == null) {
            return this;
        }

        if (file.isNew()) {
            RequestBody body = null;
            if (file.getNewMediaFile() != null) {
                body = RequestBody.create(file.getNewMediaFile(), OCTET_STREAM);
            } else if (file.getNewMediaStream() != null) {
                body = streamRequestBody(file.getNewMediaStream());
            }
            if (body != null) {
                internalBuilder.addFormDataPart(file.getMediaName(), file.getMediaName(), body);
            }
        }

        if (addField) {
            internalBuilder.addFormDataPart(fileField, file.getAttachName());
        }

        return this;
    }

    public TelegramMultipartBuilder addMedia(InputMedia media) throws IOException {
        if (media == null) {
            return this;
        }

        if (media.isNewMedia()) {
            RequestBody body = null;
            if (media.getNewMediaFile() != null) {
                body = RequestBody.create(media.getNewMediaFile(), OCTET_STREAM);
            } else if (media.getNewMediaStream() != null) {
                body = streamRequestBody(media.getNewMediaStream());
            }
            if (body != null) {
                internalBuilder.addFormDataPart(media.getMediaName(), media.getMediaName(), body);
            }
        }

        return this;
    }

    public TelegramMultipartBuilder addMedia(InputPaidMedia media) throws IOException {
        if (media == null) {
            return this;
        }

        if (media.isNewMedia()) {
            RequestBody body = null;
            if (media.getNewMediaFile() != null) {
                body = RequestBody.create(media.getNewMediaFile(), OCTET_STREAM);
            } else if (media.getNewMediaStream() != null) {
                body = streamRequestBody(media.getNewMediaStream());
            }
            if (body != null) {
                internalBuilder.addFormDataPart(media.getMediaName(), media.getMediaName(), body);
            }
        }

        return this;
    }

    public TelegramMultipartBuilder addInputSticker(String stickerField, InputSticker sticker) throws IOException {
        addInputFile(null, sticker.getSticker(), false);

        addJsonPart(stickerField, sticker);

        return this;
    }

    public TelegramMultipartBuilder addInputStickers(String stickersField, List<InputSticker> stickers) throws IOException {
        for (InputSticker sticker : stickers) {
            addInputFile(null, sticker.getSticker(), false);
        }

        addJsonPart(stickersField, stickers);

        return this;
    }

    /**
     * Wraps a stream into a request body that is streamed while the request is being written
     * instead of being read entirely into memory.
     * <p>
     * The body is one-shot because the underlying stream can only be consumed once. It is closed
     * once the body has been written (or writing failed).
     * </p>
     *
     * @param stream stream to send, it is closed by this request body
     * @return request body streaming the given stream
     */
    private static RequestBody streamRequestBody(InputStream stream) {
        return new RequestBody() {
            @Override
            public MediaType contentType() {
                return OCTET_STREAM;
            }

            @Override
            public boolean isOneShot() {
                return true;
            }

            @Override
            public void writeTo(@NonNull BufferedSink sink) throws IOException {
                try (Source source = Okio.source(stream)) {
                    sink.writeAll(source);
                }
            }
        };
    }

    /**
     * Builds the {@link RequestBody} for this multipart request.
     * <p>
     * OkHttp 4.x {@link MultipartBody} does not propagate {@link RequestBody#isOneShot()} from its parts.
     * If at least one part is one-shot, the returned body wraps the {@link MultipartBody} and reports
     * {@code isOneShot() == true} so OkHttp will not retry the request after the stream has been consumed.
     * </p>
     *
     * @return request body ready to be sent by OkHttp
     */
    public RequestBody buildRequestBody() {
        MultipartBody multipartBody = build();

        boolean oneShot = multipartBody.parts().stream()
                .anyMatch(part -> part.body().isOneShot());
        if (!oneShot) {
            return multipartBody;
        }

        return new RequestBody() {
            @Override
            public MediaType contentType() {
                return multipartBody.contentType();
            }

            @Override
            public long contentLength() throws IOException {
                return multipartBody.contentLength();
            }

            @Override
            public boolean isOneShot() {
                return true;
            }

            @Override
            public void writeTo(@NonNull BufferedSink sink) throws IOException {
                multipartBody.writeTo(sink);
            }
        };
    }
}
