package com.xzymon.arachne.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class ScrapingService {

	@Value("${scraping.stq.url.start}")
	private String urlStart;

	@Value("${scraping.storage.stq.html.list}")
	private String listDirStringPath;

	public void startScraping(int pageNumber) {
		String connectUrl = urlStart + pageNumber;

		Document doc = null;
		try {
			doc = Jsoup.connect(connectUrl)
					.userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
					.timeout(15000)
					.ignoreHttpErrors(true)
					.header("Accept-Language", "pl-PL,pl;q=0.9,en;q=0.8")
					.get();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}

		UUID uuid = UUID.randomUUID();
		storeDoc(doc, uuid.toString());

	}

	public void storeDoc(Document doc, String id) {
		Path filePath = Paths.get(listDirStringPath +"/" + id + ".html");
		try {
			Files.writeString(filePath, doc.html(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}
