package io.github.almondshin.errorguide.resolution;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResolutionCaseForm(
		@NotBlank String errorCode,
		@NotBlank @Size(max = 2000) String symptom,
		@NotBlank @Size(max = 2000) String resolution) {
}
