package es.uclm.rental_platform.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.BookingRepository;
import es.uclm.rental_platform.repository.UserRepository;

class ProfileServiceTest {

    private UserRepository userRepository;
    private BookingRepository bookingRepository;
    private ProfileService profileService;

    @BeforeEach
    void setUp() {
        userRepository = org.mockito.Mockito.mock(UserRepository.class);
        bookingRepository = org.mockito.Mockito.mock(BookingRepository.class);
        profileService = new ProfileService(userRepository, bookingRepository);
    }

    @Test
    void shouldReturnBookingsForRenter() {
        User user = new User("renter@test.com", "hashed", "Ana");
        user.becomeRenter();
        List<Booking> bookings = List.of(org.mockito.Mockito.mock(Booking.class));
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(bookingRepository.findByRenter_User_EmailOrderByStartDateDesc(user.getEmail())).thenReturn(bookings);

        assertEquals(bookings, profileService.findBookingsForUser(user.getEmail()));
        verify(bookingRepository).findByRenter_User_EmailOrderByStartDateDesc(user.getEmail());
    }

    @Test
    void shouldReturnNoBookingsForUserWithoutRenterProfile() {
        User user = new User("owner@test.com", "hashed", "Luis");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        assertEquals(List.of(), profileService.findBookingsForUser(user.getEmail()));
        verify(bookingRepository, never()).findByRenter_User_EmailOrderByStartDateDesc(user.getEmail());
    }

    @Test
    void shouldReturnNoBookingsForUnknownUser() {
        when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        assertEquals(List.of(), profileService.findBookingsForUser("missing@test.com"));
        verify(bookingRepository, never()).findByRenter_User_EmailOrderByStartDateDesc("missing@test.com");
    }
}
