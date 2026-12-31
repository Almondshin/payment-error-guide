package io.github.almondshin.errorguide.catalog;

import jakarta.validation.Valid;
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
@RequestMapping("/errors")
class ErrorCodeController {

	private final ErrorCodeService service;

	ErrorCodeController(ErrorCodeService service) {
		this.service = service;
	}

	@ModelAttribute("layers")
	Layer[] layers() {
		return Layer.values();
	}

	@GetMapping
	String list(@RequestParam(required = false) String q, Model model) {
		model.addAttribute("errorCodes", service.search(q));
		model.addAttribute("q", q);
		return "errors/list";
	}

	@GetMapping("/new")
	String createForm(Model model) {
		model.addAttribute("form", ErrorCodeForm.empty());
		return "errors/form";
	}

	@PostMapping
	String create(@Valid @ModelAttribute("form") ErrorCodeForm form, BindingResult result, RedirectAttributes flash) {
		if (!result.hasFieldErrors("code") && service.exists(form.code())) {
			result.rejectValue("code", "duplicate", "이미 등록된 코드입니다.");
		}
		if (result.hasErrors()) {
			return "errors/form";
		}
		service.create(form);
		flash.addFlashAttribute("success", form.code() + "을(를) 등록했습니다.");
		return "redirect:/errors";
	}

	@GetMapping("/{id}/edit")
	String editForm(@PathVariable Long id, Model model) {
		model.addAttribute("form", ErrorCodeForm.from(service.get(id)));
		model.addAttribute("id", id);
		return "errors/form";
	}

	@PostMapping("/{id}")
	String update(@PathVariable Long id, @Valid @ModelAttribute("form") ErrorCodeForm form, BindingResult result,
			Model model, RedirectAttributes flash) {
		if (result.hasErrors()) {
			model.addAttribute("id", id);
			return "errors/form";
		}
		service.update(id, form);
		flash.addFlashAttribute("success", "변경한 내용을 저장했습니다.");
		return "redirect:/errors";
	}

	@PostMapping("/{id}/delete")
	String delete(@PathVariable Long id, RedirectAttributes flash) {
		if (service.delete(id)) {
			flash.addFlashAttribute("success", "오류코드를 삭제했습니다.");
		}
		else {
			flash.addFlashAttribute("error", "이 코드로 등록된 해결 사례가 있어 삭제하지 않았습니다. 사례를 먼저 삭제해 주세요.");
		}
		return "redirect:/errors";
	}

}
