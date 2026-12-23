package es.uclm.rental_platform.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.UserRepository;
import es.uclm.rental_platform.service.UserService;

/** Pruebas del flujo MVC y CSRF con la aplicación, manteniendo el servicio aislado con Mockito. */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrationControllerMvcTest {

    private static final Pattern CSRF_FIELD = Pattern.compile(
            "<input[^>]*name=\"_csrf\"[^>]*value=\"([^\"]+)\"[^>]*>");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    private static final String LOGIN_TEST_EMAIL = "login-test@example.com";

    @BeforeEach
    void createLoginTestUser() {
        userRepository.findByEmail(LOGIN_TEST_EMAIL).ifPresent(userRepository::delete);
        User user = new User(LOGIN_TEST_EMAIL, passwordEncoder.encode("renter"), "Renter de prueba");
        user.becomeRenter();
        userRepository.save(user);
    }

    @AfterEach
    void removeLoginTestUser() {
        userRepository.findByEmail(LOGIN_TEST_EMAIL).ifPresent(userRepository::delete);
    }

    @Test
    void shouldRenderRegistrationFormWithExpectedFields() throws Exception {
        // El formulario debe conservar los campos, los perfiles y las protecciones acordadas.
        mockMvc.perform(get("/Register"))
                .andExpect(status().isOk())
                .andExpect(view().name("Register"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"email\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"email\" type=\"text\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"confirmPassword\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"password\" type=\"password\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"_csrf\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"OWNER\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"RENTER\"")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("remember-me"))));
    }

    @Test
    void shouldRenderLoginWithEmailAsTheOnlyIdentifier() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("<label for=\"usuarioemail\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">Email</label>")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Usuario o Email"))));
    }

    @Test
    void shouldAuthenticateUsingTheRegisteredEmail() throws Exception {
        mockMvc.perform(login(LOGIN_TEST_EMAIL, "renter"))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/"));
    }

    @Test
    void shouldNotAuthenticateUsingTheDisplayName() throws Exception {
        mockMvc.perform(login("Renter de prueba", "renter"))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .redirectedUrl("/login?error"));
    }

    @Test
    void shouldRegisterUserWithBothSelectedProfilesAndRedirectToHome() throws Exception {
        // Arrange y act: se envía el formulario con ambos perfiles y un token CSRF válido.
        mockMvc.perform(validRegistration()
                        .param("roles", "OWNER", "RENTER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/"));

        verify(userService).crear("ana@example.com", "clave", "Ana", true, true);
    }

    @Test
    void shouldRejectRegistrationWithoutCsrfTokenBeforeCallingService() throws Exception {
        // Spring Security debe bloquear el POST antes de que llegue al servicio.
        mockMvc.perform(post("/Register")
                        .param("username", "Ana")
                        .param("email", "ana@example.com")
                        .param("password", "clave")
                        .param("confirmPassword", "clave")
                        .param("roles", "RENTER"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldShowFormWhenPasswordsDoNotMatchWithoutCallingService() throws Exception {
        // Una confirmación distinta debe devolver el formulario y evitar cualquier alta.
        mockMvc.perform(validRegistration()
                        .param("confirmPassword", "otra-clave")
                        .param("roles", "RENTER"))
                .andExpect(status().isOk())
                .andExpect(view().name("Register"))
                .andExpect(model().attribute("error", "Las contraseñas no coinciden."));

        verifyNoInteractions(userService);
    }

    @Test
    void shouldShowFormWhenNoProfileIsSelectedWithoutCallingService() throws Exception {
        // El usuario debe elegir al menos un perfil para que el servicio reciba la solicitud.
        mockMvc.perform(validRegistration())
                .andExpect(status().isOk())
                .andExpect(view().name("Register"))
                .andExpect(model().attribute("error", "Selecciona al menos un perfil válido."));

        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectUnknownProfileWithoutCallingService() throws Exception {
        // Se envía un valor manipulado para comprobar que solo se aceptan los perfiles conocidos.
        mockMvc.perform(validRegistration().param("roles", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(view().name("Register"))
                .andExpect(model().attribute("error", "Selecciona al menos un perfil válido."));

        verifyNoInteractions(userService);
    }

    @ParameterizedTest
    @MethodSource("requiredFields")
    void shouldRejectBlankRequiredFieldBeforeCallingService(String fieldName) throws Exception {
        // La validación del servidor debe rechazar campos vacíos aunque se omita la validación del navegador.
        Map<String, String> parameters = validParameters();
        parameters.put(fieldName, "");

        mockMvc.perform(registration(parameters).param("roles", "RENTER"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @ParameterizedTest
    @MethodSource("requiredFields")
    void shouldRejectMissingRequiredFieldBeforeCallingService(String fieldName) throws Exception {
        // También se comprueba que la petición no pueda omitir un campo obligatorio.
        Map<String, String> parameters = validParameters();
        parameters.remove(fieldName);

        mockMvc.perform(registration(parameters).param("roles", "RENTER"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldAllowEmailValueWithoutStandardFormat() throws Exception {
        Map<String, String> parameters = validParameters();
        parameters.put("email", "valor sin formato");

        mockMvc.perform(registration(parameters)
                        .param("roles", "RENTER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/"));

        verify(userService).crear("valor sin formato", "clave", "Ana", false, true);
    }

    @Test
    void shouldShowFormWhenEmailIsAlreadyRegistered() throws Exception {
        // Arrange: el servicio simula el rechazo de un correo que ya está ocupado.
        when(userService.crear("ana@example.com", "clave", "Ana", false, true))
                .thenThrow(new IllegalArgumentException("Este email ya esta registrado"));

        mockMvc.perform(validRegistration().param("roles", "RENTER"))
                .andExpect(status().isOk())
                .andExpect(view().name("Register"))
                .andExpect(model().attribute("error", "Este email ya esta registrado"));

        verify(userService).crear("ana@example.com", "clave", "Ana", false, true);
    }

    private static Stream<String> requiredFields() {
        return Stream.of("username", "email", "password", "confirmPassword");
    }

    private MockHttpServletRequestBuilder validRegistration() throws Exception {
        return registration(validParameters());
    }

    private MockHttpServletRequestBuilder login(String email, String password) throws Exception {
        MvcResult formResult = mockMvc.perform(get("/login")).andReturn();
        Matcher csrfField = CSRF_FIELD.matcher(formResult.getResponse().getContentAsString());
        if (!csrfField.find()) {
            throw new AssertionError("El formulario de login no contiene el campo CSRF");
        }

        MockHttpSession session = (MockHttpSession) formResult.getRequest().getSession(false);
        return post("/login")
                .session(session)
                .param("_csrf", csrfField.group(1))
                .param("usuarioemail", email)
                .param("contrasena", password);
    }

    private MockHttpServletRequestBuilder registration(Map<String, String> parameters) throws Exception {
        // Se obtiene el token del formulario y se reutiliza su sesión, como haría el navegador.
        MvcResult formResult = mockMvc.perform(get("/Register")).andReturn();
        Matcher csrfField = CSRF_FIELD.matcher(formResult.getResponse().getContentAsString());
        if (!csrfField.find()) {
            throw new AssertionError("El formulario no contiene el campo CSRF");
        }

        MockHttpSession session = (MockHttpSession) formResult.getRequest().getSession(false);
        MockHttpServletRequestBuilder request = post("/Register")
                .session(session)
                .param("_csrf", csrfField.group(1));
        parameters.forEach((name, value) -> request.param(name, value));
        return request;
    }

    private Map<String, String> validParameters() {
        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("username", "Ana");
        parameters.put("email", "ana@example.com");
        parameters.put("password", "clave");
        parameters.put("confirmPassword", "clave");
        return parameters;
    }
}
