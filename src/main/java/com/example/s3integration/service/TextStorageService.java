package com.example.s3integration.service;

import com.example.s3integration.accessor.PasteAccessor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TextStorageService {

    private final PasteAccessor pasteAccessor;




    public String storeText(String text) {
        return pasteAccessor.storePaste(text);
    }

    public String fetchText(String key) {
        return pasteAccessor.fetchPaste(key);
    }
}

