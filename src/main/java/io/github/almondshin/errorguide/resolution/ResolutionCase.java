package io.github.almondshin.errorguide.resolution;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** A fix that a person confirmed. Reports use these, so AI output is never saved here directly. */
@Entity
public class ResolutionCase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String errorCode;

	private String symptom;

	private String resolution;

	private String createdBy;

	private Instant createdAt;

	protected ResolutionCase() {
	}

	public ResolutionCase(String errorCode, String symptom, String resolution, String createdBy, Instant createdAt) {
		this.errorCode = errorCode;
		this.symptom = symptom;
		this.resolution = resolution;
		this.createdBy = createdBy;
		this.createdAt = createdAt;
	}

	void update(String errorCode, String symptom, String resolution) {
		this.errorCode = errorCode;
		this.symptom = symptom;
		this.resolution = resolution;
	}

	public Long getId() {
		return id;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public String getSymptom() {
		return symptom;
	}

	public String getResolution() {
		return resolution;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
