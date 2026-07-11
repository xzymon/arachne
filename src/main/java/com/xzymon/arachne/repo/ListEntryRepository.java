package com.xzymon.arachne.repo;

import com.xzymon.arachne.model.ListEntry;
import com.xzymon.arachne.model.ListEntryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListEntryRepository extends JpaRepository<ListEntry, Long> {
	List<ListEntry> findFirst30ByStatusOrderByCreatedDesc(ListEntryStatus status);

	List<ListEntry> findByStatusOrderByCreatedAsc(ListEntryStatus status);

	List<ListEntry> findByStatusAndIdLessThanEqualOrderByCreatedAsc(ListEntryStatus status, Long maxId);
}
