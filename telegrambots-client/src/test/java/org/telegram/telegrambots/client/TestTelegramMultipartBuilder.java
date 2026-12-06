package org.telegram.telegrambots.client;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okio.Buffer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.location.Location;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaDocument;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaLivePhoto;
import org.telegram.telegrambots.meta.api.objects.stickers.InputSticker;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class TestTelegramMultipartBuilder {
    private TelegramMultipartBuilder multipartBuilder;

    @BeforeEach
    public void setUp() {
        multipartBuilder = new TelegramMultipartBuilder(new JsonMapper());
    }

    @Test
    public void testAddInputMediaLivePhoto() {
        try {
            ClassLoader classLoader = getClass().getClassLoader();
            File file = new File(classLoader.getResource("test_file.txt").getFile());
            InputMediaLivePhoto inputMedia = new InputMediaLivePhoto(file, "live_photo.mp4", "attach://photo.jpg");
            MultipartBody result = multipartBuilder.addMedia(inputMedia).build();
            assertNotNull(result);
            assertEquals(1, result.size()); // It only adds the main media to the builder
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    public void testAddStringPart() {
        MultipartBody result = multipartBuilder.addPart("TestPart", "TestValue").build();
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testAddObjectPart() {
        MultipartBody result = multipartBuilder.addPart("TestPart", 10000).build();
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testAddJsonPart() {
        try {
            Location location = new Location(1000d, 1000d);
            MultipartBody result = multipartBuilder.addJsonPart("TestPart", location).build();
            assertNotNull(result);
            assertEquals(1, result.size());
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    public void testAddInputFileWithoutField() {
        try {
            ClassLoader classLoader = getClass().getClassLoader();
            File file = new File(classLoader.getResource("test_file.txt").getFile());
            InputFile inputFile = new InputFile(file, "test_file.txt");
            MultipartBody result = multipartBuilder.addInputFile("testField", inputFile, false).build();
            assertNotNull(result);
            assertEquals(1, result.size());
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    public void testAddInputFileAsStreamWithoutField() {
        try {
            ClassLoader classLoader = getClass().getClassLoader();
            File file = new File(classLoader.getResource("test_file.txt").getFile());
            InputStream fileStream = Files.newInputStream(file.toPath());
            InputFile inputFile = new InputFile(fileStream, "test_file.txt");
            MultipartBody result = multipartBuilder.addInputFile("testField", inputFile, false).build();
            assertNotNull(result);
            assertEquals(1, result.size());
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    public void testAddInputFileWithField() {
        try {
            ClassLoader classLoader = getClass().getClassLoader();
            File file = new File(classLoader.getResource("test_file.txt").getFile());
            InputFile inputFile = new InputFile(file, "test_file.txt");
            MultipartBody result = multipartBuilder.addInputFile("testField", inputFile, true).build();
            assertNotNull(result);
            assertEquals(2, result.size());
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    public void testAddInputMedia() {
        try {
            ClassLoader classLoader = getClass().getClassLoader();
            File file = new File(classLoader.getResource("test_file.txt").getFile());
            InputMediaDocument inputMedia = new InputMediaDocument(file, "test_file.txt");
            MultipartBody result = multipartBuilder.addMedia(inputMedia).build();
            assertNotNull(result);
            assertEquals(1, result.size());
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    public void testAddInputMediaAsStream() {
        try {
            ClassLoader classLoader = getClass().getClassLoader();
            File file = new File(classLoader.getResource("test_file.txt").getFile());
            InputStream fileStream = Files.newInputStream(file.toPath());
            InputMediaDocument inputMedia = new InputMediaDocument(fileStream, "test_file.txt");
            MultipartBody result = multipartBuilder.addMedia(inputMedia).build();
            assertNotNull(result);
            assertEquals(1, result.size());
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    public void testAddInputFileAsStreamIsNotReadIntoMemory() throws IOException {
        AtomicBoolean streamClosed = new AtomicBoolean(false);
        InputStream stream = trackingStream("streamed content".getBytes(StandardCharsets.UTF_8), streamClosed);
        InputFile inputFile = new InputFile(stream, "test_file.txt");

        MultipartBody result = multipartBuilder.addInputFile("testField", inputFile, false).build();

        RequestBody partBody = result.part(0).body();
        assertTrue(partBody.isOneShot(), "Streaming body must be one-shot, the stream can be read only once");
        assertEquals(-1L, partBody.contentLength(), "Stream length is unknown, so chunked encoding is used");
        assertFalse(streamClosed.get(), "The stream must not be consumed while building the multipart body");

        Buffer buffer = new Buffer();
        partBody.writeTo(buffer);

        assertEquals("streamed content", buffer.readUtf8());
        assertTrue(streamClosed.get(), "The stream must be closed after the body has been written");
    }

    @Test
    public void testAddInputMediaAsStreamIsNotReadIntoMemory() throws IOException {
        AtomicBoolean streamClosed = new AtomicBoolean(false);
        InputStream stream = trackingStream("streamed media".getBytes(StandardCharsets.UTF_8), streamClosed);
        InputMediaDocument inputMedia = new InputMediaDocument(stream, "test_file.txt");

        MultipartBody result = multipartBuilder.addMedia(inputMedia).build();

        RequestBody partBody = result.part(0).body();
        assertTrue(partBody.isOneShot(), "Streaming body must be one-shot, the stream can be read only once");
        assertEquals(-1L, partBody.contentLength(), "Stream length is unknown, so chunked encoding is used");
        assertFalse(streamClosed.get(), "The stream must not be consumed while building the multipart body");

        Buffer buffer = new Buffer();
        partBody.writeTo(buffer);

        assertEquals("streamed media", buffer.readUtf8());
        assertTrue(streamClosed.get(), "The stream must be closed after the body has been written");
    }

    @Test
    public void testAddStickerSet() {
        try {
            ClassLoader classLoader = getClass().getClassLoader();
            File file = new File(classLoader.getResource("test_file.txt").getFile());
            InputFile inputFile = new InputFile(file, "test_file.txt");
            InputSticker inputSticker = InputSticker.builder()
                    .sticker(inputFile)
                    .emoji("A")
                    .format("static")
                    .build();
            MultipartBody result = multipartBuilder.addInputStickers("testField", List.of(inputSticker)).build();
            assertNotNull(result);
            assertEquals(2, result.size());
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    public void testAddSingleStickerIsSentAsObject() {
        try {
            InputSticker inputSticker = InputSticker.builder()
                    .sticker(new InputFile("FILE_ID"))
                    .emoji("A")
                    .format("static")
                    .build();
            MultipartBody result = multipartBuilder.addInputSticker("sticker", inputSticker).build();
            assertEquals(1, result.size());
            Buffer buffer = new Buffer();
            result.part(0).body().writeTo(buffer);
            assertTrue(buffer.readUtf8().startsWith("{"));
        } catch (Exception e) {
            fail(e);
        }
    }

    private static InputStream trackingStream(byte[] content, AtomicBoolean streamClosed) {
        return new ByteArrayInputStream(content) {
            @Override
            public void close() throws IOException {
                streamClosed.set(true);
                super.close();
            }
        };
    }
}
