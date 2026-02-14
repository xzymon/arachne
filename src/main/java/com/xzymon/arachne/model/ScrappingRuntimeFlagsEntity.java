package com.xzymon.arachne.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "scrapping_runtime_flags")
public class ScrappingRuntimeFlagsEntity {

    @Id
    private Long id;

    @Column(name = "requests_processing_active", nullable = false)
    private boolean requestsProcessingActive;

    @Column(name = "articles_processing_active", nullable = false)
    private boolean articlesProcessingActive;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
