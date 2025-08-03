package com.salun.image_serevice.service;

import com.salun.image_serevice.properties.S3Properties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
public class S3Service {

    private final S3Properties s3Properties;

    private final S3Client s3Client = S3Client.builder()
            .endpointOverride(URI.create(s3Properties.getEndpoint())) // for MinIO
            .credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(s3Properties.getAccessKey(), s3Properties.getSecretKey())))
            .region(Region.US_EAST_1)
            .forcePathStyle(true)
            .build();

    private final String BUCKET_NAME = s3Properties.getBucket();

    public String uploadFile(MultipartFile file) throws IOException {
        String key = "uploads/" + System.currentTimeMillis() + "_" + file.getOriginalFilename();

        Path tempFile = Files.createTempFile("upload-", file.getOriginalFilename());
        file.transferTo(tempFile);

        s3Client.putObject(PutObjectRequest.builder()
                        .bucket(BUCKET_NAME)
                        .key(key)
                        .contentType(file.getContentType())
                        .build(),
                tempFile);

        Files.delete(tempFile);

        return s3Properties.getEndpoint() + BUCKET_NAME + "/" + key;
    }
}
