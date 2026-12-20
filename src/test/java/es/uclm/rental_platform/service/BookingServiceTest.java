package es.uclm.rental_platform.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.domain.CancelPolicy;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.BookingRepository;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

class BookingServiceTest {

    private BookingRepository bookingRepository;
    private PropertyRepository propertyRepository;
    private UserRepository userRepository;
    private BookingService bookingService;
    private Property property;

    @BeforeEach
    void setUp() {
        bookingRepository = mock(BookingRepository.class);
        propertyRepository = mock(PropertyRepository.class);
        userRepository = mock(UserRepository.class);
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneId.of("UTC"));
        bookingService = new BookingService(bookingRepository, propertyRepository, userRepository, fixedClock);
        property = new Property(null, "Calle 1", "piso", 80.0, 75);
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldSaveBookingAsPaidWithTotalForStay() {
        User user = new User("renter@test.com", "hashed", "Ana");
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        LocalDate startDate = LocalDate.now(Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneId.of("UTC"))).plusDays(3);
        LocalDate endDate = startDate.plusDays(4);

        Booking booking = bookingService.confirmPaidBooking(user.getEmail(), 1L, startDate, endDate,
                CancelPolicy.REFUNDABLE);

        assertEquals(320.0, booking.getTotalPrice());
        assertEquals(CancelPolicy.REFUNDABLE, booking.getCancelPolicy());
        assertTrue(booking.isActive());
        assertTrue(booking.isPaid());
        assertEquals(startDate, booking.getStartDate());
        assertEquals(endDate, booking.getEndDate());
        assertEquals(property, booking.getProperty());
        assertEquals(user.getRenter(), booking.getRenter());
        verify(bookingRepository).save(booking);
    }

    @Test
    void shouldRejectStayWithDepartureBeforeOrOnArrival() {
        User user = new User("renter@test.com", "hashed", "Ana");
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        LocalDate startDate = LocalDate.now(Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneId.of("UTC"))).plusDays(2);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                user.getEmail(), 1L, startDate, startDate, CancelPolicy.REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectStayThatOverlapsAnActiveBooking() {
        User user = new User("renter@test.com", "hashed", "Ana");
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        LocalDate startDate = LocalDate.now(Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneId.of("UTC"))).plusDays(2);
        LocalDate endDate = startDate.plusDays(2);
        when(bookingRepository.existsByProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
                1L, endDate, startDate)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                user.getEmail(), 1L, startDate, endDate, CancelPolicy.REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingForUserWithoutRenterProfile() {
        User user = new User("owner@test.com", "hashed", "Luis");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        LocalDate startDate = LocalDate.now(Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneId.of("UTC"))).plusDays(2);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                user.getEmail(), 1L, startDate, startDate.plusDays(1), CancelPolicy.NON_REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectNullDatesWithoutSavingBooking() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, null, LocalDate.of(2026, 12, 20), CancelPolicy.REFUNDABLE));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectStayStartingInThePastWithoutSavingBooking() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 20),
                CancelPolicy.REFUNDABLE));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectNullCancellationPolicyWithoutSavingBooking() {
        LocalDate startDate = LocalDate.of(2026, 12, 20);
        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, startDate, startDate.plusDays(1), null));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectUnknownPropertyWithoutSavingBooking() {
        when(propertyRepository.findById(99L)).thenReturn(Optional.empty());
        LocalDate startDate = LocalDate.of(2026, 12, 20);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 99L, startDate, startDate.plusDays(1), CancelPolicy.REFUNDABLE));
        verify(bookingRepository, never()).save(any(Booking.class));
    }
}
