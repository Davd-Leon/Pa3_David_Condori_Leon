package com.davidleon.controller;

import com.davidleon.model.AppUser;
import com.davidleon.model.UserRole;
import com.davidleon.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationController(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/cliente/crear")
    public String register(@RequestParam("fullName") String fullName,
                           @RequestParam("email") String email,
                           @RequestParam(name = "phone", required = false) String phone,
                           @RequestParam("password") String password,
                           @RequestParam("confirmPassword") String confirmPassword,
                           RedirectAttributes redirectAttributes) {
        String cleanName = fullName == null ? "" : fullName.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        String cleanPhone = phone == null ? "" : phone.trim();

        if (cleanName.length() < 3 || cleanName.length() > 120) {
            redirectAttributes.addFlashAttribute("registerError", "Escribe tu nombre completo (entre 3 y 120 caracteres).");
            return "redirect:/acceso#crear-cuenta";
        }
        if (cleanEmail.length() > 160 || !cleanEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            redirectAttributes.addFlashAttribute("registerError", "Escribe un correo electrónico válido.");
            return "redirect:/acceso#crear-cuenta";
        }
        if (cleanPhone.length() > 30) {
            redirectAttributes.addFlashAttribute("registerError", "El teléfono no debe superar los 30 caracteres.");
            return "redirect:/acceso#crear-cuenta";
        }
        if (password == null || password.length() < 8 || password.length() > 72) {
            redirectAttributes.addFlashAttribute("registerError", "La contraseña debe tener entre 8 y 72 caracteres.");
            return "redirect:/acceso#crear-cuenta";
        }
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("registerError", "Las contraseñas no coinciden.");
            return "redirect:/acceso#crear-cuenta";
        }
        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            redirectAttributes.addFlashAttribute("registerError", "Ya existe una cuenta con ese correo.");
            return "redirect:/acceso#crear-cuenta";
        }

        AppUser client = new AppUser(cleanName, cleanEmail, cleanPhone.isBlank() ? null : cleanPhone,
                passwordEncoder.encode(password), UserRole.CLIENT);
        userRepository.save(client);
        redirectAttributes.addFlashAttribute("registered", "Tu cuenta está lista. Ya puedes iniciar sesión.");
        return "redirect:/acceso";
    }
}
