package io.github.almondshin.errorguide.diagnosis;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import io.github.almondshin.errorguide.catalog.ErrorCode;
import io.github.almondshin.errorguide.catalog.ErrorCodeRepository;
import io.github.almondshin.errorguide.config.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class DiagnosisController {

	private static final int PAGE_SIZE = 20;

	private final DiagnosisService service;

	private final DiagnosisRepository diagnoses;

	private final ErrorCodeRepository errorCodes;

	DiagnosisController(DiagnosisService service, DiagnosisRepository diagnoses, ErrorCodeRepository errorCodes) {
		this.service = service;
		this.diagnoses = diagnoses;
		this.errorCodes = errorCodes;
	}

	@ModelAttribute("errorCodes")
	List<ErrorCode> errorCodes() {
		return errorCodes.findAllByOrderByCode();
	}

	@GetMapping("/")
	String form(@RequestParam(required = false) String code, Model model) {
		model.addAttribute("form", new DiagnosisForm(code, null));
		return "diagnoses/form";
	}

	@PostMapping("/diagnoses")
	String diagnose(@Valid @ModelAttribute("form") DiagnosisForm form, BindingResult result, Principal principal) {
		if (result.hasErrors()) {
			return "diagnoses/form";
		}
		Optional<ErrorCode> errorCode = service.findErrorCode(form.code(), form.rawLog());
		if (errorCode.isEmpty()) {
			result.rejectValue("code", "unknown", "등록된 오류코드를 찾지 못했습니다. 코드를 직접 골라 주세요.");
			return "diagnoses/form";
		}
		return "redirect:/diagnoses/" + service.diagnose(errorCode.get(), form.rawLog(), principal.getName()).getId();
	}

	@GetMapping("/diagnoses")
	String list(@RequestParam(defaultValue = "0") int page, Model model) {
		model.addAttribute("page", diagnoses.findAllByOrderByIdDesc(PageRequest.of(Math.max(page, 0), PAGE_SIZE)));
		return "diagnoses/list";
	}

	@GetMapping("/diagnoses/{id}")
	String detail(@PathVariable Long id, Model model) {
		model.addAttribute("diagnosis", diagnoses.findById(id).orElseThrow(NotFoundException::new));
		return "diagnoses/detail";
	}

}
