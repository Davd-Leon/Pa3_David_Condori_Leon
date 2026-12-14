package com.davidleon.repository;

import com.davidleon.model.Booking;
import com.davidleon.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("select b from Booking b join fetch b.client order by b.bookingDate asc, b.startTime asc")
    List<Booking> findAllWithClientOrderByBookingDateAscStartTimeAsc();

    List<Booking> findByClient_IdOrderByBookingDateDescStartTimeDesc(Long clientId);
    long countByStatus(BookingStatus status);

    @Query("select case when count(b) > 0 then true else false end " +
           "from Booking b where b.bookingDate = :date " +
           "and b.status in :statuses " +
           "and b.startTime < :requestedEnd and b.endTime > :requestedStart")
    boolean hasTimeConflict(@Param("date") LocalDate date,
                            @Param("requestedStart") LocalTime requestedStart,
                            @Param("requestedEnd") LocalTime requestedEnd,
                            @Param("statuses") Collection<BookingStatus> statuses);

    @Query("select case when count(b) > 0 then true else false end " +
           "from Booking b where b.bookingDate = :date and b.id <> :excludedId " +
           "and b.status in :statuses " +
           "and b.startTime < :requestedEnd and b.endTime > :requestedStart")
    boolean hasTimeConflictExcluding(@Param("date") LocalDate date,
                                     @Param("requestedStart") LocalTime requestedStart,
                                     @Param("requestedEnd") LocalTime requestedEnd,
                                     @Param("statuses") Collection<BookingStatus> statuses,
                                     @Param("excludedId") Long excludedId);
}
