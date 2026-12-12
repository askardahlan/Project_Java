package com.inventori.fnb.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class BatchReferenceStorageService {
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png");
    private final Path uploadDirectory;

    public BatchReferenceStorageService(
            @Value("${app.upload.batch-reference-dir:uploads/batch-references}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("File referensi harus berupa gambar JPG atau PNG.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Ukuran gambar referensi maksimal 5 MB.");
        }
        Path storedFile = null;
        try (var input = file.getInputStream()) {
            byte[] signature = input.readNBytes(8);
            boolean png = Arrays.equals(signature, new byte[]{(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});
            boolean jpeg = signature.length >= 3 && signature[0] == (byte) 0xff
                    && signature[1] == (byte) 0xd8 && signature[2] == (byte) 0xff;
            if ((contentType.equals("image/png") && !png) || (contentType.equals("image/jpeg") && !jpeg)) {
                throw new IllegalArgumentException("Isi file tidak sesuai dengan tipe gambar yang dipilih.");
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Gambar referensi gagal dibaca.", exception);
        }
        try (var input = file.getInputStream()) {
            var image = ImageIO.read(input);
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0
                    || (long) image.getWidth() * image.getHeight() > 40_000_000L) {
                throw new IllegalArgumentException("File yang diunggah bukan gambar JPG atau PNG yang valid.");
            }
            String extension = contentType.equals("image/png") ? ".png" : ".jpg";
            String fileName = UUID.randomUUID() + extension;
            Files.createDirectories(uploadDirectory);
            storedFile = uploadDirectory.resolve(fileName);
            try (var content = file.getInputStream()) {
                Files.copy(content, storedFile, StandardCopyOption.REPLACE_EXISTING);
            }
            return "/batch-references/" + fileName;
        } catch (IOException exception) {
            if (storedFile != null) {
                try { Files.deleteIfExists(storedFile); } catch (IOException ignored) { }
            }
            throw new IllegalStateException("Gambar referensi gagal disimpan.", exception);
        }
    }

    public void delete(String storedPath) {
        if (storedPath == null || !storedPath.startsWith("/batch-references/")) return;
        String fileName = storedPath.substring("/batch-references/".length());
        Path file = uploadDirectory.resolve(fileName).normalize();
        if (!file.getParent().equals(uploadDirectory)) return;
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {
        }
    }

    public Path getUploadDirectory() {
        return uploadDirectory;
    }
}
