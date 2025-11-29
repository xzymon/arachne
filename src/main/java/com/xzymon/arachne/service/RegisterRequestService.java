package com.xzymon.arachne.service;

import com.xzymon.arachne.model.StqScrapRequest;
import com.xzymon.arachne.model.StqScrapRequestKind;
import com.xzymon.arachne.model.StqScrapRequestStatus;
import com.xzymon.arachne.repo.StqScrapRequestRepository;
import org.springframework.stereotype.Service;

@Service
public class RegisterRequestService {

	private StqScrapRequestRepository stqScrapRequestRepository;

	public RegisterRequestService(StqScrapRequestRepository stqScrapRequestRepository) {
		this.stqScrapRequestRepository = stqScrapRequestRepository;
	}

	public Long registerStartRequest(Integer pageNumber, String untilUrl) {
		StqScrapRequest sourceStqScrapRequest = new StqScrapRequest();
		sourceStqScrapRequest.setPageNumber(pageNumber);
		if (untilUrl != null) {
			sourceStqScrapRequest.setUntilUrl(untilUrl);
		}
		sourceStqScrapRequest.setKind(StqScrapRequestKind.START_WITH);
		sourceStqScrapRequest.setStatus(StqScrapRequestStatus.NEW);
		StqScrapRequest persistedStqScrapRequest = stqScrapRequestRepository.save(sourceStqScrapRequest);
		return persistedStqScrapRequest.getId();
	}
}
