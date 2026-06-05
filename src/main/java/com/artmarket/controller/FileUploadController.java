package com.artmarket.controller;

import com.artmarket.service.FileUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "File Upload", description = "Upload and retrieve files")
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @PostMapping("/api/upload/avatar")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload avatar image")
    public ResponseEntity<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String url = fileUploadService.uploadImage(file);
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/api/upload/banner")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload profile banner image")
    public ResponseEntity<Map<String, String>> uploadBanner(@RequestParam("file") MultipartFile file) {
        String url = fileUploadService.uploadImage(file);
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/api/upload/portfolio")
    @PreAuthorize("hasRole('ARTIST')")
    @Operation(summary = "Upload portfolio image")
    public ResponseEntity<Map<String, String>> uploadPortfolio(@RequestParam("file") MultipartFile file) {
        String url = fileUploadService.uploadImage(file);
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/api/upload/chat")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload image for chat (accessible to all authenticated users)")
    public ResponseEntity<Map<String, String>> uploadChat(@RequestParam("file") MultipartFile file) {
        String url = fileUploadService.uploadImage(file);
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/api/upload/result")
    @PreAuthorize("hasRole('ARTIST')")
    @Operation(summary = "Upload order result file")
    public ResponseEntity<Map<String, String>> uploadResult(@RequestParam("file") MultipartFile file) {
        String url = fileUploadService.uploadFile(file);
        return ResponseEntity.ok(Map.of("url", url));
    }

    @GetMapping("/api/files/{filename:.+}")
    @Operation(summary = "Download a file by name")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        Resource resource = fileUploadService.loadFile(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + resource.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
