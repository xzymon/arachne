package com.xzymon.arachne.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "list_entry")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ListEntry {

	@Id
	@GeneratedValue(generator = "list_entry_seq", strategy = GenerationType.SEQUENCE)
	@SequenceGenerator(name = "list_entry_seq", sequenceName = "list_entry_id_seq", allocationSize = 50)
	private Long id;

	@Column(name = "date_string")
	private String dateString;

	@Column(name = "title")
	private String title;

	@Column(name = "url", unique = true)
	private String url;

	@Column(name = "provider")
	private String provider;

	@Column(name = "category")
	private String category;

	@Column(name = "status")
	@Enumerated(EnumType.STRING)
	private ListEntryStatus status;

	@Column(name = "created")
	@Temporal(TemporalType.TIMESTAMP)
	@org.hibernate.annotations.CreationTimestamp
	private LocalDateTime created;

	@Column(name = "last_updated")
	@Temporal(TemporalType.TIMESTAMP)
	@org.hibernate.annotations.UpdateTimestamp
	private LocalDateTime lastUpdated;

	@Column(name = "content_downloaded")
	@Temporal(TemporalType.TIMESTAMP)
	private LocalDateTime contentDownloaded;

	@Column(name = "original_page")
	private Integer originalPage;

	@ManyToOne
	@JoinColumn(name = "parent_request_id")
	private StqScrapRequest parentRequest;

	@Column(name = "content", columnDefinition = "TEXT")
	private String content;

	@Column(name = "extracted_date")
	@Temporal(TemporalType.TIMESTAMP)
	private LocalDateTime extractedDate;

	@Column(name = "content_length")
	private Integer contentLength;

	@PrePersist
	public void prePersist() {
		this.status = ListEntryStatus.NEW;
	}

	@PreUpdate
	public void preUpdate() {}
}
