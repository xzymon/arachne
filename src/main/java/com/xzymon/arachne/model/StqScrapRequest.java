package com.xzymon.arachne.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "stq_scrap_request")
@Data
public class StqScrapRequest {

	@Id
	@GeneratedValue(generator = "stq_scrap_request_seq", strategy = GenerationType.SEQUENCE)
	@SequenceGenerator(name = "stq_scrap_request_seq", sequenceName = "stq_scrap_request_id_seq", allocationSize = 1)
	private Long id;

	@Column(name = "page_number")
	private Integer pageNumber;

	@Column(name = "until_url")
	private String untilUrl;

	@Column(name = "kind")
	@Enumerated(EnumType.STRING)
	private StqScrapRequestKind kind;

	@Column(name = "status")
	@Enumerated(EnumType.STRING)
	private StqScrapRequestStatus status;

	@Column(name = "created")
	@Temporal(TemporalType.TIMESTAMP)
	@org.hibernate.annotations.CreationTimestamp
	private LocalDateTime created;

	@Column(name = "processed")
	@Temporal(TemporalType.TIMESTAMP)
	private LocalDateTime processed;

	@PrePersist
	public void prePersist() {
		this.status = StqScrapRequestStatus.NEW;
	}

	@PreUpdate
	public void preUpdate() {}

}
