package io.github.almondshin.errorguide.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ErrorCodeForm(
		@NotNull @Pattern(regexp = "PAY-\\d{4}", message = "PAY-1234 형식으로 입력해 주세요.") String code,
		@NotBlank @Size(max = 120) String title,
		@NotNull Layer layer,
		@NotBlank @Size(max = 60) String flowStep,
		@NotBlank @Size(max = 2000) String cause,
		@NotBlank @Size(max = 2000) String action,
		@NotBlank @Size(max = 300) String customerMessage) {

	static ErrorCodeForm empty() {
		return new ErrorCodeForm(null, null, null, null, null, null, null);
	}

	static ErrorCodeForm from(ErrorCode e) {
		return new ErrorCodeForm(e.getCode(), e.getTitle(), e.getLayer(), e.getFlowStep(), e.getCause(), e.getAction(),
				e.getCustomerMessage());
	}

}
