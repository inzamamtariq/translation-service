package com.digitaltolk.translation.service;

import com.digitaltolk.translation.dto.TranslationRequest;
import com.digitaltolk.translation.dto.TranslationResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;

import java.io.IOException;

public interface TranslationService {
    TranslationResponse create(TranslationRequest request);

    TranslationResponse update(Long id, TranslationRequest request);

    Page<TranslationResponse> getAll(int page, int size);

    Page<TranslationResponse> searchByKey(String key, int page, int size);

    Page<TranslationResponse> searchByTag(String tag, int page, int size);

    Page<TranslationResponse> searchByContent(String content, int page, int size);

    void streamExport(HttpServletResponse response) throws IOException;
}
