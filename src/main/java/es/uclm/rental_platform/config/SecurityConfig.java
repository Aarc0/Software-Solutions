package es.uclm.rental_platform.config;

import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    //Ademas de esto para poder identificar correctamente a los usuarios se necesitara un UserDetailsServive
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            SecurityContextRepository securityContextRepository) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/error", "/login", "/Register", "/css/**", "/js/**", "/uploads/**").permitAll()
                .requestMatchers("/perfil").authenticated()
                .requestMatchers("/properties/*/wishlist", "/properties/*/wishlist/remove").hasRole("RENTER")
                .requestMatchers("/reservar/**").hasRole("RENTER")
                .requestMatchers("/publish", "/Formulary").hasRole("OWNER")
                .anyRequest().permitAll()
            )

            //Evita exigir token csrf cuando se accede a la ruta de la bbdd
            .csrf(csrf -> csrf 
                .ignoringRequestMatchers(PathRequest.toH2Console())
            )
            //Permite uso de iframes del mismo origen
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )
            .securityContext(context -> context.securityContextRepository(securityContextRepository))
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("usuarioemail")
                .passwordParameter("contrasena")
                .permitAll())
            .exceptionHandling(exceptions -> exceptions.accessDeniedHandler((request, response, denied) -> {
                String path = request.getRequestURI();
                String action = path.startsWith("/reservar/") ? "reservation" : "publish";
                response.sendRedirect("/?roleError=" + action);
            }))
            .rememberMe(Customizer.withDefaults()) // Habilita el "recordarme"
            //Para cerrar sesión
            .logout(logout -> logout
                .logoutUrl("/logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID", "remember-me")
                .logoutSuccessUrl("/?logout")
                .permitAll());
        return http.build();
    }

}
