package io.github.almondshin.errorguide.diagnosis;

import java.time.Instant;
import java.util.List;

import io.github.almondshin.errorguide.catalog.ErrorCode;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
public class Diagnosis {

	public enum Source {

		AI, GUIDE

	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String errorCode;

	private String errorTitle;

	private String maskedLog;

	private String summary;

	private String likelyCause;

	@JdbcTypeCode(SqlTypes.ARRAY)
	private List<String> actions;

	@JdbcTypeCode(SqlTypes.ARRAY)
	private List<String> evidence;

	private String customerMessage;

	@Enumerated(EnumType.STRING)
	private Source source;

	@Enumerated(EnumType.STRING)
	private Notice notice;

	private Integer totalTokens;

	private String createdBy;

	private Instant createdAt;

	protected Diagnosis() {
	}

	Diagnosis(ErrorCode error, String maskedLog, Report report, Notice notice, String createdBy, Instant createdAt) {
		this.errorCode = error.getCode();
		this.errorTitle = error.getTitle();
		this.maskedLog = maskedLog;
		this.summary = report.summary();
		this.likelyCause = report.likelyCause();
		this.actions = report.actions();
		this.evidence = report.evidence();
		this.customerMessage = report.customerMessage();
		this.source = notice == Notice.NONE ? Source.AI : Source.GUIDE;
		this.notice = notice;
		this.totalTokens = report.totalTokens();
		this.createdBy = createdBy;
		this.createdAt = createdAt;
	}

	public Long getId() {
		return id;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public String getErrorTitle() {
		return errorTitle;
	}

	public String getMaskedLog() {
		return maskedLog;
	}

	public String getSummary() {
		return summary;
	}

	public String getLikelyCause() {
		return likelyCause;
	}

	public List<String> getActions() {
		return actions;
	}

	public List<String> getEvidence() {
		return evidence;
	}

	public String getCustomerMessage() {
		return customerMessage;
	}

	public Source getSource() {
		return source;
	}

	public Notice getNotice() {
		return notice;
	}

	public Integer getTotalTokens() {
		return totalTokens;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
