package com.inventori.fnb.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ItemImageStorageService {
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png");
    private final Path uploadDirectory;

    public ItemImageStorageService(@Value("${app.upload.item-image-dir:uploads/item-images}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(contentType) || file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Gambar barang harus berupa JPG atau PNG maksimal 5 MB.");
        }
        try (var input = file.getInputStream()) {
            var image = ImageIO.read(input);
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0
                    || (long) image.getWidth() * image.getHeight() > 40_000_000L) {
                throw new IllegalArgumentException("File yang diunggah bukan gambar JPG atau PNG yang valid.");
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Gambar barang gagal dibaca.", exception);
        }
        String extension = contentType.equals("image/png") ? ".png" : ".jpg";
        Path storedFile = uploadDirectory.resolve(UUID.randomUUID() + extension);
        try {
            Files.createDirectories(uploadDirectory);
            try (var input = file.getInputStream()) {
                Files.copy(input, storedFile, StandardCopyOption.REPLACE_EXISTING);
            }
            return "/item-images/" + storedFile.getFileName();
        } catch (IOException exception) {
            try { Files.deleteIfExists(storedFile); } catch (IOException ignored) { }
            throw new IllegalStateException("Gambar barang gagal disimpan.", exception);
        }
    }

    public void delete(String storedPath) {
        if (storedPath == null || !storedPath.startsWith("/item-images/")) return;
        Path file = uploadDirectory.resolve(storedPath.substring("/item-images/".length())).normalize();
        if (!file.getParent().equals(uploadDirectory)) return;
        try { Files.deleteIfExists(file); } catch (IOException ignored) { }
    }

    public Path getUploadDirectory() { return uploadDirectory; }
}
