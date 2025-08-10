package com.digitaltolk.translation.service.impl;

import com.digitaltolk.translation.dto.TranslationRequest;
import com.digitaltolk.translation.dto.TranslationResponse;
import com.digitaltolk.translation.entity.Translation;
import com.digitaltolk.translation.repository.TranslationRepository;
import com.digitaltolk.translation.service.TranslationService;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TranslationServiceImpl implements TranslationService {

    private final TranslationRepository repo;

    private static int clampSize(int size) {
        return Math.min(Math.max(size, 1), 1000);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TranslationResponse> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, clampSize(size), Sort.by("id").ascending());
        return repo.findAll(pageable).map(this::mapToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TranslationResponse> searchByKey(String key, int page, int size) {
        Pageable pageable = PageRequest.of(page, clampSize(size), Sort.by("id").ascending());
        return repo.searchByKey(key, pageable).map(this::mapToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TranslationResponse> searchByTag(String tag, int page, int size) {
        Pageable pageable = PageRequest.of(page, clampSize(size), Sort.by("id").ascending());
        return repo.searchByTag(tag, pageable).map(this::mapToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TranslationResponse> searchByContent(String content, int page, int size) {
        Pageable pageable = PageRequest.of(page, clampSize(size), Sort.by("id").ascending());
        return repo.searchByContent(content, pageable).map(this::mapToDto);
    }


    private TranslationResponse mapToDto(Translation t) {
        return TranslationResponse.builder()
                .id(t.getId())
                .key(t.getKey())
                .translations(t.getTranslations())
                .tags(t.getTags())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }


    @Override
    @Transactional(readOnly = true)
    public void streamExport(HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        JsonFactory factory = new JsonFactory();
        JsonGenerator g = factory.createGenerator(response.getOutputStream());
        g.writeStartObject();

        int page = 0, size = 5000;
        Page<Translation> chunk;
        do {
            chunk = repo.findAll(PageRequest.of(page++, size, Sort.by("id").ascending()));

            Map<String, Map<String, String>> locales = new HashMap<>();
            for (Translation t : chunk.getContent()) {
                if (t.getTranslations() == null) continue;
                for (var e : t.getTranslations().entrySet()) {
                    locales.computeIfAbsent(e.getKey(), k -> new HashMap<>())
                            .put(t.getKey(), e.getValue());
                }
            }

            for (var localeEntry : locales.entrySet()) {
                String locale = localeEntry.getKey();
                Map<String, String> kv = localeEntry.getValue();

                g.writeFieldName(locale);
                g.writeStartObject();
                for (var kvEntry : kv.entrySet()) {
                    g.writeStringField(kvEntry.getKey(), kvEntry.getValue());
                }
                g.writeEndObject();
            }

            g.flush();
        } while (!chunk.isLast());

        g.writeEndObject();
        g.flush();
    }


    @Override
    public TranslationResponse create(TranslationRequest request) {
        Translation entity = Translation.builder()
                .key(request.getKey())
                .translations(request.getTranslations())
                .tags(request.getTags())
                .build();
        repo.save(entity);
        return mapToDto(entity);
    }

    @Override
    public TranslationResponse update(Long id, TranslationRequest request) {
        Translation existing = repo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Translation not found"));

        existing.setKey(request.getKey());
        existing.setTranslations(request.getTranslations());
        existing.setTags(request.getTags());

        repo.save(existing);
        return mapToDto(existing);
    }
}

