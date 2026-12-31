package io.github.almondshin.errorguide.diagnosis;

import jakarta.validation.constraints.Size;

public record DiagnosisForm(@Size(max = 20) String code,
		@Size(max = 10000, message = "로그는 10,000자까지 넣을 수 있습니다.") String rawLog) {
}
