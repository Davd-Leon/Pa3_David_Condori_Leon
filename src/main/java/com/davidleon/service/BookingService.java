package com.davidleon.service;

import com.davidleon.dto.BookingForm;
import com.davidleon.model.AppUser;
import com.davidleon.model.Booking;
import com.davidleon.model.BookingStatus;
import com.davidleon.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

@Service
public class BookingService {
    private static final int DEFAULT_DURATION_MINUTES = 60;
    private static final ZoneId PERU_TIME = ZoneId.of("America/Lima");
    private static final List<BookingStatus> BLOCKING_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);
    private static final Set<String> ALLOWED_SERVICES = Set.of(
            "Fotografía casual", "Fotografía de eventos", "Sesión de recién nacidos",
            "Fotografía de estilo de vida", "Producción audiovisual", "Diseño e impresión");

    private final BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Booking requestBooking(AppUser client, BookingForm form) {
        LocalDate today = LocalDate.now(PERU_TIME);
        LocalTime now = LocalTime.now(PERU_TIME);
        if (!ALLOWED_SERVICES.contains(form.getServiceName().trim())) {
            throw new IllegalArgumentException("Selecciona uno de los servicios disponibles.");
        }
        if (form.getBookingDate().isBefore(today)) {
            throw new IllegalArgumentException("No puedes solicitar una fecha que ya pasó.");
        }
        if (form.getBookingDate().isEqual(today) && !form.getStartTime().isAfter(now)) {
            throw new IllegalArgumentException("La hora seleccionada ya pasó. Elige otra hora.");
        }

        LocalTime endTime;
        try {
            endTime = form.getStartTime().plusMinutes(DEFAULT_DURATION_MINUTES);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Selecciona una hora válida.");
        }

        if (!endTime.isAfter(form.getStartTime())) {
            throw new IllegalArgumentException("La sesión debe terminar el mismo día. Elige una hora anterior a las 23:00.");
        }
        if (bookingRepository.hasTimeConflict(form.getBookingDate(), form.getStartTime(), endTime, BLOCKING_STATUSES)) {
            throw new IllegalArgumentException("Ese horario ya está solicitado o reservado. Elige otra hora.");
        }

        Booking booking = new Booking(client, form.getServiceName().trim(), form.getBookingDate(),
                form.getStartTime(), endTime, cleanNotes(form.getNotes()));
        return bookingRepository.save(booking);
    }

    @Transactional
    public void rescheduleBooking(Long bookingId, LocalDate newDate, LocalTime newStartTime) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la reserva solicitada."));
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException("Solo puedes cambiar el horario de una solicitud pendiente o confirmada.");
        }
        LocalDate today = LocalDate.now(PERU_TIME);
        LocalTime now = LocalTime.now(PERU_TIME);
        if (newDate.isBefore(today) || (newDate.isEqual(today) && !newStartTime.isAfter(now))) {
            throw new IllegalArgumentException("No puedes mover una sesión a una fecha u hora que ya pasó.");
        }
        LocalTime newEndTime = newStartTime.plusMinutes(DEFAULT_DURATION_MINUTES);
        if (!newEndTime.isAfter(newStartTime)) {
            throw new IllegalArgumentException("La sesión debe terminar el mismo día. Elige una hora anterior a las 23:00.");
        }
        boolean conflict = bookingRepository.hasTimeConflictExcluding(newDate, newStartTime,
                newEndTime, BLOCKING_STATUSES, booking.getId());
        if (conflict) {
            throw new IllegalArgumentException("Ese horario se cruza con otra solicitud o reserva activa.");
        }
        booking.reschedule(newDate, newStartTime, newEndTime);
    }

    @Transactional
    public void updateStatus(Long bookingId, BookingStatus status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la reserva solicitada."));
        if (status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED) {
            LocalDate today = LocalDate.now(PERU_TIME);
            LocalTime now = LocalTime.now(PERU_TIME);
            if (booking.getBookingDate().isBefore(today) ||
                    (booking.getBookingDate().isEqual(today) && !booking.getStartTime().isAfter(now))) {
                throw new IllegalArgumentException("No puedes activar una reserva cuya fecha u hora ya pasó.");
            }
            boolean conflict = bookingRepository.hasTimeConflictExcluding(booking.getBookingDate(),
                    booking.getStartTime(), booking.getEndTime(), BLOCKING_STATUSES, booking.getId());
            if (conflict) {
                throw new IllegalArgumentException("No puedes confirmar ese horario porque se cruza con otra reserva activa.");
            }
        }
        booking.setStatus(status);
    }

    @Transactional
    public void cancelClientBooking(Long bookingId, Long clientId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la reserva solicitada."));
        if (!booking.getClient().getId().equals(clientId)) {
            throw new IllegalArgumentException("No tienes permiso para modificar esta reserva.");
        }
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Solo puedes cancelar solicitudes que todavía están pendientes.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
    }

    private String cleanNotes(String notes) {
        if (notes == null || notes.isBlank()) return null;
        return notes.trim();
    }
}
