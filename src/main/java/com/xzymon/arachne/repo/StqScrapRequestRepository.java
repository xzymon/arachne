package com.xzymon.arachne.repo;

import com.xzymon.arachne.model.StqScrapRequest;
import com.xzymon.arachne.model.StqScrapRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StqScrapRequestRepository extends JpaRepository<StqScrapRequest, Long> {
	List<StqScrapRequest> findByStatusOrderByCreatedDesc(StqScrapRequestStatus status);
}
