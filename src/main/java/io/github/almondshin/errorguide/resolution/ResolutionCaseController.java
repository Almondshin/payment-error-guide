package io.github.almondshin.errorguide.resolution;

import java.security.Principal;
import java.time.Clock;
import java.util.List;

import io.github.almondshin.errorguide.catalog.ErrorCode;
import io.github.almondshin.errorguide.catalog.ErrorCodeRepository;
import io.github.almondshin.errorguide.config.NotFoundException;
import io.github.almondshin.errorguide.masking.LogMasker;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cases")
class ResolutionCaseController {

	private static final int PAGE_SIZE = 20;

	private final ResolutionCaseRepository cases;

	private final ErrorCodeRepository errorCodes;

	private final LogMasker masker;

	private final Clock clock;

	ResolutionCaseController(ResolutionCaseRepository cases, ErrorCodeRepository errorCodes, LogMasker masker,
			Clock clock) {
		this.cases = cases;
		this.errorCodes = errorCodes;
		this.masker = masker;
		this.clock = clock;
	}

	@ModelAttribute("errorCodes")
	List<ErrorCode> errorCodes() {
		return errorCodes.findAllByOrderByCode();
	}

	@GetMapping
	String list(@RequestParam(defaultValue = "0") int page, Model model) {
		model.addAttribute("page", cases.findAllByOrderByIdDesc(PageRequest.of(Math.max(page, 0), PAGE_SIZE)));
		return "cases/list";
	}

	@GetMapping("/new")
	String createForm(@RequestParam(required = false) String errorCode, Model model) {
		model.addAttribute("form", new ResolutionCaseForm(errorCode, null, null));
		return "cases/form";
	}

	@PostMapping
	String create(@Valid @ModelAttribute("form") ResolutionCaseForm form, BindingResult result, Principal principal,
			RedirectAttributes flash) {
		checkErrorCode(form, result);
		if (result.hasErrors()) {
			return "cases/form";
		}
		cases.save(new ResolutionCase(form.errorCode(), masker.mask(form.symptom()), masker.mask(form.resolution()),
				principal.getName(), clock.instant()));
		flash.addFlashAttribute("success", "해결 사례를 등록했습니다. 다음 진단부터 참고합니다.");
		return "redirect:/cases";
	}

	@GetMapping("/{id}/edit")
	String editForm(@PathVariable Long id, Model model) {
		ResolutionCase c = get(id);
		model.addAttribute("form", new ResolutionCaseForm(c.getErrorCode(), c.getSymptom(), c.getResolution()));
		model.addAttribute("id", id);
		return "cases/form";
	}

	@PostMapping("/{id}")
	String update(@PathVariable Long id, @Valid @ModelAttribute("form") ResolutionCaseForm form, BindingResult result,
			Model model, RedirectAttributes flash) {
		checkErrorCode(form, result);
		if (result.hasErrors()) {
			model.addAttribute("id", id);
			return "cases/form";
		}
		ResolutionCase c = get(id);
		c.update(form.errorCode(), masker.mask(form.symptom()), masker.mask(form.resolution()));
		cases.save(c);
		flash.addFlashAttribute("success", "변경한 내용을 저장했습니다.");
		return "redirect:/cases";
	}

	@PostMapping("/{id}/delete")
	String delete(@PathVariable Long id, RedirectAttributes flash) {
		cases.delete(get(id));
		flash.addFlashAttribute("success", "해결 사례를 삭제했습니다.");
		return "redirect:/cases";
	}

	private ResolutionCase get(Long id) {
		return cases.findById(id).orElseThrow(NotFoundException::new);
	}

	private void checkErrorCode(ResolutionCaseForm form, BindingResult result) {
		if (!result.hasFieldErrors("errorCode") && !errorCodes.existsByCode(form.errorCode())) {
			result.rejectValue("errorCode", "unknown", "등록된 오류코드를 골라 주세요.");
		}
	}

}
