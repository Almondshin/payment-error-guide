package io.github.almondshin.errorguide.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ErrorCode {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String code;

	private String title;

	@Enumerated(EnumType.STRING)
	private Layer layer;

	private String flowStep;

	private String cause;

	private String action;

	private String customerMessage;

	protected ErrorCode() {
	}

	public ErrorCode(String code, ErrorCodeForm form) {
		this.code = code;
		update(form);
	}

	/** The code itself never changes: cases and history refer to it. */
	public final void update(ErrorCodeForm form) {
		this.title = form.title();
		this.layer = form.layer();
		this.flowStep = form.flowStep();
		this.cause = form.cause();
		this.action = form.action();
		this.customerMessage = form.customerMessage();
	}

	public Long getId() {
		return id;
	}

	public String getCode() {
		return code;
	}

	public String getTitle() {
		return title;
	}

	public Layer getLayer() {
		return layer;
	}

	public String getFlowStep() {
		return flowStep;
	}

	public String getCause() {
		return cause;
	}

	public String getAction() {
		return action;
	}

	public String getCustomerMessage() {
		return customerMessage;
	}

}
