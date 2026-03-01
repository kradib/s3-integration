package com.example.s3integration.controller;

import com.example.s3integration.service.TextStorageService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/texts")
public class TextUploadController {

    private final TextStorageService textStorageService;

    public TextUploadController(TextStorageService textStorageService) {
        this.textStorageService = textStorageService;
    }

    @PostMapping(consumes = MediaType.TEXT_PLAIN_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> upload(@RequestBody String body) {
        String url = textStorageService.storeText(body);
        return ResponseEntity.ok(Map.of("url", url));
    }
}
