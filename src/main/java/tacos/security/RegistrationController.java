package tacos.security;

import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tacos.data.UserRepository;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String registerForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "registration";
    }

    @PostMapping
    public String processRegistration(
            @Valid @ModelAttribute("registrationForm") RegistrationForm form,
            Errors errors
    ) {
        if (!form.isPasswordConfirmed()) {
            errors.rejectValue("confirm", "password.mismatch", "Passwords do not match");
        }

        if (userRepository.findByUsername(form.getUsername()) != null) {
            errors.rejectValue("username", "username.exists", "Username already exists");
        }

        if (errors.hasErrors()) {
            return "registration";
        }

        userRepository.save(form.toUser(passwordEncoder));
        return "redirect:/login?registered";
    }
}
