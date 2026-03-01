package com.example.s3integration.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import java.util.UUID;

@Service
public class TextStorageService {

    private final S3Client s3Client;
    private final String bucket;
    private final String baseFolder;

    public TextStorageService(S3Client s3Client,
                              @Value("${app.s3.bucket}") String bucket,
                              @Value("${app.s3.folder:texts}") String baseFolder) {
        this.s3Client = s3Client;
        this.bucket = bucket;
        this.baseFolder = baseFolder.endsWith("/") ? baseFolder.substring(0, baseFolder.length() - 1) : baseFolder;
    }

    public String storeText(String text) {
        String key = baseFolder + "/" + UUID.randomUUID() + ".txt";
        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType("text/plain")
                .build();

        try {
            s3Client.putObject(putRequest, RequestBody.fromString(text));
        } catch (S3Exception e) {
            throw new IllegalStateException("Failed to upload text to S3: " + e.awsErrorDetails().errorMessage(), e);
        }

        return String.format("s3://%s/%s", bucket, key);
    }
}
