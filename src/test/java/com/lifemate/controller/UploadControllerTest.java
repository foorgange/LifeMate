package com.lifemate.controller;

import com.lifemate.dto.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UploadControllerTest {

    @TempDir
    Path tempDir;

    private UploadController controller;
    private Path uploadRoot;

    @BeforeEach
    void setUp() {
        uploadRoot = tempDir.resolve("uploads");
        controller = new UploadController();
        ReflectionTestUtils.setField(controller, "uploadDir", uploadRoot.toString());
    }

    @Test
    void validPngIsStoredUnderUploadRoot() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "avatar.png", "image/png", pngBytes());

        Result result = controller.uploadImage(file);

        assertTrue(result.getSuccess());
        Path stored = uploadRoot.resolve(result.getData().toString());
        assertTrue(Files.isRegularFile(stored));
    }

    @Test
    void fakeImageIsRejected() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "fake.png", "image/png",
                "not-an-image".getBytes(StandardCharsets.UTF_8));

        Result result = controller.uploadImage(file);

        assertFalse(result.getSuccess());
    }

    @Test
    void pathTraversalDeleteIsRejected() throws Exception {
        Path secret = tempDir.resolve("secret.txt");
        Files.write(secret, "keep".getBytes(StandardCharsets.UTF_8));

        Result result = controller.deleteBlogImg("../secret.txt");

        assertFalse(result.getSuccess());
        assertTrue(Files.exists(secret));
    }

    @Test
    void validFileCanBeDeleted() throws Exception {
        Files.createDirectories(uploadRoot);
        Path image = uploadRoot.resolve("avatar.png");
        Files.write(image, pngBytes());

        Result result = controller.deleteBlogImg("avatar.png");

        assertTrue(result.getSuccess());
        assertFalse(Files.exists(image));
    }

    private byte[] pngBytes() throws Exception {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return output.toByteArray();
    }
}
