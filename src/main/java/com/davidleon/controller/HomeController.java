package com.davidleon.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.stream.IntStream;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("activePage", "home");
        model.addAttribute("featuredPhotos", List.of("/img/IMG_3300.jpg", "/img/IMG_3303.jpg", "/fotos/4.jpg", "/fotos/8.jpg", "/fotos/17.jpg"));
        return "index";
    }

    @GetMapping("/sobre-mi")
    public String about(Model model) {
        model.addAttribute("activePage", "about");
        List<String> photos = new java.util.ArrayList<>();
        photos.add("/img/IMG_3300.jpg");
        photos.add("/img/IMG_3303.jpg");
        photos.addAll(IntStream.rangeClosed(1, 25).mapToObj(i -> "/fotos/" + i + ".jpg").toList());
        model.addAttribute("photos", photos);
        return "sobre-mi";
    }

    @GetMapping("/contacto")
    public String contact(Model model) {
        model.addAttribute("activePage", "contact");
        return "contacto";
    }

    @GetMapping("/agenda")
    public String agenda(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities().stream()
                .noneMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN") || authority.getAuthority().equals("ROLE_CLIENT"))) {
            return "redirect:/acceso";
        }
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return admin ? "redirect:/admin" : "redirect:/cliente/panel";
    }

    @GetMapping("/cliente/registro")
    public String registration() {
        return "redirect:/acceso#crear-cuenta";
    }

    @GetMapping("/acceso")
    public String access(Authentication authentication, Model model) {
        if (authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN") || authority.getAuthority().equals("ROLE_CLIENT"))) {
            return "redirect:/agenda";
        }
        model.addAttribute("activePage", "access");
        return "acceso";
    }
}
