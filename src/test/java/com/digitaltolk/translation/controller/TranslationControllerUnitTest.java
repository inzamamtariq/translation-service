package com.digitaltolk.translation.controller;

import com.digitaltolk.translation.dto.TranslationRequest;
import com.digitaltolk.translation.dto.TranslationResponse;
import com.digitaltolk.translation.service.TranslationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class TranslationControllerUnitTest {

    private MockMvc mvc;
    private TranslationService service;
    private ObjectMapper om;

    @BeforeEach
    void setup() {
        service = mock(TranslationService.class);
        mvc = standaloneSetup(new TranslationController(service)).build();
        om = new ObjectMapper();
    }

    @Test
    void create_returnsDto() throws Exception {
        TranslationRequest req = new TranslationRequest();
        req.setKey("home.title");
        req.setTranslations(Map.of("en","Home"));
        req.setTags(List.of("homepage"));

        TranslationResponse resp = TranslationResponse.builder()
                .id(1L).key("home.title").translations(Map.of("en","Home")).tags(List.of("homepage"))
                .build();

        when(service.create(ArgumentMatchers.any(TranslationRequest.class))).thenReturn(resp);

        mvc.perform(post("/api/translations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.key", is("home.title")));
    }

    @Test
    void update_returnsDto() throws Exception {
        TranslationRequest req = new TranslationRequest();
        req.setKey("home.title");
        req.setTranslations(Map.of("en","Homepage"));
        req.setTags(List.of("homepage","desktop"));

        TranslationResponse resp = TranslationResponse.builder()
                .id(5L).key("home.title").translations(Map.of("en","Homepage")).tags(List.of("homepage","desktop"))
                .build();

        when(service.update(eq(5L), any())).thenReturn(resp);

        mvc.perform(put("/api/translations/{id}", 5)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(5)))
                .andExpect(jsonPath("$.translations.en", is("Homepage")));
    }

    @Test
    void getAll_paginated_ok() throws Exception {
        Page<TranslationResponse> page = new PageImpl<>(
                List.of(TranslationResponse.builder().id(1L).key("k").translations(Map.of("en","v")).build()),
                PageRequest.of(0, 10, Sort.by("id")), 1
        );

        when(service.getAll(0, 10)).thenReturn(page);

        mvc.perform(get("/api/translations").param("page","0").param("size","10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements", is(1)));
    }

    @Test
    void searchByKey_paginated_ok() throws Exception {
        Page<TranslationResponse> page = new PageImpl<>(
                List.of(TranslationResponse.builder().id(2L).key("welcome").translations(Map.of("en","Welcome")).build()),
                PageRequest.of(0, 5), 7
        );
        when(service.searchByKey("wel", 0, 5)).thenReturn(page);

        mvc.perform(get("/api/translations/search/key")
                        .param("key","wel").param("page","0").param("size","5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].key", is("welcome")))
                .andExpect(jsonPath("$.totalElements", is(7)));
    }

    @Test
    void searchByTag_paginated_ok() throws Exception {
        Page<TranslationResponse> page = new PageImpl<>(
                List.of(TranslationResponse.builder().id(3L).key("logout").tags(List.of("desktop")).build()),
                PageRequest.of(1, 2), 4
        );
        when(service.searchByTag("desk", 1, 2)).thenReturn(page);

        mvc.perform(get("/api/translations/search/tag")
                        .param("tag","desk").param("page","1").param("size","2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tags", hasItem("desktop")))
                .andExpect(jsonPath("$.totalElements", is(4)));
    }

    @Test
    void searchByContent_paginated_ok() throws Exception {
        Page<TranslationResponse> page = new PageImpl<>(
                List.of(TranslationResponse.builder().id(4L).key("greeting").translations(Map.of("en","Hello")).build()),
                PageRequest.of(0, 20), 21
        );
        when(service.searchByContent("hello", 0, 20)).thenReturn(page);

        mvc.perform(get("/api/translations/search/content")
                        .param("content","hello").param("page","0").param("size","20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].translations.en", is("Hello")))
                .andExpect(jsonPath("$.totalElements", is(21)));
    }

    @Test
    void export_delegates_andReturnsOk() throws Exception {
        doAnswer(inv -> {
            jakarta.servlet.http.HttpServletResponse resp =
                    (jakarta.servlet.http.HttpServletResponse) inv.getArgument(0);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"en\":{\"home.title\":\"Home\"}}");
            resp.getWriter().flush();
            return null;
        }).when(service).streamExport(any());

        mvc.perform(get("/api/translations/export"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"home.title\"")));
    }
}
