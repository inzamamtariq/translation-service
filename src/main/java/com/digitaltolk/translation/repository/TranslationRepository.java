package com.digitaltolk.translation.repository;

import com.digitaltolk.translation.entity.Translation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TranslationRepository extends JpaRepository<Translation, Long> {

    @Query("SELECT t FROM Translation t " +
            "WHERE LOWER(t.key) LIKE LOWER(CONCAT('%', :key, '%'))")
    Page<Translation> searchByKey(@Param("key") String key, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Translation t JOIN t.tags tag " +
            "WHERE LOWER(tag) LIKE LOWER(CONCAT('%', :tag, '%'))")
    Page<Translation> searchByTag(@Param("tag") String tag, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Translation t JOIN t.translations tr " +
            "WHERE LOWER(VALUE(tr)) LIKE LOWER(CONCAT('%', :content, '%'))")
    Page<Translation> searchByContent(@Param("content") String content, Pageable pageable);
}
