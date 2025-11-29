package com.xzymon.arachne.mapper;

import com.xzymon.arachne.dto.ListEntryDto;
import com.xzymon.arachne.model.ListEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DefaultMapper {
	DefaultMapper INSTANCE = Mappers.getMapper(DefaultMapper.class);

	@Mapping(target = "id", source = "id")
	@Mapping(target = "dateString", source = "dateString")
	@Mapping(target = "title", source = "title")
	@Mapping(target = "url", source = "url")
	@Mapping(target = "provider", source = "provider")
	@Mapping(target = "category", source = "category")
	ListEntryDto toListEntryDto(com.xzymon.arachne.model.ListEntry listEntry);

	@Mapping(target = "id", source = "id")
	@Mapping(target = "dateString", source = "dateString")
	@Mapping(target = "title", source = "title")
	@Mapping(target = "url", source = "url")
	@Mapping(target = "provider", source = "provider")
	@Mapping(target = "category", source = "category")
	ListEntry toListEntry(ListEntryDto dto);
}
