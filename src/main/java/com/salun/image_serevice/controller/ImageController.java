package com.salun.image_serevice.controller;

import com.salun.image_serevice.entity.ImageMetadata;
import com.salun.image_serevice.repository.ImageMetadataRepository;
import com.salun.image_serevice.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/images")
public class ImageController {

    private final S3Service s3Service;
    private final ImageMetadataRepository repository;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadImage(@RequestParam MultipartFile file,
                                         @RequestParam String captainId) throws IOException {
        String imageUrl = s3Service.uploadFile(file);

        ImageMetadata metadata = ImageMetadata.builder()
                .imageUrl(imageUrl)
                .captainId(captainId)
                .createdDate(LocalDateTime.now())
                .modifiedDate(LocalDateTime.now())
                .build();

        repository.save(metadata);

        return ResponseEntity.ok(metadata);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateImage(@PathVariable Long id,
                                         @RequestParam MultipartFile file,
                                         @RequestParam String adminId) throws IOException {
        Optional<ImageMetadata> optional = repository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ImageMetadata existing = optional.get();
        String newUrl = s3Service.uploadFile(file);
        existing.setImageUrl(newUrl);
        existing.setAdminId(adminId);
        existing.setModifiedDate(LocalDateTime.now());

        repository.save(existing);
        return ResponseEntity.ok(existing);
    }
}