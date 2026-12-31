package io.github.almondshin.errorguide.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class PageController {

	@GetMapping("/login")
	String login() {
		return "login";
	}

}
