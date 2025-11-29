package com.xzymon.arachne.scheduler;


import com.xzymon.arachne.model.*;
import com.xzymon.arachne.repo.ListEntryRepository;
import com.xzymon.arachne.repo.StqScrapRequestRepository;
import com.xzymon.arachne.service.StooqScrapingService;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Log
public class ScheduledTask {

	@Value("${scraping.processing.requests.active}")
	private Boolean requestsProcessing;

	@Value("${scraping.processing.articles.active}")
	private Boolean articlesProcessing;

	private StooqScrapingService stooqScrapingService;
	private StqScrapRequestRepository stqScrapRequestRepository;
	private ListEntryRepository listEntryRepository;

	public ScheduledTask(StooqScrapingService stooqScrapingService, StqScrapRequestRepository stqScrapRequestRepository, ListEntryRepository listEntryRepository) {
		this.stooqScrapingService = stooqScrapingService;
		this.stqScrapRequestRepository = stqScrapRequestRepository;
		this.listEntryRepository = listEntryRepository;
		log.info("ScheduledTask created");
	}

	@Scheduled(cron = "0 * * * * *")
	public void performTask() {
		log.info("Zadanie uruchomione: ");
		scrap();
	}

	private void scrap() {
		if (requestsProcessing) {
			List<StqScrapRequest> pendingRequests = this.stqScrapRequestRepository.findByStatusOrderByCreatedDesc(StqScrapRequestStatus.NEW);
			if (pendingRequests.isEmpty()) {
				log.info("No requests to scrap");
			} else {
				pendingRequests.forEach(request -> {
					log.info("Scrapping request: " + request.toString());
					if (request.getKind().equals(StqScrapRequestKind.START_WITH)) {
						this.stooqScrapingService.enterScrapingArticlesListPagesWithConstraints(request, request.getPageNumber(), request.getUntilUrl());
						request.setStatus(StqScrapRequestStatus.FINISHED);
						request.setProcessed(LocalDateTime.now());
						stqScrapRequestRepository.save(request);
					}
					log.info("Scrapping request finished");
				});
			}
		}
		if (articlesProcessing) {
			List<ListEntry> pendingListEntries = this.listEntryRepository.findFirst30ByStatusOrderByCreatedDesc(ListEntryStatus.NEW);
			if (pendingListEntries.isEmpty()) {
				log.info("No list entries to scrap");
			} else {
				pendingListEntries.forEach(entry -> {
					log.info("Scrapping entry: " + entry.getUrl());
					stooqScrapingService.scrapeAndSaveArticle(entry);

				});
				log.info("Scrapping entries finished");
			}
		}
	}
}
