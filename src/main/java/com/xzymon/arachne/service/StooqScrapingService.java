package com.xzymon.arachne.service;

import com.xzymon.arachne.dto.ListEntryDto;
import com.xzymon.arachne.mapper.DefaultMapper;
import com.xzymon.arachne.model.ListEntry;
import com.xzymon.arachne.model.ListEntryStatus;
import com.xzymon.arachne.model.StqScrapRequest;
import com.xzymon.arachne.model.StqScrapRequestKind;
import com.xzymon.arachne.repo.ListEntryRepository;
import com.xzymon.arachne.utils.ArticlePage;
import com.xzymon.arachne.utils.ListPage;
import com.xzymon.arachne.utils.PersistListEntryResult;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.select.Elements;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.NonTransientDataAccessException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class StooqScrapingService {

	@Value("${scraping.stq.url.start}")
	private String urlStart;

	@Value("${scraping.storage.stq.html.list}")
	private String listDirStringPath;

	@Value("${scraping.storage.stq.html.article}")
	private String articleDirStringPath;

	@Value("${scraping.storage.stq.html.png}")
	private String pngDirStringPath;

	@Value("${list.xpath}")
	private String listXPath;

	@Value("${count.xpath}")
	private String countXPath;

	@Value("${article.xpath}")
	private String articleXPath;

	@Value("${list.url.prefix}")
	private String urlPrefix;

	private SeleniumScrapingService seleniumService;
	private ListEntryRepository listEntryRepository;

	public StooqScrapingService(SeleniumScrapingService seleniumService, ListEntryRepository listEntryRepository) {
		this.seleniumService = seleniumService;
		this.listEntryRepository = listEntryRepository;
	}

	public Document scrapeStooqNews(int page) {
		String url = urlStart + page;

		try {
			// Przejdź na stronę
			seleniumService.getDriver().get(url);

			// Poczekaj na załadowanie treści (dostosuj selektor do rzeczywistej strony)
			seleniumService.getWait().until(
					ExpectedConditions.presenceOfElementLocated(By.cssSelector("body"))
			);

			// Dodatkowe oczekiwanie na JavaScript
			Thread.sleep(2000);

			// Pobierz wyrenderowany HTML
			String pageSource = seleniumService.getDriver().getPageSource();

			// Konwertuj do Jsoup Document
			return Jsoup.parse(pageSource);

		} catch (Exception e) {
			throw new RuntimeException("Błąd podczas pobierania strony: " + url, e);
		}
	}

	public ListPage scrapeAndSaveStooqNews(StqScrapRequest request, Integer pageNumber, String untilUrl) {

		log.info("Scraping page {}...", pageNumber);

		Document doc = scrapeStooqNews(pageNumber);

		// Zapisz surowy HTML
		storeDoc(doc, "stooq_list_" + pageNumber + "_" + System.currentTimeMillis());

		ListPage listPage = extractLimit(doc, pageNumber);

		boolean untilReached = extractListData(doc, request, pageNumber, untilUrl);
		listPage.setUntilReached(untilReached);

		return listPage;
	}

	public void scrapeAndSaveStooqNewsUntil(StqScrapRequest request, Integer pageNumber, String untilUrl) {
		Document doc = scrapeStooqNews(pageNumber);

		// Zapisz surowy HTML
		storeDoc(doc, "stooq_list_" + pageNumber + "_" + System.currentTimeMillis());

		if (request.getKind().equals(StqScrapRequestKind.START_WITH)) {
			ListPage initListPage = extractLimit(doc, request.getPageNumber());

			boolean untilReached = extractListData(doc, request, request.getPageNumber(), request.getUntilUrl());
			initListPage.setUntilReached(untilReached);

			ListPage currentListPage = initListPage;
			Integer currentPage = request.getPageNumber();
			// Wydobądź konkretne dane (dostosuj selektory!)
			//extractNewsData(doc);
			while (!currentListPage.isUntilReached() || !currentPage.equals(currentListPage.getTotalPages())) {
				currentPage++;
				currentListPage = scrapeAndSaveStooqNews(request, currentPage, untilUrl);
			}
		}
	}

	private ListPage extractLimit(Document doc, Integer pageNumber) {
		Elements countBSelected = doc.selectXpath(countXPath);
		Element countB = countBSelected.get(0);
		String countString = countB.text();

		String[] dashSplit = countString.split(" - ");
		String firstEntryOnPageString = dashSplit[0];
		String[] zSplit = dashSplit[1].split(" z ");
		String lastEntryOnPageString = zSplit[0];
		String[] restSplit = zSplit[1].split(" ");
		String allEntriesCountString = restSplit[0];
		int firstEntryOnPage = Integer.parseInt(firstEntryOnPageString);
		int lastEntryOnPage = Integer.parseInt(lastEntryOnPageString);
		int allEntriesCount = Integer.parseInt(allEntriesCountString);
		log.info("Entries: {} - {} ({} total)", firstEntryOnPage, lastEntryOnPage, allEntriesCount);
		return new ListPage(firstEntryOnPage, lastEntryOnPage, pageNumber, allEntriesCount);
	}

	private void extractNewsData(Document doc) {

	}

	private boolean extractListData(Document doc, StqScrapRequest request, Integer pageNumber, String untilUrl) {
		boolean untilReached = false;
		Elements tableWithList = doc.selectXpath(listXPath);
		List<Node> listOfTrs = tableWithList.get(0).childNodes();
		List<Node> tdsOfTr;
		Node dateStringNode, titleNode, categoryNode;
		List<ListEntryDto> entriesList = new ArrayList<>();
		ListEntryDto entry;
		ListEntryDto.ListEntryDtoBuilder entryBuilder;
		int counter = 0;
		for (Node trNode : listOfTrs) {
			entryBuilder = ListEntryDto.builder();
			tdsOfTr = trNode.childNodes();
			dateStringNode = tdsOfTr.get(0);
			titleNode = tdsOfTr.get(1);
			categoryNode = tdsOfTr.get(2);
			log.info("Extracting entry {} of {}...", counter++, listOfTrs.size());
			extractDateNode(dateStringNode, entryBuilder);
			extractTitleNode(titleNode, entryBuilder);
			extractCategoryNode(categoryNode, entryBuilder);
			entry = entryBuilder.build();
			entriesList.add(entry);
			untilReached = untilReached || (!entry.getUrl().equals(null) && entry.getUrl().equals(untilUrl));
			if (untilReached) {
				break;
			}
		}
		// i tu już wstawić do bazy obiekty ListEntry
		PersistListEntryResult persistListEntryResult = persistListEntries(entriesList, request, pageNumber);
		return untilReached;
	}

	private PersistListEntryResult persistListEntries(List<ListEntryDto> entriesList, StqScrapRequest request, Integer pageNumber) {
		List<ListEntryDto> persistedEntriesList = new ArrayList<>();
		boolean duplicateException = false;

		for (ListEntryDto entry : entriesList) {
			try {
				ListEntry listEntry = DefaultMapper.INSTANCE.toListEntry(entry);
				listEntry.setOriginalPage(pageNumber);
				listEntry.setParentRequest(request);
				ListEntry persistentListEntry = listEntryRepository.save(listEntry);
				persistedEntriesList.add(DefaultMapper.INSTANCE.toListEntryDto(persistentListEntry));
			} catch (DataIntegrityViolationException dve) {
				duplicateException = true;
			} catch (Exception e) {
				log.error("Error while persisting entry: {}", entry, e);
			}
		}
		return new PersistListEntryResult(persistedEntriesList, duplicateException);
	}

	private void extractDateNode(Node source, ListEntryDto.ListEntryDtoBuilder entryBuilder) {
		List<Node> childNodes = source.childNodes();
		entryBuilder.dateString(((TextNode)childNodes.get(0)).getWholeText());
	}

	private void extractTitleNode(Node source, ListEntryDto.ListEntryDtoBuilder entryBuilder) {
		List<Node> childNodes = source.childNodes();
		Node parentNode = childNodes.get(0);
		String nodeName = parentNode.nodeName();
		switch (nodeName) {
			case "span" :
				extractTitleFromSpanNode(parentNode, entryBuilder);
				break;
			case "table" :
				Node tdSpanNode = parentNode.childNodes().get(0).childNodes().get(0).childNodes().get(1).childNodes().get(0);
				extractTitleFromSpanNode(tdSpanNode, entryBuilder);
				break;
			default :
				throw new RuntimeException("Incorrect node type: " + nodeName + " (expected: span or table)");
		}
	}

	private void extractTitleFromSpanNode(Node source, ListEntryDto.ListEntryDtoBuilder entryBuilder) {
		if (source.nodeName().equals("span")) {
			Node aNode = source.childNodes().get(0);
			String url = aNode.attr("href");
			String title = ((TextNode) aNode.childNodes().get(0)).getWholeText();
			entryBuilder.url(url); // przy korzystaniu z tego trzeba robić list.url.prefix + url
			entryBuilder.title(title);
			log.info("Extracted title: {} (url: {})", title, url);
		} else {
			throw new RuntimeException("Incorrect node type: " + source.nodeName() + " (expected: span)");
		}
	}

	private void extractCategoryNode(Node source, ListEntryDto.ListEntryDtoBuilder entryBuilder) {
		List<Node> childNodes = source.childNodes();
		String provider = ((TextNode) childNodes.get(0).childNodes().get(0)).getWholeText();
		String categoryWholeText = ((TextNode) childNodes.get(1)).getWholeText();
		String[] categorySplit = categoryWholeText.split(" - ");
		String category = categorySplit.length > 1 ? categorySplit[1] : categoryWholeText;
		entryBuilder.provider(provider);
		entryBuilder.category(category);
	}

	public void storeDoc(Document doc, String id) {
		Path filePath = Paths.get(listDirStringPath +"/" + id + ".html");
		try {
			Files.writeString(filePath, doc.html(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public void storeArticle(Document doc, String id) {
		Path filePath = Paths.get(articleDirStringPath +"/" + id + ".html");
		try {
			Files.writeString(filePath, doc.html(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public Document scrapeStooqArticle(String url) {
		try {
			// Przejdź na stronę
			seleniumService.getDriver().get(url);

			// Poczekaj na załadowanie treści (dostosuj selektor do rzeczywistej strony)
			seleniumService.getWait().until(
					ExpectedConditions.presenceOfElementLocated(By.cssSelector("body"))
			);

			// Dodatkowe oczekiwanie na JavaScript
			Thread.sleep(2000);

			// Pobierz wyrenderowany HTML
			String pageSource = seleniumService.getDriver().getPageSource();

			// Konwertuj do Jsoup Document
			return Jsoup.parse(pageSource);

		} catch (Exception e) {
			throw new RuntimeException("Błąd podczas pobierania strony: " + url, e);
		}
	}

	public void scrapeAndSaveArticle(ListEntry listEntry) {
		String url = urlPrefix + listEntry.getUrl();

		waitToCheatServer();

		log.info("Scraping article {}...", url);
		Document doc = scrapeStooqArticle(url);

		// Zapisz surowy HTML
		storeArticle(doc, "article_" + listEntry.getId() + "_" + System.currentTimeMillis());

		ArticlePage articlePage = extractArticleContentData(doc);

		updateListEntry(listEntry, articlePage);
	}

	private static void waitToCheatServer() {
		long timeToWait = (long) (Math.random() * 10000.0);
		try {
			log.info("Wait: {}ms", timeToWait);
			Thread.sleep(timeToWait);
		} catch (InterruptedException e) {

		}
	}

	private void updateListEntry(ListEntry listEntry, ArticlePage articlePage) {
		String oldDateString = listEntry.getDateString();
		String[] splitCommaSpace = oldDateString.split(", ");
		String dayOfTheWeek = splitCommaSpace[0];
		String newDateString = dayOfTheWeek + ", " + articlePage.getExtendedDate();
		listEntry.setDateString(newDateString);
		listEntry.setContent(articlePage.getFontContent());
		listEntry.setContentDownloaded(LocalDateTime.now());
		listEntry.setStatus(ListEntryStatus.DOWNLOADED);
		listEntryRepository.save(listEntry);
	}

	private ArticlePage extractArticleContentData(Document doc) {
		ArticlePage articlePage = new ArticlePage();
		Elements fontElements = doc.selectXpath(articleXPath);
		List<Node> childNodes = fontElements.get(0).childNodes();
		String extendedDateString = ((TextNode) childNodes.get(3)).getWholeText();
		articlePage.setExtendedDate(extendedDateString);

		if (childNodes.size() > 7) {
			StringBuilder contentBuilder = new StringBuilder();
			for (int i = 7; i < childNodes.size(); i++) {
				if (childNodes.get(i) instanceof TextNode) {
					contentBuilder.append(((TextNode) childNodes.get(i)).getWholeText());
				} else if (childNodes.get(i) instanceof Element) {
					Element element = (Element) childNodes.get(i);
					switch (element.tagName()) {
						case "img" :
							String imgSrc = element.attr("src");
							String imgAlt = element.attr("alt");
							contentBuilder.append("<img src=\"" + imgSrc + "\" alt=\"" + imgAlt + "\" />");
							break;
						case "a" :
							String aHref = element.attr("href");
							contentBuilder.append("<a href=\"" + aHref + " />");
							break;
						case "p":
							contentBuilder.append("<p></p>");
							break;
						case "iframe" :
							String iframeSrc = element.attr("src");
							String iframeWidth = element.attr("width");
							String iframeHeight = element.attr("height");
							contentBuilder.append("<iframe src=\"" + iframeSrc + "\" width=\"" + iframeWidth + "\" height=\"" + iframeHeight + "\" frameborder=\"0\" allowfullscreen=\"\"></iframe>");
							break;
						case "span":
							Node spanChild = element.childNodes().get(0);
							if (spanChild instanceof TextNode) {
								String spanText = ((TextNode) element.childNodes().get(0)).getWholeText();
								contentBuilder.append("<span>" + spanText + "</span>");
							} else {
								if (spanChild instanceof Element) {
									Element spanChildElement = (Element) spanChild;
									if (spanChildElement.tagName().equals("font")) {
										String fontText = ((TextNode) spanChildElement.childNodes().get(0)).getWholeText();
										contentBuilder.append("<span><font>" + fontText + "</font></span>");
									}
								}
							}
							break;
						default :
							log.warn("Unknown element: " + element.tagName());
					}
				} else {
					throw new RuntimeException("Incorrect node type: " + childNodes.get(i).nodeName());
				}
			}
			articlePage.setFontContent(contentBuilder.toString());
			log.info("Extracted content: {}", articlePage.getFontContent().substring(0, 80));
		}

		return articlePage;
	}
}