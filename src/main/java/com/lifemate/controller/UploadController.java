package com.lifemate.controller;

import cn.hutool.core.util.StrUtil;
import com.lifemate.dto.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** 图片上传接口：仅允许真实图片，删除时限制在上传根目录内。 */
@Slf4j
@RestController
@RequestMapping("/upload")
public class UploadController {

    private static final Set<String> ALLOWED_EXTENSIONS =
            new HashSet<>(Arrays.asList("png", "jpg", "jpeg", "gif"));
    private static final Set<String> ALLOWED_CONTENT_TYPES =
            new HashSet<>(Arrays.asList(MediaType.IMAGE_PNG_VALUE,
                    MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE));

    @Value("${lifemate.upload-dir:uploads}")
    private String uploadDir;

    @PostMapping("blog")
    public Result uploadImage(@RequestParam("file") MultipartFile image) {
        try {
            String originalFilename = image.getOriginalFilename();
            if (StrUtil.isBlank(originalFilename)) {
                return Result.fail("文件名不能为空");
            }
            String suffix = StrUtil.subAfter(originalFilename, ".", true)
                    .toLowerCase(Locale.ROOT);
            if (!ALLOWED_EXTENSIONS.contains(suffix)
                    || !ALLOWED_CONTENT_TYPES.contains(image.getContentType())) {
                return Result.fail("仅支持 PNG、JPG、JPEG 或 GIF 图片");
            }
            if (image.isEmpty() || ImageIO.read(image.getInputStream()) == null) {
                return Result.fail("图片内容无效");
            }

            String relativePath = createNewFileName(suffix);
            Path target = uploadRoot().resolve(relativePath).normalize();
            Files.createDirectories(target.getParent());
            image.transferTo(target.toFile());
            log.debug("文件上传成功，{}", relativePath);
            return Result.ok(relativePath);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.fail("文件上传失败");
        }
    }

    @DeleteMapping("/blog")
    public Result deleteBlogImg(@RequestParam("name") String filename) {
        try {
            Path root = uploadRoot();
            Path target = root.resolve(filename).normalize();
            if (!target.startsWith(root) || Files.isSymbolicLink(target)
                    || !Files.isRegularFile(target)) {
                return Result.fail("错误的文件名称");
            }
            Files.delete(target);
            return Result.ok();
        } catch (IOException e) {
            log.error("删除文件失败", e);
            return Result.fail("删除文件失败");
        }
    }

    private String createNewFileName(String suffix) {
        String name = UUID.randomUUID().toString();
        int hash = name.hashCode();
        int d1 = hash & 0xF;
        int d2 = (hash >> 4) & 0xF;
        return StrUtil.format("blogs/{}/{}/{}.{}", d1, d2, name, suffix);
    }

    private Path uploadRoot() throws IOException {
        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
        return root;
    }
}
