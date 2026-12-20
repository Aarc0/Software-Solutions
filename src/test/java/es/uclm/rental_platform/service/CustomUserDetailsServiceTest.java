package es.uclm.rental_platform.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.UserRepository;

class CustomUserDetailsServiceTest {

    private UserRepository userRepository;
    private CustomUserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        userRepository = org.mockito.Mockito.mock(UserRepository.class);
        userDetailsService = new CustomUserDetailsService(userRepository);
    }

    @Test
    void shouldLoadUserWithBothAssignedRoles() {
        User user = new User("both@test.com", "hashed", "Alex");
        user.becomeOwner();
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername(user.getEmail());
        Set<String> roles = details.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.toSet());

        assertEquals(user.getEmail(), details.getUsername());
        assertEquals("hashed", details.getPassword());
        assertEquals(Set.of("ROLE_OWNER", "ROLE_RENTER"), roles);
    }

    @Test
    void shouldRejectUnknownUser() {
        when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing@test.com"));
    }

    @Test
    void shouldRejectUserWithoutAssignedProfile() {
        User user = new User("unassigned@test.com", "hashed", "Sam");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(user.getEmail()));
    }
}
