package com.xzymon.arachne.service.runtime;

import com.xzymon.arachne.dto.ScrappingRuntimeFlagsSnapshot;
import com.xzymon.arachne.model.ScrappingRuntimeFlagsEntity;
import com.xzymon.arachne.repo.ScrappingRuntimeFlagsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScrappingRuntimeFlagsService {

    private static final long SINGLETON_ROW_ID = 1L;

    private final ScrappingRuntimeFlagsRepository repository;

    @Transactional(readOnly = true)
    public ScrappingRuntimeFlagsSnapshot getFlags() {
        ScrappingRuntimeFlagsEntity entity = repository.findById(SINGLETON_ROW_ID)
                .orElseThrow(() -> new IllegalStateException(
                        "Brak wiersza runtime_flags o id=1. Uruchom migracje Liquibase lub wstaw rekord."
                ));

        return new ScrappingRuntimeFlagsSnapshot(
                entity.isRequestsProcessingActive(),
                entity.isArticlesProcessingActive(),
                entity.getUpdatedAt()
        );
    }
}
