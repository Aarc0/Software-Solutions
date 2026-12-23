package es.uclm.rental_platform.service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.UserRepository;

/** Comprueba que cada usuario recibe los roles que le corresponden según sus perfiles. */
class CustomUserDetailsServiceTest {

    private UserRepository userRepository;
    private CustomUserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userDetailsService = new CustomUserDetailsService(userRepository);
    }

    private Set<String> rolesOf(UserDetails details) {
        return details.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.toSet());
    }

    @Test
    void shouldLoadUserWithBothAssignedRoles() {
        User user = new User("both@test.com", "hashed", "Alex");
        user.becomeOwner();
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername(user.getEmail());

        assertEquals(user.getEmail(), details.getUsername());
        assertEquals("hashed", details.getPassword());
        assertEquals(Set.of("ROLE_OWNER", "ROLE_RENTER"), rolesOf(details));
    }

    @Test
    void shouldGiveOnlyRenterRoleToUserWithRenterProfile() {
        User user = new User("renter@test.com", "hashed", "Miguel");
        user.becomeRenter();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername(user.getEmail());

        assertEquals(Set.of("ROLE_RENTER"), rolesOf(details));
    }

    @Test
    void shouldGiveOnlyOwnerRoleToUserWithOwnerProfile() {
        User user = new User("owner@test.com", "hashed", "Aitor");
        user.becomeOwner();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername(user.getEmail());

        assertEquals(Set.of("ROLE_OWNER"), rolesOf(details));
    }

    @Test
    void shouldRejectUnknownUser() {
        when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing@test.com"));
    }

    // @Test
    // void shouldRejectDisplayNameWhenLoginRequiresEmail() {
    //     User user = new User("ana@example.com", "hashed", "Ana");
    //     user.becomeRenter();
    //     when(userRepository.findByEmail(user.getName())).thenReturn(Optional.empty());

    //     assertThrows(UsernameNotFoundException.class,
    //             () -> userDetailsService.loadUserByUsername(user.getName()));
    // }

    @Test
    void shouldRejectUserWithoutAssignedProfile() {
        User user = new User("unassigned@test.com", "hashed", "Sam");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(user.getEmail()));
    }
}
