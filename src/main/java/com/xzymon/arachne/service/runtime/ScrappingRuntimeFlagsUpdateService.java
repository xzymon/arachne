package com.xzymon.arachne.service.runtime;

import java.time.Instant;

import com.xzymon.arachne.model.ScrappingRuntimeFlagsEntity;
import com.xzymon.arachne.repo.ScrappingRuntimeFlagsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScrappingRuntimeFlagsUpdateService {

    private static final long SINGLETON_ROW_ID = 1L;

    private final ScrappingRuntimeFlagsRepository repository;
    private final ScrappingRuntimeFlagsService runtimeFlagsService;

    @Transactional
    public void update(Boolean requestsActive, Boolean articlesActive) {
        ScrappingRuntimeFlagsEntity entity = repository.findById(SINGLETON_ROW_ID)
                .orElseThrow(() -> new IllegalStateException("Brak runtime_flags id=1"));

        if (requestsActive != null) {
            entity.setRequestsProcessingActive(requestsActive);
        }
        if (articlesActive != null) {
            entity.setArticlesProcessingActive(articlesActive);
        }

        entity.setUpdatedAt(Instant.now());
        repository.save(entity);
    }
}
