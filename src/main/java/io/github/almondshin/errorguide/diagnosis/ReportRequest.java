package io.github.almondshin.errorguide.diagnosis;

import java.util.List;

import io.github.almondshin.errorguide.catalog.ErrorCode;
import io.github.almondshin.errorguide.resolution.ResolutionCase;

/** Everything a report may be based on. The log is already masked. */
public record ReportRequest(ErrorCode errorCode, List<ResolutionCase> pastCases, String maskedLog) {
}
