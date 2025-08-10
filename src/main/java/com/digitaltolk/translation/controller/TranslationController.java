package com.digitaltolk.translation.controller;

import com.digitaltolk.translation.dto.TranslationRequest;
import com.digitaltolk.translation.dto.TranslationResponse;
import com.digitaltolk.translation.service.TranslationService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/translations")
@RequiredArgsConstructor
public class TranslationController {

    private final TranslationService service;

    @PostMapping
    public ResponseEntity<TranslationResponse> create(@RequestBody TranslationRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TranslationResponse> update(@PathVariable Long id, @RequestBody TranslationRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @GetMapping
    public ResponseEntity<Page<TranslationResponse>> getAll(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {

        if (size > 1000) size = 1000;
        return ResponseEntity.ok(service.getAll(page, size));
    }

    @GetMapping("/search/key")
    public ResponseEntity<Page<TranslationResponse>> searchByKey(@RequestParam String key, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(service.searchByKey(key, page, size));
    }

    @GetMapping("/search/tag")
    public ResponseEntity<Page<TranslationResponse>> searchByTag(@RequestParam String tag, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(service.searchByTag(tag, page, size));
    }

    @GetMapping("/search/content")
    public ResponseEntity<Page<TranslationResponse>> searchByContent(@RequestParam String content, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(service.searchByContent(content, page, size));
    }

    @GetMapping(value = "/export", produces = MediaType.APPLICATION_JSON_VALUE)
    public void exportJson(HttpServletResponse response) throws IOException {
        service.streamExport(response);
    }

}
