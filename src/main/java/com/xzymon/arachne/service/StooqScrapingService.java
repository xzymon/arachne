package com.xzymon.arachne.service;

import com.xzymon.arachne.model.ListEntry;
import com.xzymon.arachne.model.StqScrapRequest;
import com.xzymon.arachne.model.StqScrapRequestKind;
import com.xzymon.arachne.utils.ArticlePage;
import com.xzymon.arachne.utils.ListPage;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class StooqScrapingService {

	@Value("${list.url.prefix}")
	private String urlPrefix;

	private final SeleniumScrapingService seleniumService;
	private final LocalFileStorageService localFileStorageService;
	private final ExtractDataService extractDataService;

	public StooqScrapingService(SeleniumScrapingService seleniumService, LocalFileStorageService localFileStorageService, ExtractDataService extractDataService) {
		this.seleniumService = seleniumService;
		this.localFileStorageService = localFileStorageService;
		this.extractDataService = extractDataService;
	}

	public ListPage scrapArticlesListPage(StqScrapRequest request, Integer pageNumber, String urlBreakingScraping) {
		log.info("Scraping page {}...", pageNumber);

		Document articlesListPageDoc = seleniumService.scrapeArticlesListPageDoc(pageNumber);

		// Zapisz surowy HTML
		localFileStorageService.storeArticlesListPageDocument(articlesListPageDoc, "stooq_list_" + pageNumber + "_" + System.currentTimeMillis());

		ListPage listPage = extractDataService.extractLimit(articlesListPageDoc, pageNumber);

		boolean untilReached = extractDataService.extractListData(articlesListPageDoc, request, pageNumber, urlBreakingScraping);
		listPage.setUntilReached(untilReached);

		return listPage;
	}

	public void enterScrapingArticlesListPagesWithConstraints(StqScrapRequest request, Integer startOnPageNumber, String urlBreakingScraping) {
		Document articlesListPageDoc = seleniumService.scrapeArticlesListPageDoc(startOnPageNumber);

		// Zapisz surowy HTML
		localFileStorageService.storeArticlesListPageDocument(articlesListPageDoc, "stooq_list_" + startOnPageNumber + "_" + System.currentTimeMillis());

		if (request.getKind().equals(StqScrapRequestKind.START_WITH)) {
			ListPage initListPage = extractDataService.extractLimit(articlesListPageDoc, request.getPageNumber());

			boolean untilReached = extractDataService.extractListData(articlesListPageDoc, request, request.getPageNumber(), request.getUntilUrl());
			initListPage.setUntilReached(untilReached);

			ListPage currentListPage = initListPage;
			Integer currentPage = request.getPageNumber();
			// Wydobądź konkretne dane (dostosuj selektory!)
			//extractNewsData(doc);
			while (!currentListPage.isUntilReached() || !currentPage.equals(currentListPage.getTotalPages())) {
				currentPage++;
				currentListPage = scrapArticlesListPage(request, currentPage, urlBreakingScraping);
			}
		}
	}

	public void scrapeAndSaveArticle(ListEntry listEntry) {
		String url = urlPrefix + listEntry.getUrl();

		waitToCheatServer();

		log.info("Scraping article {}...", url);
		Document articleDoc = seleniumService.scrapeArticleDoc(url);

		// Zapisz surowy HTML
		localFileStorageService.storeArticleDocument(articleDoc, "article_" + listEntry.getId() + "_" + System.currentTimeMillis());

		ArticlePage articlePage = extractDataService.extractArticleContentData(articleDoc);

		extractDataService.updateListEntry(listEntry, articlePage);
	}

	private static void waitToCheatServer() {
		long timeToWait = (long) (Math.random() * 10000.0);
		try {
			log.info("Wait: {}ms", timeToWait);
			Thread.sleep(timeToWait);
		} catch (InterruptedException e) {

		}
	}
}