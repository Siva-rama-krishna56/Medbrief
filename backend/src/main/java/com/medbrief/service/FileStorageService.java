package com.medbrief.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    public record StoredFile(String originalFilename, String storedPath, String fileType) {}

    private final Path root = Paths.get("uploads/reports");

    public StoredFile store(MultipartFile file) {
        String original = sanitize(file.getOriginalFilename());
        String extension = extensionOf(original);
        String storedName = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(root);
            Path target = root.resolve(storedName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return new StoredFile(original, target.toString(), file.getContentType());
        } catch (Exception e) {
            throw new RuntimeException("Could not store file", e);
        }
    }

    public void delete(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(storedPath));
        } catch (Exception e) {
            // Log but don't throw - file may already be missing
            System.err.println("Warning: could not delete file " + storedPath + ": " + e.getMessage());
        }
    }

    private String sanitize(String filename) {
        if (filename == null || filename.isBlank()) {
            return "report";
        }
        String clean = filename.replaceAll("[^A-Za-z0-9._-]", "_");
        return clean.isBlank() ? "report" : clean;
    }

    private String extensionOf(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot).toLowerCase();
    }
}