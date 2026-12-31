package io.github.almondshin.errorguide.diagnosis;

import java.util.ArrayList;
import java.util.List;

import io.github.almondshin.errorguide.catalog.ErrorCode;
import org.springframework.stereotype.Component;

/** Builds a report from the catalog and past cases, without AI. Always available. */
@Component
public class RuleReportWriter {

	private static final int MAX_EVIDENCE = 3;

	public Report write(ReportRequest request) {
		ErrorCode error = request.errorCode();
		List<String> actions = new ArrayList<>();
		actions.add(error.getAction());
		request.pastCases()
			.forEach(c -> actions.add("비슷한 사례 확인: " + c.getSymptom() + " → " + c.getResolution()));
		List<String> evidence = request.maskedLog()
			.lines()
			.map(String::strip)
			.filter(line -> line.contains(error.getCode()))
			.limit(MAX_EVIDENCE)
			.toList();
		return new Report("%s 단계에서 '%s' 오류가 발생했습니다.".formatted(error.getFlowStep(), error.getTitle()),
				error.getCause(), actions, evidence, error.getCustomerMessage(), null);
	}

}
