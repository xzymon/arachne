package com.xzymon.arachne.scheduler;


import com.xzymon.arachne.dto.ScrappingRuntimeFlagsSnapshot;
import com.xzymon.arachne.model.*;
import com.xzymon.arachne.repo.ListEntryRepository;
import com.xzymon.arachne.repo.StqScrapRequestRepository;
import com.xzymon.arachne.service.ScrapingManagementService;
import com.xzymon.arachne.service.runtime.ScrappingRuntimeFlagsService;
import lombok.extern.java.Log;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Log
public class ScheduledTask {

	private ScrappingRuntimeFlagsSnapshot runtimeFlagsSnapshot;

	private ScrapingManagementService scrapingManagementService;
	private ScrappingRuntimeFlagsService scrapingRuntimeFlagsService;
	private StqScrapRequestRepository stqScrapRequestRepository;
	private ListEntryRepository listEntryRepository;

	public ScheduledTask(ScrapingManagementService scrapingManagementService,
						 ScrappingRuntimeFlagsService scrapingRuntimeFlagsService,
						 StqScrapRequestRepository stqScrapRequestRepository,
						 ListEntryRepository listEntryRepository) {
		this.scrapingManagementService = scrapingManagementService;
		this.scrapingRuntimeFlagsService = scrapingRuntimeFlagsService;
		this.stqScrapRequestRepository = stqScrapRequestRepository;
		this.listEntryRepository = listEntryRepository;
		log.info("ScheduledTask created");
	}

	@Scheduled(cron = "0 * * * * *")
	public void performTask() {
		log.info("Zadanie uruchomione: ");
		runtimeFlagsSnapshot = scrapingRuntimeFlagsService.getFlags();
		scrap();
	}

	private void scrap() {
		if (runtimeFlagsSnapshot.requestsProcessingActive()) {
			List<StqScrapRequest> pendingRequests = this.stqScrapRequestRepository.findByStatusOrderByCreatedDesc(StqScrapRequestStatus.NEW);
			if (pendingRequests.isEmpty()) {
				log.info("No requests to scrap");
			} else {
				pendingRequests.forEach(request -> {
					log.info("Scrapping request: " + request.toString());
					if (request.getKind().equals(StqScrapRequestKind.START_WITH)) {
						this.scrapingManagementService.enterScrapingArticlesListPagesWithConstraints(request, request.getPageNumber(), request.getUntilUrl());
						request.setStatus(StqScrapRequestStatus.FINISHED);
						request.setProcessed(LocalDateTime.now());
						stqScrapRequestRepository.save(request);
					}
					log.info("Scrapping request finished");
				});
			}
		}
		if (runtimeFlagsSnapshot.articlesProcessingActive()) {
			List<ListEntry> pendingListEntries = this.listEntryRepository.findFirst30ByStatusOrderByCreatedDesc(ListEntryStatus.NEW);
			if (pendingListEntries.isEmpty()) {
				log.info("No list entries to scrap");
			} else {
				pendingListEntries.forEach(entry -> {
					 log.info("Scrapping entry: " + entry.getUrl());
					scrapingManagementService.scrapeAndSaveArticle(entry);

				});
				log.info("Scrapping entries finished");
			}
		}
	}
}
