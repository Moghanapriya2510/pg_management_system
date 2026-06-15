package com.pgmanagement.controller;

import com.pgmanagement.dto.ApiResponse;
import com.pgmanagement.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Value("${upload.dir:./uploads}")
    private String uploadDir;

    /** Only images are accepted (these are complaint/maintenance photos). */
    private static final Set<String> ALLOWED_CONTENT_TYPES =
            Set.of("image/jpeg", "image/png", "image/gif", "image/webp");
    private static final long MAX_FILE_BYTES = 10L * 1024 * 1024; // 10 MB
    private static final int MAX_FILES = 10;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<List<String>>> uploadFiles(
            @RequestParam("files") MultipartFile[] files) throws IOException {

        if (files == null || files.length == 0) {
            throw new BadRequestException("No files provided");
        }
        if (files.length > MAX_FILES) {
            throw new BadRequestException("Too many files (max " + MAX_FILES + " per upload)");
        }

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new BadRequestException("One of the uploaded files is empty");
            }
            if (file.getSize() > MAX_FILE_BYTES) {
                throw new BadRequestException("File exceeds the 10 MB limit: " + file.getOriginalFilename());
            }
            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
                throw new BadRequestException("Unsupported file type: " + contentType + ". Only JPEG, PNG, GIF and WEBP images are allowed.");
            }

            // Never trust the original filename — derive a safe extension only and use a random name.
            String ext = extensionFor(contentType);
            String filename = UUID.randomUUID().toString().replace("-", "") + ext;
            Path filePath = uploadPath.resolve(filename).normalize();
            if (!filePath.startsWith(uploadPath)) { // defensive — should never happen with a UUID name
                throw new BadRequestException("Invalid file path");
            }
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            urls.add("/api/files/" + filename);
        }

        return ResponseEntity.ok(ApiResponse.success("Files uploaded", urls));
    }

    @GetMapping("/{filename:.+}")
    public ResponseEntity<byte[]> serveFile(@PathVariable String filename) throws IOException {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        // Resolve and confirm the requested file stays inside the upload directory (block path traversal).
        Path filePath = uploadPath.resolve(filename).normalize();
        if (!filePath.startsWith(uploadPath) || !Files.exists(filePath) || Files.isDirectory(filePath)) {
            return ResponseEntity.notFound().build();
        }
        byte[] content = Files.readAllBytes(filePath);
        String contentType = Files.probeContentType(filePath);
        return ResponseEntity.ok()
                .header("Content-Type", contentType != null ? contentType : "application/octet-stream")
                .body(content);
    }

    private static String extensionFor(String contentType) {
        return switch (contentType.toLowerCase()) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/gif" -> ".gif";
            case "image/webp" -> ".webp";
            default -> "";
        };
    }
}
