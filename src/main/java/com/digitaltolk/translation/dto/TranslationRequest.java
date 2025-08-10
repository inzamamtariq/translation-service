package com.digitaltolk.translation.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class TranslationRequest {
    private String key;
    private Map<String, String> translations;
    private List<String> tags;
}
