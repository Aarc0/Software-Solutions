package es.uclm.rental_platform.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
        bookingService = new BookingService(bookingRepository, propertyRepository, userRepository);
        property = new Property(null, "Calle 1", "piso", 80.0, 75);

        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldSaveBookingAsPaidWithTotalForStay() {
        User user = new User("renter@test.com", "hashed", "Ana");
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        LocalDate startDate = LocalDate.now().plusDays(3);
        LocalDate endDate = startDate.plusDays(4);

        Booking booking = bookingService.confirmPaidBooking(user.getEmail(), 1L, startDate, endDate,
                CancelPolicy.REFUNDABLE);

        assertEquals(320.0, booking.getTotalPrice());
        assertEquals(CancelPolicy.REFUNDABLE, booking.getCancelPolicy());
        assertEquals(true, booking.isActive());
        assertEquals(true, booking.isPaid());
        verify(bookingRepository).save(booking);
    }

    @Test
    void shouldRejectStayWithDepartureBeforeOrOnArrival() {
        LocalDate startDate = LocalDate.now().plusDays(2);

        assertThrows(IllegalArgumentException.class, () -> bookingService.calculateTotal(1L, startDate, startDate));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectStayThatOverlapsAnActiveBooking() {
        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = startDate.plusDays(2);
        when(bookingRepository.existsByProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
                1L, endDate, startDate)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> bookingService.calculateTotal(1L, startDate, endDate));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingForUserWithoutRenterProfile() {
        User user = new User("owner@test.com", "hashed", "Luis");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        LocalDate startDate = LocalDate.now().plusDays(2);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                user.getEmail(), 1L, startDate, startDate.plusDays(1), CancelPolicy.NON_REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }
}
