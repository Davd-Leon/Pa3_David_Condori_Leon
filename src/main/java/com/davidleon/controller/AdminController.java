package com.davidleon.controller;

import com.davidleon.model.BookingStatus;
import com.davidleon.model.UserRole;
import com.davidleon.repository.AppUserRepository;
import com.davidleon.repository.BookingRepository;
import com.davidleon.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {
    private final BookingRepository bookingRepository;
    private final AppUserRepository userRepository;
    private final BookingService bookingService;

    public AdminController(BookingRepository bookingRepository, AppUserRepository userRepository,
                           BookingService bookingService) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.bookingService = bookingService;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("activePage", "admin");
        model.addAttribute("bookings", bookingRepository.findAllWithClientOrderByBookingDateAscStartTimeAsc());
        model.addAttribute("clients", userRepository.findByRoleOrderByCreatedAtDesc(UserRole.CLIENT));
        model.addAttribute("pendingCount", bookingRepository.countByStatus(BookingStatus.PENDING));
        model.addAttribute("confirmedCount", bookingRepository.countByStatus(BookingStatus.CONFIRMED));
        model.addAttribute("clientCount", userRepository.countByRole(UserRole.CLIENT));
        model.addAttribute("totalCount", bookingRepository.count());
        model.addAttribute("statuses", BookingStatus.values());
        return "admin/dashboard";
    }

    @PostMapping("/admin/reservas/{id}/horario")
    public String reschedule(@PathVariable("id") Long id,
                             @RequestParam("bookingDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bookingDate,
                             @RequestParam("startTime") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
                             RedirectAttributes redirectAttributes) {
        try {
            bookingService.rescheduleBooking(id, bookingDate, startTime);
            redirectAttributes.addFlashAttribute("successMessage", "El horario de la sesión fue actualizado.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/reservas/{id}/estado")
    public String updateStatus(@PathVariable("id") Long id,
                               @RequestParam("status") BookingStatus status,
                               RedirectAttributes redirectAttributes) {
        try {
            bookingService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "El estado de la reserva fue actualizado.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin";
    }
}
