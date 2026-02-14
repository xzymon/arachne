package com.xzymon.arachne.service;

import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class LocalFileStorageService {

	@Value("${scraping.storage.stq.html.list}")
	private String listDirStringPath;

	@Value("${scraping.storage.stq.html.article}")
	private String articleDirStringPath;

	@Value("${scraping.storage.stq.html.png}")
	private String pngDirStringPath;

	private Path getArticlesListPagePathForId(String id) {
		return Paths.get(listDirStringPath +"/" + id + ".html");
	}

	private Path getArticlePathForId(String id) {
		return Paths.get(articleDirStringPath +"/" + id + ".html");
	}

	public String loadArticlesListPageContentString(String id) {
		return loadDocFromPath(getArticlesListPagePathForId(id));
	}

	public String loadArticleContentString(String id) {
		return loadDocFromPath(getArticlePathForId(id));
	}

	private String loadDocFromPath(Path path) {
		try {
			return Files.readString(path, StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public Path storeArticlesListPageDocument(Document doc, String id) {
		return storeDocAtPath(doc, getArticlesListPagePathForId(id));
	}

	public Path storeArticleDocument(Document doc, String id) {
		return storeDocAtPath(doc, getArticlePathForId(id));
	}

	public Path storeArticlePng(Document doc, String id) {
		Path filePath = Paths.get(pngDirStringPath +"/" + id + ".png");
		return storeDocAtPath(doc, filePath);
	}

	private Path storeDocAtPath(Document doc, Path path) {
		try {
			return Files.writeString(path, doc.html(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}
