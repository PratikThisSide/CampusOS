package com.campus.erp.knowledge;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class DocumentStorageService {

    private final KnowledgeProperties properties;

    public DocumentStorageService(KnowledgeProperties properties) {
        this.properties = properties;
    }

    /**
     * Stores file safely using generated name (UUID + extension). Never uses original filename as path.
     * Returns absolute storage path string.
     */
    public String store(InputStream inputStream, String originalFilename, String checksum) throws IOException {
        Path storageDir = Paths.get(properties.getStoragePath()).toAbsolutePath().normalize();
        Files.createDirectories(storageDir);

        String ext = getSafeExtension(originalFilename);
        String storedName = checksum.substring(0, 12) + "_" + UUID.randomUUID() + ext;
        Path target = storageDir.resolve(storedName).normalize();

        // Ensure target is inside storageDir (path traversal protection)
        if (!target.startsWith(storageDir)) {
            throw new IOException("Invalid storage path");
        }

        Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString();
    }

    private String getSafeExtension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        if (dot < 0) return "";
        String ext = filename.substring(dot).toLowerCase();
        // Only allow known extensions
        if (ext.equals(".pdf") || ext.equals(".txt")) return ext;
        return "";
    }

    public boolean delete(String storagePath) {
        try {
            Path p = Paths.get(storagePath);
            return Files.deleteIfExists(p);
        } catch (IOException e) {
            return false;
        }
    }
}
