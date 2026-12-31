package io.github.almondshin.errorguide.catalog;

import java.util.List;

import io.github.almondshin.errorguide.config.NotFoundException;
import io.github.almondshin.errorguide.resolution.ResolutionCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ErrorCodeService {

	private final ErrorCodeRepository errorCodes;

	private final ResolutionCaseRepository cases;

	ErrorCodeService(ErrorCodeRepository errorCodes, ResolutionCaseRepository cases) {
		this.errorCodes = errorCodes;
		this.cases = cases;
	}

	public List<ErrorCode> search(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			return errorCodes.findAllByOrderByCode();
		}
		String escaped = keyword.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_");
		return errorCodes.search(escaped);
	}

	public ErrorCode get(Long id) {
		return errorCodes.findById(id).orElseThrow(NotFoundException::new);
	}

	public boolean exists(String code) {
		return errorCodes.existsByCode(code);
	}

	@Transactional
	public void create(ErrorCodeForm form) {
		errorCodes.save(new ErrorCode(form.code(), form));
	}

	@Transactional
	public void update(Long id, ErrorCodeForm form) {
		get(id).update(form);
	}

	/** @return false when cases still refer to the code, so nothing was deleted */
	@Transactional
	public boolean delete(Long id) {
		ErrorCode errorCode = get(id);
		if (cases.existsByErrorCode(errorCode.getCode())) {
			return false;
		}
		errorCodes.delete(errorCode);
		return true;
	}

}
