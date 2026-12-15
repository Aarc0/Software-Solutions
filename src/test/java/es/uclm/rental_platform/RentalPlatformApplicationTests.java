package es.uclm.rental_platform;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import es.uclm.rental_platform.service.CustomUserDetailsService;

@SpringBootTest
class RentalPlatformApplicationTests {

	@Autowired
	private CustomUserDetailsService userDetailsService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private AuthenticationConfiguration authenticationConfiguration;

	@Test
	void contextLoads() {
	}

	@Test
	void shouldLoadDemoAccountsWithExpectedPasswordsAndRoles() {
		UserDetails renter = userDetailsService.loadUserByUsername("renter");
		UserDetails owner = userDetailsService.loadUserByUsername("owner");

		assertTrue(passwordEncoder.matches("renter", renter.getPassword()));
		assertTrue(renter.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_RENTER")));
		assertTrue(passwordEncoder.matches("owner", owner.getPassword()));
		assertTrue(owner.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_OWNER")));
	}

	@Test
	void shouldAuthenticateWithDemoCredentials() throws Exception {
		AuthenticationManager authenticationManager = authenticationConfiguration.getAuthenticationManager();

		assertTrue(authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated("renter", "renter")).isAuthenticated());
		assertTrue(authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated("owner", "owner")).isAuthenticated());
	}

}
