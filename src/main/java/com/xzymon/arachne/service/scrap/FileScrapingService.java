package com.xzymon.arachne.service.scrap;

import com.xzymon.arachne.service.LocalFileStorageService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Profile(value = "test")
public class FileScrapingService implements ScrapingService {

	private final Map<Integer, String> pageNumberToListPageFileNamePartMap = new HashMap<>();
	private final Map<String, String> fullUrlToArticleFileNamePartMap = new HashMap<>();

	private final LocalFileStorageService localFileStorageService;

	public FileScrapingService(LocalFileStorageService localFileStorageService) {
		this.localFileStorageService = localFileStorageService;
		initMaps();
	}

	private void initMaps() {
		initArticlesListPageMap();
		initArticlesMap();
	}

	private void initArticlesListPageMap() {
		pageNumberToListPageFileNamePartMap.put(2170, "stooq_list_2170_1764525666908");
		//pageNumberToListPageFileNamePartMap.put(2171, "stooq_list_2171_1764525670562");
		//pageNumberToListPageFileNamePartMap.put(2172, "stooq_list_2172_1764525674102");
	}

	private void initArticlesMap() {
		// 2170, kolejno
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652141&c=0&p=0", "article_2652_1764539460065");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652140&c=0&p=0", "article_2653_1764539449502");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652139&c=0&p=0", "article_2654_1764539443263");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652138&c=0&p=0", "article_2655_1764539437459");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652137&c=0&p=0", "article_2656_1764539414260");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652136&c=0&p=0", "article_2657_1764539384526");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652135&c=0&p=0", "article_2658_1764539351952");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652134&c=0&p=0", "article_2659_1764539338951");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652133&c=0&p=0", "article_2660_1764539320237");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652132&c=0&p=0", "article_2661_1764539311707");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652130&c=0&p=0", "article_2662_1764539295312");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652131&c=0&p=0", "article_2663_1764539287553");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652129&c=0&p=0", "article_2664_1764539256460");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652128&c=0&p=0", "article_2665_1764539245301");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652127&c=0&p=0", "article_2666_1764539211373");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652083&c=0&p=0", "article_2667_1764539195443");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652126&c=0&p=0", "article_2668_1764539170685");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652056&c=0&p=0", "article_2669_1764539147968");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652125&c=0&p=0", "article_2670_1764539133549");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652123&c=0&p=0", "article_2671_1764539103790");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652124&c=0&p=0", "article_2672_1764539095471");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652122&c=0&p=0", "article_2673_1764539087821");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652121&c=0&p=0", "article_2674_1764539076518");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652120&c=0&p=0", "article_2675_1764539068406");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652119&c=0&p=0", "article_2676_1764539061361");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652118&c=0&p=0", "article_2677_1764539047344");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652117&c=0&p=0", "article_2678_1764539038471");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652116&c=0&p=0", "article_2679_1764539031033");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652106&c=0&p=0", "article_2680_1764539006918");
		fullUrlToArticleFileNamePartMap.put("https://stooq.pl/n/?f=1652115&c=0&p=0", "article_2681_1764538936629");
	}

	@Override
	public Document scrapeArticlesListPageDoc(int page) {
		String fileNamePart = pageNumberToListPageFileNamePartMap.get(page);
		if (fileNamePart != null) {
			String contentString = localFileStorageService.loadArticlesListPageContentString(fileNamePart);
			return Jsoup.parse(contentString);
		}
		return null;
	}

	@Override
	public Document scrapeArticleDoc(String url) {
		String fileNamePart = fullUrlToArticleFileNamePartMap.get(url);
		if (fileNamePart != null) {
			String contentString = localFileStorageService.loadArticleContentString(fileNamePart);
			return Jsoup.parse(contentString);
		}
		return null;
	}
}
