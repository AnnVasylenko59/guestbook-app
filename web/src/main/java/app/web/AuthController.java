package app.web;

import app.core.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AppStatsService appStatsService;
    private final Map<String, String> pendingConfirmations = new ConcurrentHashMap<>();

    public AuthController(
            UserService userService,
            PasswordEncoder passwordEncoder,
            AppStatsService appStatsService
    ) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.appStatsService = appStatsService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("username", "");
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String username,
            @RequestParam String password,
            Model model
    ) {
        String cleanUsername = username == null ? "" : username.trim();
        if (cleanUsername.isEmpty() || password == null || password.isBlank()) {
            model.addAttribute("error", "Заповніть логін і пароль");
            return "auth/register";
        }

        if (userService.findByUsername(cleanUsername).isPresent()) {
            model.addAttribute("error", "Користувач із таким логіном уже існує");
            return "auth/register";
        }

        userService.registerUser(cleanUsername, passwordEncoder.encode(password), "USER");

        String code = UUID.randomUUID().toString();
        pendingConfirmations.put(code, cleanUsername);
        log.info("Registered user '{}'. Confirmation link: /confirm?code={}", cleanUsername, code);

        return "redirect:/login?registered";
    }

    @GetMapping("/confirm")
    public String confirmAccount(@RequestParam(required = false) String code, Model model) {
        if (code != null && pendingConfirmations.containsKey(code)) {
            String username = pendingConfirmations.remove(code);
            model.addAttribute("confirmedUser", username);
        }
        return "auth/confirm";
    }

    @GetMapping("/admin/diagnostics")
    public String adminDiagnostics(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("diagnostics", appStatsService.getAdminDiagnostics());
        return "redirect:/books";
    }

    @GetMapping("/403")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String forbiddenPage() {
        return "error/403";
    }

    @GetMapping("/404")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFoundPage() {
        return "error/404";
    }
}