package com.xzymon.arachne.service.scrap;

import org.jsoup.nodes.Document;

public interface ScrapingService {
	Document scrapeArticlesListPageDoc(int page);
	Document scrapeArticleDoc(String url);
}
