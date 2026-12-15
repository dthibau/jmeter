package org.formation.controller.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Page de login de l'application Web.
 * <p>
 * Reprend le balisage de l'ancienne page par défaut de Spring Security (classe
 * "form-signin", message "Bad credentials" en cas d'échec), sur lequel
 * s'appuient les TPs JMeter : la page par défaut a changé avec Spring Security
 * 6.4.
 */
@Controller
public class LoginController {

	@GetMapping("/login")
	public String login() {
		return "login";
	}
}
