package io.github.almondshin.errorguide.diagnosis;

import java.time.Clock;
import java.util.Optional;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

import io.github.almondshin.errorguide.catalog.ErrorCode;
import io.github.almondshin.errorguide.catalog.ErrorCodeRepository;
import io.github.almondshin.errorguide.masking.LogMasker;
import io.github.almondshin.errorguide.resolution.ResolutionCaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Not transactional on purpose: an AI call can take many seconds, and a transaction around it would hold a database
 * connection the whole time.
 */
@Service
public class DiagnosisService {

	private static final Logger log = LoggerFactory.getLogger(DiagnosisService.class);

	private static final Pattern CODE = Pattern.compile("PAY-\\d{4}(?!\\d)");

	private final ErrorCodeRepository errorCodes;

	private final ResolutionCaseRepository cases;

	private final DiagnosisRepository diagnoses;

	private final LogMasker masker;

	private final GeminiReportWriter ai;

	private final RuleReportWriter rules;

	private final Clock clock;

	DiagnosisService(ErrorCodeRepository errorCodes, ResolutionCaseRepository cases, DiagnosisRepository diagnoses,
			LogMasker masker, GeminiReportWriter ai, RuleReportWriter rules, Clock clock) {
		this.errorCodes = errorCodes;
		this.cases = cases;
		this.diagnoses = diagnoses;
		this.masker = masker;
		this.ai = ai;
		this.rules = rules;
		this.clock = clock;
	}

	/** Uses the given code, or the first registered code found in the log when none is given. */
	public Optional<ErrorCode> findErrorCode(String code, String rawLog) {
		if (code != null && !code.isBlank()) {
			return errorCodes.findByCode(code.strip().toUpperCase());
		}
		return CODE.matcher(rawLog == null ? "" : rawLog)
			.results()
			.map(MatchResult::group)
			.distinct()
			.map(errorCodes::findByCode)
			.flatMap(Optional::stream)
			.findFirst();
	}

	public Diagnosis diagnose(ErrorCode errorCode, String rawLog, String username) {
		ReportRequest request = new ReportRequest(errorCode,
				cases.findTop3ByErrorCodeOrderByIdDesc(errorCode.getCode()), masker.mask(rawLog));
		Notice notice = Notice.NONE;
		Report report;
		if (!ai.enabled()) {
			notice = Notice.AI_OFF;
			report = rules.write(request);
		}
		else {
			try {
				report = ai.write(request);
			}
			catch (AiReportException ex) {
				log.warn("{} for {}. Using the registered guide.", ex.getMessage(), errorCode.getCode());
				notice = ex.getNotice();
				report = rules.write(request);
			}
		}
		return diagnoses
			.save(new Diagnosis(errorCode, request.maskedLog(), report, notice, username, clock.instant()));
	}

}
