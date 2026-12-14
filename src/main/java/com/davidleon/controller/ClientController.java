package com.davidleon.controller;

import com.davidleon.dto.BookingForm;
import com.davidleon.model.AppUser;
import com.davidleon.repository.AppUserRepository;
import com.davidleon.repository.BookingRepository;
import com.davidleon.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.ZoneId;

@Controller
public class ClientController {
    private final AppUserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    public ClientController(AppUserRepository userRepository, BookingRepository bookingRepository,
                            BookingService bookingService) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
    }

    @GetMapping("/cliente/panel")
    public String panel(Authentication authentication, Model model) {
        AppUser client = currentClient(authentication);
        model.addAttribute("client", client);
        model.addAttribute("bookings", bookingRepository.findByClient_IdOrderByBookingDateDescStartTimeDesc(client.getId()));
        model.addAttribute("bookingForm", new BookingForm());
        model.addAttribute("minimumDate", LocalDate.now(ZoneId.of("America/Lima")));
        model.addAttribute("activePage", "booking");
        return "cliente/panel";
    }

    @PostMapping("/cliente/reservas")
    public String requestBooking(Authentication authentication,
                                 @Valid @ModelAttribute("bookingForm") BookingForm bookingForm,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        AppUser client = currentClient(authentication);
        if (bindingResult.hasErrors()) {
            model.addAttribute("client", client);
            model.addAttribute("bookings", bookingRepository.findByClient_IdOrderByBookingDateDescStartTimeDesc(client.getId()));
            model.addAttribute("minimumDate", LocalDate.now(ZoneId.of("America/Lima")));
            model.addAttribute("activePage", "booking");
            return "cliente/panel";
        }

        try {
            bookingService.requestBooking(client, bookingForm);
            redirectAttributes.addFlashAttribute("successMessage", "Tu solicitud fue enviada. David revisará la fecha y confirmará la reserva.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/cliente/panel#nueva-reserva";
    }

    @PostMapping("/cliente/reservas/{id}/cancelar")
    public String cancelBooking(@PathVariable("id") Long id, Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        AppUser client = currentClient(authentication);
        try {
            bookingService.cancelClientBooking(id, client.getId());
            redirectAttributes.addFlashAttribute("successMessage", "La solicitud fue cancelada.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/cliente/panel";
    }

    private AppUser currentClient(Authentication authentication) {
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("No se encontró el perfil del cliente."));
    }
}
