package com.xzymon.arachne.service;

import com.xzymon.arachne.dto.ListEntryDto;
import com.xzymon.arachne.helper.URLHelper;
import com.xzymon.arachne.mapper.DefaultMapper;
import com.xzymon.arachne.model.ListEntry;
import com.xzymon.arachne.model.ListEntryStatus;
import com.xzymon.arachne.model.StqScrapRequest;
import com.xzymon.arachne.repo.ListEntryRepository;
import com.xzymon.arachne.utils.ArticlePage;
import com.xzymon.arachne.utils.ListPage;
import com.xzymon.arachne.utils.PersistListEntryResult;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ExtractDataService {

	@Value("${list.xpath}")
	private String listXPath;

	@Value("${count.xpath}")
	private String countXPath;

	@Value("${article.xpath}")
	private String articleXPath;

	private final ListEntryRepository listEntryRepository;

	public ExtractDataService(ListEntryRepository listEntryRepository) {
		this.listEntryRepository = listEntryRepository;
	}

	public ListPage extractLimit(Document doc, Integer pageNumber) {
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

	public boolean extractListData(Document doc, StqScrapRequest request, Integer pageNumber, String untilUrl) {
		boolean untilReached = false;
		Elements tableWithList = doc.selectXpath(listXPath);
		List<Node> listOfTrs = tableWithList.get(0).childNodes();
		List<Node> tdsOfTr;
		Node dateStringNode, titleNode, categoryNode;
		List<ListEntryDto> entriesList = new ArrayList<>();
		ListEntryDto entry;
		ListEntryDto.ListEntryDtoBuilder entryBuilder;
		int counter = 0;
		for (Node trElementOrTextNode : listOfTrs) {
			if (trElementOrTextNode instanceof Element) {
				entryBuilder = ListEntryDto.builder();
				tdsOfTr = trElementOrTextNode.childNodes().stream()
						.filter(node -> node instanceof Element)
						.collect(Collectors.toList());
				dateStringNode = tdsOfTr.get(0);
				titleNode = tdsOfTr.get(1);
				categoryNode = tdsOfTr.get(2);
				log.info("Extracting entry {} of {}...", counter++, listOfTrs.size());
				extractDateNode(dateStringNode, entryBuilder);
				extractTitleNode(titleNode, entryBuilder);
				extractCategoryNode(categoryNode, entryBuilder);
				entry = entryBuilder.build();
				entriesList.add(entry);
				untilReached = untilReached || (!entry.getUrl().equals(null) && URLHelper.coreToURL(entry.getUrl()).equals(untilUrl));
				if (untilReached) {
					break;
				}
			}
		}
		// i tu już wstawić do bazy obiekty ListEntry
		PersistListEntryResult persistListEntryResult = persistListEntries(entriesList, request, pageNumber);
		return untilReached;
	}

	private void extractDateNode(Node source, ListEntryDto.ListEntryDtoBuilder entryBuilder) {
		List<Node> childNodes = source.childNodes();
		entryBuilder.dateString(((TextNode)childNodes.get(0)).getWholeText().trim());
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
			String title = ((TextNode) aNode.childNodes().get(0)).getWholeText().trim();
			// zapisywany jest sam rdzeń (core) - bez prefixu i suffixu - i jest to string w postaci liczby
			entryBuilder.url(URLHelper.urlToCore(url)); // przy korzystaniu z tego trzeba robić list.url.prefix + url
			entryBuilder.title(title);
			log.info("Extracted title: {} (url: {})", title, url);
		} else {
			throw new RuntimeException("Incorrect node type: " + source.nodeName() + " (expected: span)");
		}
	}

	private void extractCategoryNode(Node source, ListEntryDto.ListEntryDtoBuilder entryBuilder) {
		List<Node> childNodes = source.childNodes();
		String provider = ((TextNode) childNodes.get(0).childNodes().get(0)).getWholeText().trim();
		String categoryWholeText = ((TextNode) childNodes.get(1)).getWholeText().trim();
		String[] categorySplit = categoryWholeText.split(" - ");
		String category = categorySplit.length > 1 ? categorySplit[1] : categoryWholeText;
		entryBuilder.provider(provider);
		entryBuilder.category(category);
	}

	public ArticlePage extractArticleContentData(Document doc) {
		ArticlePage articlePage = new ArticlePage();
		Elements fontElements = doc.selectXpath(articleXPath);
		List<Node> childNodes = fontElements.get(0).childNodes();
		String extendedDateString = ((TextNode) childNodes.get(3)).getWholeText().trim();
		articlePage.setExtendedDate(extendedDateString);

		if (childNodes.size() > 7) {
			StringBuilder contentBuilder = new StringBuilder();
			for (int i = 7; i < childNodes.size(); i++) {
				if (childNodes.get(i) instanceof TextNode) {
					contentBuilder.append(((TextNode) childNodes.get(i)).getWholeText().trim());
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
								String spanText = ((TextNode) element.childNodes().get(0)).getWholeText().trim();
								contentBuilder.append("<span>" + spanText + "</span>");
							} else {
								if (spanChild instanceof Element) {
									Element spanChildElement = (Element) spanChild;
									if (spanChildElement.tagName().equals("font")) {
										String fontText = ((TextNode) spanChildElement.childNodes().get(0)).getWholeText().trim();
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

	public void updateListEntry(ListEntry listEntry, ArticlePage articlePage) {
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
}
