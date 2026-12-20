package es.uclm.rental_platform.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import es.uclm.rental_platform.domain.BookingApprovalStatus;
import es.uclm.rental_platform.domain.CancelPolicy;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.ReservationMode;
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

        assertEquals(BookingApprovalStatus.ACCEPTED, booking.getApprovalStatus());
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
    void shouldCreateUnpaidPendingRequestForRenter() {
        property.setReservationMode(ReservationMode.OWNER_APPROVAL);
        User user = new User("renter@test.com", "hashed", "Ana");
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        LocalDate startDate = LocalDate.of(2026, 12, 20);
        LocalDate endDate = startDate.plusDays(2);

        Booking booking = bookingService.requestBooking(user.getEmail(), 1L, startDate, endDate,
                CancelPolicy.REFUNDABLE);

        assertEquals(BookingApprovalStatus.PENDING, booking.getApprovalStatus());
        assertEquals(160.0, booking.getTotalPrice());
        assertEquals(CancelPolicy.REFUNDABLE, booking.getCancelPolicy());
        assertEquals(startDate, booking.getStartDate());
        assertEquals(endDate, booking.getEndDate());
        assertEquals(property, booking.getProperty());
        assertEquals(user.getRenter(), booking.getRenter());
        assertFalse(booking.isActive());
        assertFalse(booking.isPaid());
        verify(bookingRepository).save(booking);
    }

    @Test
    void shouldRejectRequestOverlappingAnotherPendingRequest() {
        property.setReservationMode(ReservationMode.OWNER_APPROVAL);
        User user = new User("renter@test.com", "hashed", "Ana");
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        LocalDate startDate = LocalDate.of(2026, 12, 20);
        LocalDate endDate = startDate.plusDays(2);
        when(bookingRepository.existsByProperty_IdAndApprovalStatusAndStartDateLessThanAndEndDateGreaterThan(
                1L, BookingApprovalStatus.PENDING, endDate, startDate)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> bookingService.requestBooking(user.getEmail(),
                1L, startDate, endDate, CancelPolicy.REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectPaidFlowWhenDatesOverlapPendingRequest() {
        LocalDate startDate = LocalDate.of(2026, 12, 20);
        LocalDate endDate = startDate.plusDays(2);
        when(bookingRepository.existsByProperty_IdAndApprovalStatusAndStartDateLessThanAndEndDateGreaterThan(
                1L, BookingApprovalStatus.PENDING, endDate, startDate)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.calculateTotal(1L, startDate, endDate));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldListOnlyPendingRequestsForRequestedOwner() {
        Booking request = new Booking(property, null, LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 22), BookingApprovalStatus.PENDING);
        when(bookingRepository.findByProperty_Owner_User_EmailAndApprovalStatusOrderByStartDateAsc(
                "owner@test.com", BookingApprovalStatus.PENDING)).thenReturn(List.of(request));

        assertEquals(List.of(request), bookingService.findPendingRequestsForOwner("owner@test.com"));
        verify(bookingRepository).findByProperty_Owner_User_EmailAndApprovalStatusOrderByStartDateAsc(
                "owner@test.com", BookingApprovalStatus.PENDING);
    }

    @Test
    void shouldRejectBlankOwnerEmailWhenListingRequests() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.findPendingRequestsForOwner(" "));
        verify(bookingRepository, never())
                .findByProperty_Owner_User_EmailAndApprovalStatusOrderByStartDateAsc(any(), any());
    }

    @Test
    void shouldFindPendingRequestOnlyForItsOwner() {
        Booking request = new Booking(property, null, LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 22), BookingApprovalStatus.PENDING);
        when(bookingRepository.findByIdAndProperty_Owner_User_EmailAndApprovalStatus(
                7L, "owner@test.com", BookingApprovalStatus.PENDING)).thenReturn(Optional.of(request));

        assertEquals(request, bookingService.findPendingRequestForOwner(7L, "owner@test.com"));
        verify(bookingRepository).findByIdAndProperty_Owner_User_EmailAndApprovalStatus(
                7L, "owner@test.com", BookingApprovalStatus.PENDING);
    }

    @Test
    void shouldRejectPendingRequestOwnedBySomeoneElse() {
        when(bookingRepository.findByIdAndProperty_Owner_User_EmailAndApprovalStatus(
                7L, "other-owner@test.com", BookingApprovalStatus.PENDING)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.findPendingRequestForOwner(7L, "other-owner@test.com"));
    }

    @Test
    void shouldAcceptOwnedPendingRequestAndMarkItActiveButUnpaid() {
        Booking request = new Booking(property, null, LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 22), BookingApprovalStatus.PENDING);
        when(bookingRepository.findByIdAndProperty_Owner_User_EmailAndApprovalStatus(
                7L, "owner@test.com", BookingApprovalStatus.PENDING)).thenReturn(Optional.of(request));

        Booking accepted = bookingService.acceptPendingRequest(7L, "owner@test.com");

        assertEquals(BookingApprovalStatus.ACCEPTED, accepted.getApprovalStatus());
        assertTrue(accepted.isActive());
        assertFalse(accepted.isPaid());
        verify(bookingRepository).save(request);
    }

    @Test
    void shouldRejectOwnedPendingRequestAndKeepItInactive() {
        Booking request = new Booking(property, null, LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 22), BookingApprovalStatus.PENDING);
        when(bookingRepository.findByIdAndProperty_Owner_User_EmailAndApprovalStatus(
                7L, "owner@test.com", BookingApprovalStatus.PENDING)).thenReturn(Optional.of(request));

        Booking rejected = bookingService.rejectPendingRequest(7L, "owner@test.com");

        assertEquals(BookingApprovalStatus.REJECTED, rejected.getApprovalStatus());
        assertFalse(rejected.isActive());
        assertFalse(rejected.isPaid());
        verify(bookingRepository).save(request);
    }

    @Test
    void shouldNotAcceptRequestWhenDatesBecameUnavailable() {
        Booking request = new Booking(property, null, LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 22), BookingApprovalStatus.PENDING);
        when(bookingRepository.findByIdAndProperty_Owner_User_EmailAndApprovalStatus(
                7L, "owner@test.com", BookingApprovalStatus.PENDING)).thenReturn(Optional.of(request));
        when(bookingRepository.existsByIdNotAndProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
                7L, null, request.getEndDate(), request.getStartDate())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> bookingService.acceptPendingRequest(7L, "owner@test.com"));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectApprovalRequestWhenPropertyUsesDirectMode() {
        User user = new User("renter@test.com", "hashed", "Ana");
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        LocalDate startDate = LocalDate.of(2026, 12, 20);

        assertThrows(IllegalArgumentException.class, () -> bookingService.requestBooking(user.getEmail(), 1L,
                startDate, startDate.plusDays(2), CancelPolicy.REFUNDABLE));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectDirectBookingWhenPropertyRequiresOwnerApproval() {
        property.setReservationMode(ReservationMode.OWNER_APPROVAL);
        User user = new User("renter@test.com", "hashed", "Ana");
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        LocalDate startDate = LocalDate.of(2026, 12, 20);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(user.getEmail(), 1L,
                startDate, startDate.plusDays(2), CancelPolicy.REFUNDABLE));
        verify(bookingRepository, never()).save(any(Booking.class));
    }
}
