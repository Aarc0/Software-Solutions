package es.uclm.rental_platform.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class BookingApprovalStatusTest {

    @Test
    void shouldKeepExistingBookingConstructorAccepted() {
        Booking booking = new Booking(null, null, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 21));

        assertEquals(BookingApprovalStatus.ACCEPTED, booking.getApprovalStatus());
    }

    @Test
    void shouldAllowCreatingBookingWithPendingApproval() {
        Booking booking = new Booking(null, null, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 21),
                BookingApprovalStatus.PENDING);

        assertEquals(BookingApprovalStatus.PENDING, booking.getApprovalStatus());
    }

    @Test
    void shouldRejectNullApprovalStatus() {
        Booking booking = new Booking(null, null, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 21));

        assertThrows(IllegalArgumentException.class, () -> booking.setApprovalStatus(null));
    }
}
