package es.uclm.rental_platform.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new DelegatingPasswordEncoder("bcrypt", Map.of(
            "bcrypt", new BCryptPasswordEncoder(),
            // Solo para validar temporalmente contraseñas antiguas ya guardadas en texto plano.
            "noop", NoOpPasswordEncoder.getInstance()
        ));
    }

    //Ademas de esto para poder identificar correctamente a los usuarios se necesitara un UserDetailsServive
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            //auth es el configurador de reglas de acceso. El nombre es indiferente, se le entregan las reglas de la lamda expression
            .authorizeHttpRequests(auth -> auth //lambda expresion, dice que al objeto llamado auth se le aplican las siguientes reglas. 
                .requestMatchers(
                    "/listaDeseos",
                    "/properties/*/wishlist",
                    "/properties/*/wishlist/remove"
                ).authenticated()
                .requestMatchers("/", "/error").permitAll()//Rutas permitidas a cualquiera
                //.requestMatchers("/publish").hasRole("OWNER") //solo los que tenga el rol de owner 
                //.requestMatchers("/publish").authenticated()//Rutas que piden que el usario este autenticado
                .anyRequest().permitAll()//Regla general. Permite el resto de rutas

                //Esto solo tiene que estar activo cuando ya se "despliegue" la app
                //.requestMatchers("/h2-console").denyAll() 
            )
            //Evita exigir token csrf cuando se accede a la ruta de la bbdd
            .csrf(csrf -> csrf 
                .ignoringRequestMatchers(PathRequest.toH2Console())
            )
            //Permite uso de iframes del mismo origen
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )
            .formLogin(form -> form.loginPage("/login").permitAll());//Habilita el login hecho por el equipo.

        return http.build();
    }
}
