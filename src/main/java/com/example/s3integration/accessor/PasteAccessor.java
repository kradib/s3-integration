package com.example.s3integration.accessor;

public interface PasteAccessor {

    String storePaste(String paste);
    String fetchPaste(String key);
}
