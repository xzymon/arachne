package com.xzymon.arachne.controller.v1;

import com.xzymon.arachne.service.RegisterRequestService;
import com.xzymon.arachne.service.ScrapingManagementService;
import com.xzymon.arachne.service.scrap.ScrapingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/stq-scrap")
@Slf4j
public class StqScrapEntryPointController {

	private ScrapingService scrapingService;
	private ScrapingManagementService scrapingManagementService;
	private RegisterRequestService registerRequestService;

	public StqScrapEntryPointController(ScrapingService scrapingService, ScrapingManagementService scrapingManagementService, RegisterRequestService registerRequestService) {
		this.scrapingService = scrapingService;
		this.scrapingManagementService = scrapingManagementService;
		this.registerRequestService = registerRequestService;
	}

	@GetMapping("/start")
	public void startOnPage(@RequestParam int pageNumber) {
		//this.scrapingService.startScraping(pageNumber);
		Long id = this.registerRequestService.registerStartRequest(pageNumber, null);
		//this.stooqScrapingService.scrapeAndSaveStooqNews(pageNumber);
		log.info("Scraping request registered with id: {} for pageNumber: {}, and will scrap to the end", id, pageNumber);
	}

	@GetMapping("/startUntil")
	public void startOnPageUntil(@RequestParam int pageNumber, @RequestParam String untilUrl) {
		//this.scrapingService.startScraping(pageNumber);
		Long id = this.registerRequestService.registerStartRequest(pageNumber, untilUrl);
		//this.stooqScrapingService.scrapeAndSaveStooqNews(pageNumber);
		log.info("Scraping request registered with id: {} for pageNumber: {} and untilUrl: {}", id, pageNumber, untilUrl);
	}

	/*
	@GetMapping("/last_1k")
	public void last1K() {
		//this.scrapingService.startScraping(pageNumber);
		this.stooqScrapingService.scrapeAndSaveStooqNews(pageNumber);
	}*/
}
