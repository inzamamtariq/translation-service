package com.digitaltolk.translation.service;

import com.digitaltolk.translation.dto.TranslationRequest;
import com.digitaltolk.translation.dto.TranslationResponse;
import com.digitaltolk.translation.entity.Translation;
import com.digitaltolk.translation.repository.TranslationRepository;
import com.digitaltolk.translation.service.impl.TranslationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.*;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TranslationServiceTest {

    private TranslationRepository repo;
    private TranslationService service;

    @BeforeEach
    void setup() {
        repo = mock(TranslationRepository.class);
        service = new TranslationServiceImpl(repo);
    }

    @Test
    void getAll_isPaginated_andMapsDtos() {
        Translation t = sampleEntity(1L, "home.title", Map.of("en", "Home"), List.of("homepage"));
        Page<Translation> page = new PageImpl<>(List.of(t), PageRequest.of(0, 10, Sort.by("id")), 1);

        when(repo.findAll(any(Pageable.class))).thenReturn(page);

        Page<TranslationResponse> result = service.getAll(0, 10);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getKey()).isEqualTo("home.title");
    }

    @Test
    void searchByKey_isPaginated() {
        Translation t = sampleEntity(2L, "welcome.message", Map.of("en", "Welcome"), List.of("common"));
        when(repo.searchByKey(eq("welcome"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(t), PageRequest.of(0, 5), 7));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        Page<TranslationResponse> page = service.searchByKey("welcome", 0, 5);

        verify(repo).searchByKey(eq("welcome"), pageableCaptor.capture());
        Pageable used = pageableCaptor.getValue();
        assertThat(used.getPageNumber()).isEqualTo(0);
        assertThat(used.getPageSize()).isEqualTo(5);

        assertThat(page.getTotalElements()).isEqualTo(7);
        assertThat(page.getContent().get(0).getKey()).isEqualTo("welcome.message");
    }

    @Test
    void searchByTag_isPaginated() {
        Translation t = sampleEntity(3L, "logout.button", Map.of("en", "Logout"), List.of("header", "desktop"));
        when(repo.searchByTag(eq("desk"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(t), PageRequest.of(1, 2), 4));

        Page<TranslationResponse> page = service.searchByTag("desk", 1, 2);

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getTags()).contains("desktop");
        assertThat(page.getTotalElements()).isEqualTo(4);
    }

    @Test
    void searchByContent_isPaginated() {
        Translation t = sampleEntity(4L, "greeting", Map.of("en", "Hello world"), List.of("common"));
        when(repo.searchByContent(eq("hello"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(t), PageRequest.of(0, 20), 21));

        Page<TranslationResponse> page = service.searchByContent("hello", 0, 20);

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getTranslations().get("en")).isEqualTo("Hello world");
        assertThat(page.getTotalElements()).isEqualTo(21);
    }

    @Test
    void create_savesEntity_andMapsBack() {
        TranslationRequest req = new TranslationRequest();
        req.setKey("about.title");
        req.setTranslations(Map.of("en", "About"));
        req.setTags(List.of("about", "common"));

        when(repo.save(any())).thenAnswer(inv -> {
            Translation e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        TranslationResponse dto = service.create(req);

        ArgumentCaptor<Translation> captor = ArgumentCaptor.forClass(Translation.class);
        verify(repo).save(captor.capture());
        Translation saved = captor.getValue();

        assertThat(saved.getKey()).isEqualTo("about.title");
        assertThat(dto.getId()).isEqualTo(10L);
        assertThat(dto.getTranslations().get("en")).isEqualTo("About");
    }

    @Test
    void update_overwritesExisting() {
        Translation existing = sampleEntity(11L, "home.title", Map.of("en", "Home"), List.of("homepage"));
        when(repo.findById(11L)).thenReturn(Optional.of(existing));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TranslationRequest req = new TranslationRequest();
        req.setKey("home.title");
        req.setTranslations(Map.of("en", "Homepage", "fr", "Accueil"));
        req.setTags(List.of("homepage", "desktop"));

        TranslationResponse dto = service.update(11L, req);

        assertThat(dto.getTranslations().get("en")).isEqualTo("Homepage");
        assertThat(dto.getTranslations().get("fr")).isEqualTo("Accueil");
        assertThat(dto.getTags()).contains("desktop");
    }

    @Test
    void streamExport_writesJson() throws Exception {
        var repo = mock(TranslationRepository.class);
        var svc = new TranslationServiceImpl(repo);

        var t1 = new Translation();
        t1.setKey("home.title");
        t1.setTranslations(Map.of("en", "Home", "fr", "Accueil"));

        when(repo.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(t1), PageRequest.of(0, 5000, Sort.by("id")), 1))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(1, 5000, Sort.by("id")), 1));

        var resp = new MockHttpServletResponse();

        svc.streamExport(resp);

        String body = resp.getContentAsString();
        assertThat(body).contains("\"en\"");
        assertThat(body).contains("\"home.title\"");
        assertThat(body).contains("\"Home\"");
    }

    private Translation sampleEntity(Long id, String key, Map<String, String> map, List<String> tags) {
        Translation t = new Translation();
        t.setId(id);
        t.setKey(key);
        t.setTranslations(map);
        t.setTags(tags);
        return t;
    }
}

