package com.xzymon.arachne.service;

import com.xzymon.arachne.model.ListEntry;
import com.xzymon.arachne.model.ListEntryStatus;
import com.xzymon.arachne.repo.ListEntryRepository;
import com.xzymon.arachne.service.enhance.Enhancer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ListEntryEnhancingManagementService {

    private final ListEntryRepository listEntryRepository;

    public void runEnhancer(Enhancer enhancer, int maxId) {
        List<ListEntry> entries = listEntryRepository.findByStatusAndIdLessThanEqualOrderByCreatedAsc(ListEntryStatus.DOWNLOADED, (long) maxId);
        log.info("Enhancer '{}': found {} entries to process (maxId={})", enhancer.getName(), entries.size(), maxId);
        HashSet<Long> idsWithError = new HashSet<>();

        for (ListEntry entry : entries) {
            try {
                enhancer.enhance(entry);
                entry.setStatus(ListEntryStatus.ENHANCED);
                log.info("Enhancer '{}': enhanced entry id={}", enhancer.getName(), entry.getId());
            } catch (Exception e) {
                idsWithError.add(entry.getId());
                entry.setStatus(ListEntryStatus.ENHANCE_ERROR);
                log.error("Enhancer '{}': failed on entry id={}", enhancer.getName(), entry.getId(), e);
            }
            listEntryRepository.save(entry);
        }

        if (!idsWithError.isEmpty()) {
            log.warn("Enhancer '{}': {} entries failed to enhance", enhancer.getName(), idsWithError.size());
            log.warn("Enhancer '{}': failed ids: {}", enhancer.getName(), idsWithError);
        } 
        log.info("Enhancer '{}': finished", enhancer.getName());
    }
}
