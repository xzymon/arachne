package com.xzymon.arachne.utils;

import lombok.Data;

@Data
public class ListPage {
	private final Integer first;
	private final Integer last;
	private final Integer pageNumber;
	private final Integer totalPages;
	private boolean untilReached;
}
