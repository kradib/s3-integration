package com.example.s3integration.accessor;

import com.example.s3integration.exception.S3AccessorNonRetryableException;
import com.example.s3integration.exception.S3AccessorRetryableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@Slf4j
public class S3Accessor implements PasteAccessor{

    public final S3Client s3Client;
    private final String bucket;
    private final String baseFolder;


    @Autowired
    public S3Accessor(S3Client s3Client,
                              @Value("${app.s3.bucket}") String bucket,
                              @Value("${app.s3.folder:texts}") String baseFolder) {
        this.s3Client = s3Client;
        this.bucket = bucket;
        this.baseFolder = baseFolder.endsWith("/") ? baseFolder.substring(0, baseFolder.length() - 1) : baseFolder;
    }

    @Override
    public String storePaste(String paste) {
        String key = baseFolder + "/" + UUID.randomUUID() + ".txt";
        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType("text/plain")
                .build();

        try {
            s3Client.putObject(putRequest, RequestBody.fromString(paste));
        } catch (S3Exception e) {
            throw new IllegalStateException("Failed to upload text to S3: " + e.awsErrorDetails().errorMessage(), e);
        }

        return String.format("s3://%s/%s", bucket, key);
    }

    @Override
    public String fetchPaste(String key) {
        final GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        try  {
            var s3Object = s3Client.getObject(getObjectRequest);
            return new String(s3Object.readAllBytes(), StandardCharsets.UTF_8);
        } catch (S3Exception s3Exception) {
            if(s3Exception.retryable()) {
                throw new S3AccessorRetryableException(s3Exception.getMessage(), s3Exception);
            } else {
                throw new S3AccessorNonRetryableException(s3Exception.getMessage(), , s3Exception);
            }
        } catch (IOException ioException) {
            throw new S3AccessorRetryableException(ioException.getMessage(), ioException);
        }
    }
}



//Retyable & Non-Retryable