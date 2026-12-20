package es.uclm.rental_platform.config;

import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //Ademas de esto para poder identificar correctamente a los usuarios se necesitara un UserDetailsServive
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/error", "/login", "/Register", "/Formulary", "/css/**", "/js/**", "/uploads/**").permitAll()
                .requestMatchers("/perfil").authenticated()
                .requestMatchers("/propietario/solicitudes/**").hasRole("OWNER")
                .requestMatchers("/properties/*/edit").hasRole("OWNER")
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
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("usuarioemail")
                .passwordParameter("contrasena")
                .permitAll());//Habilita el login hecho por el equipo.

        return http.build();
    }
}
