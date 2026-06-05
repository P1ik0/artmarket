package com.artmarket.service;

import com.artmarket.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class FileUploadService {

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");
    private static final long MAX_IMAGE_BYTES = 50L * 1024 * 1024;
    private static final long MAX_FILE_BYTES = 100L * 1024 * 1024;

    @Value("${app.upload.path:./uploads}")
    private String uploadPath;

    private Path rootLocation;

    @PostConstruct
    public void init() {
        rootLocation = Paths.get(uploadPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    public String uploadImage(MultipartFile file) {
        validateNotEmpty(file);
        String ext = getExtension(file.getOriginalFilename());
        if (!IMAGE_EXTENSIONS.contains(ext.toLowerCase())) {
            throw new BusinessException("Image must be jpg, jpeg, png, gif, or webp");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new BusinessException("Image size must not exceed 50MB");
        }
        return store(file, ext);
    }

    public String uploadFile(MultipartFile file) {
        validateNotEmpty(file);
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new BusinessException("File size must not exceed 100MB");
        }
        String ext = getExtension(file.getOriginalFilename());
        return store(file, ext);
    }

    public Resource loadFile(String filename) {
        try {
            Path file = rootLocation.resolve(filename).normalize();
            if (!file.startsWith(rootLocation)) {
                throw new BusinessException("Invalid file path");
            }
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new BusinessException("File not found: " + filename);
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new BusinessException("File not found: " + filename);
        }
    }

    private String store(MultipartFile file, String ext) {
        String filename = UUID.randomUUID() + "." + ext;
        try {
            Files.copy(file.getInputStream(), rootLocation.resolve(filename),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BusinessException("Failed to store file: " + e.getMessage());
        }
        return "/api/files/" + filename;
    }

    private void validateNotEmpty(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("File must not be empty");
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "bin";
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}
