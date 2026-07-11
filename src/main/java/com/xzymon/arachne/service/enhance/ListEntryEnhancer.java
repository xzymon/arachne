package com.xzymon.arachne.service.enhance;

import com.xzymon.arachne.helper.URLHelper;
import com.xzymon.arachne.model.ListEntry;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class ListEntryEnhancer implements Enhancer {

	private static final ListEntryEnhancer INSTANCE = new ListEntryEnhancer();

	private static final Map<String, String> MONTH_MAP = Map.ofEntries(
			Map.entry("sty", "01"),
			Map.entry("lut", "02"),
			Map.entry("mar", "03"),
			Map.entry("kwi", "04"),
			Map.entry("maj", "05"),
			Map.entry("cze", "06"),
			Map.entry("lip", "07"),
			Map.entry("sie", "08"),
			Map.entry("wrz", "09"),
			Map.entry("paź", "10"),
			Map.entry("lis", "11"),
			Map.entry("gru", "12")
	);

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("d MM yyyy, H:mm");

	@Override
	public String getName() {
		return "listEntry";
	}

	@Override
	public void enhance(ListEntry entry) {
		setDate(entry);
		// od kiedy wprowadziłem URLHelper (i w bazie jest zapisywany jedynie rdzeń (core) - bez prefixu i suffixu)
		// - to na nowych wpisach już nie jest potrzebny ten upgrade
		//enhanceUrl(entry);
		enhanceCategory(entry);
		setContentLength(entry);
	}

	private void setDate(ListEntry entry) {
		if (entry.getDateString() == null) {
			return;
		}
		String dateString = entry.getDateString();
		// Strip day-of-week prefix: "wto, 10 gru 2024, 10:57" → "10 gru 2024, 10:57"
		String withoutDay = dateString.substring(dateString.indexOf(',') + 1).trim();
		// Replace Polish month abbreviation with numeric value
		for (Map.Entry<String, String> month : MONTH_MAP.entrySet()) {
			withoutDay = withoutDay.replace(month.getKey(), month.getValue());
		}
		entry.setExtractedDate(LocalDateTime.parse(withoutDay, DATE_FORMATTER));
	}

	private void enhanceUrl(ListEntry entry) {
		if (entry.getUrl() == null) {
			return;
		}
		String url = entry.getUrl();
		String core = URLHelper.urlToCore(url);
		entry.setUrl(core);
	}

	private void enhanceCategory(ListEntry entry) {
		if (entry.getCategory() == null) {
			return;
		}
		String category = entry.getCategory();
		if (category.startsWith("- ")) {
			category = category.substring(2);
		}
		entry.setCategory(category);
	}

	private void setContentLength(ListEntry entry) {
		if (entry.getContent() == null) {
			return;
		}
		entry.setContentLength(entry.getContent().length());
	}

	public static ListEntryEnhancer getInstance() {
		return INSTANCE;
	}
}
