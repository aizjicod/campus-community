
package com.campuscommunity.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

import javax.servlet.http.Part;

/**
 * Handles safe storage of uploaded post images.
 */
public final class ImageUploadUtil {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private ImageUploadUtil() {
    }

    /**
     * Saves an uploaded image and returns its relative path.
     * Returns null if no file was uploaded.
     */
    public static String saveImage(Part part)
            throws IOException {

        if (part == null || part.getSize() == 0) {
            return null;
        }

        if (part.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Image must not exceed 5 MB.");
        }

        String contentType = part.getContentType();

        String extension;

        if ("image/jpeg".equalsIgnoreCase(contentType)) {
            extension = ".jpg";
        } else if ("image/png".equalsIgnoreCase(contentType)) {
            extension = ".png";
        } else if ("image/webp".equalsIgnoreCase(contentType)) {
            extension = ".webp";
        } else {
            throw new IllegalArgumentException(
                    "Only JPEG, PNG and WebP images are allowed.");
        }

        String filename = UUID.randomUUID().toString() + extension;

        Path uploadDirectory = Paths.get(
                AppConfig.get("upload.dir")
        ).toAbsolutePath().normalize();

        Files.createDirectories(uploadDirectory);

        Path destination = uploadDirectory.resolve(filename).normalize();

        if (!destination.getParent().equals(uploadDirectory)) {
            throw new IOException("Invalid upload destination.");
        }

        try (InputStream input = part.getInputStream()) {
            Files.copy(input, destination,
                    StandardCopyOption.REPLACE_EXISTING);
        }

        return filename;
    }

    /**
     * Deletes a previously uploaded image file.
     */
    public static void deleteImage(String relativePath)
            throws IOException {

        if (relativePath == null || relativePath.trim().isEmpty()) {
            return;
        }

        // Only accept generated UUID filenames with supported extensions.
        String filename = Paths.get(relativePath).getFileName().toString();

        if (!filename.matches(
                "[a-fA-F0-9-]{36}\\.(jpg|png|webp)")) {
            throw new IllegalArgumentException("Invalid image path.");
        }

        Path uploadDirectory = Paths.get(
                AppConfig.get("upload.dir")
        ).toAbsolutePath().normalize();

        Path image = uploadDirectory.resolve(filename).normalize();

        if (!image.getParent().equals(uploadDirectory)) {
            throw new IOException("Invalid image path.");
        }

        Files.deleteIfExists(image);
    }
}
