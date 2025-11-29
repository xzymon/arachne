package com.xzymon.arachne.dto;

import lombok.*;

@Builder
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class ListEntryDto {
	Long id;
	String dateString;
	String title;
	String url;
	String provider;
	String category;
	String status;
}
