package com.xzymon.arachne.utils;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@Getter
public class ScrappedListEntryCache {
	@Setter
	private Integer initialPagesCount;
	private Set<String> cachedUrls = new HashSet<>();

	public ScrappedListEntryCache() {
		this.initialPagesCount = -1;
	}

	public boolean isUrlCached(String url) {
		return cachedUrls.contains(url);
	}
}
