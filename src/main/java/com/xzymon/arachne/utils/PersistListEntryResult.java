package com.xzymon.arachne.utils;

import com.xzymon.arachne.dto.ListEntryDto;
import lombok.Data;

import java.util.List;

@Data
public class PersistListEntryResult {
	private final List<ListEntryDto> persistedEntries;
	private final Boolean duplicates;
}
