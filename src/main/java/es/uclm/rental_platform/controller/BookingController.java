/*
 * Rental Platform
 * Proyecto académico de Ingeniería del Software.
 */
package es.uclm.rental_platform.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.regex.Pattern;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import es.uclm.rental_platform.domain.CancelPolicy;
import es.uclm.rental_platform.service.BookingService;

/** Presenta el formulario de reserva y el paso de pago simulado. */
@Controller
public class BookingController {

    private static final String PROPERTY_ATTRIBUTE = "property";
    private static final String CANCEL_POLICIES_ATTRIBUTE = "cancelPolicies";
    private static final String ERROR_MESSAGE_ATTRIBUTE = "errorMessage";
    private static final int MIN_CARDHOLDER_LENGTH = 2;
    private static final String RESERVATION_VIEW = "reservation";
    /** Patrones reutilizables para validar y normalizar los datos de tarjeta. */
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");
    private static final Pattern CARD_NUMBER_PATTERN = Pattern.compile("\\d{13,19}");
    private static final Pattern CVV_PATTERN = Pattern.compile("\\d{3,4}");
    private static final Pattern EXPIRY_PATTERN = Pattern.compile("\\d{4}-\\d{2}");

    private final BookingService bookingService;

    private static final String START_DATE_ATTRIBUTE = "startDate";
    private static final String END_DATE_ATTRIBUTE = "endDate";
    private static final String CANCEL_POLICY_ATTRIBUTE = "cancelPolicy";
    private static final String TOTAL_ATTRIBUTE = "total";
    private static final String PAYMENT_ERROR_ATTRIBUTE = "paymentError";
    private static final String PAYMENT_VIEW = "payment";

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/reservar/{propertyId}")
    public String reservationForm(@PathVariable Long propertyId, Model model) {
        loadProperty(propertyId, model);
        model.addAttribute(CANCEL_POLICIES_ATTRIBUTE, CancelPolicy.values());
        return RESERVATION_VIEW;
    }

    @PostMapping("/reservar/pago")
    public String paymentForm(@RequestParam Long propertyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam CancelPolicy cancelPolicy, Model model) {
        loadProperty(propertyId, model);
        addReservationDetails(model, startDate, endDate, cancelPolicy);
        if (!addTotalOrReservationError(propertyId, startDate, endDate, model)) {
            return RESERVATION_VIEW;
        }
        return PAYMENT_VIEW;
    }

    @PostMapping("/reservar/confirmar")
    public String confirmPayment(@RequestParam Long propertyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam CancelPolicy cancelPolicy,
            @RequestParam(required = false) String cardholder,
            @RequestParam(required = false) String cardNumber,
            @RequestParam(required = false) String expiry,
            @RequestParam(required = false) String cvv,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {
        // Validacion simple de pago (no se guarda)
        String paymentError = validatePayment(cardholder, cardNumber, expiry, cvv);
        if (paymentError != null) {
            loadProperty(propertyId, model);
            addReservationDetails(model, startDate, endDate, cancelPolicy);
            if (!addTotalOrReservationError(propertyId, startDate, endDate, model)) {
                return RESERVATION_VIEW;
            }
            model.addAttribute(PAYMENT_ERROR_ATTRIBUTE, paymentError);
            return PAYMENT_VIEW;
        }
        try {
            bookingService.confirmPaidBooking(principal.getName(), propertyId, startDate, endDate, cancelPolicy);
        } catch (IllegalArgumentException exception) {
            loadProperty(propertyId, model);
            model.addAttribute(CANCEL_POLICIES_ATTRIBUTE, CancelPolicy.values());
            model.addAttribute(ERROR_MESSAGE_ATTRIBUTE, exception.getMessage());
            return RESERVATION_VIEW;
        }
        redirectAttributes.addFlashAttribute("bookingConfirmed", "Reserva confirmada y pagada.");
        return "redirect:/perfil";
    }

    @PostMapping("/reservar/solicitar")
    public String requestBooking(@RequestParam Long propertyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam CancelPolicy cancelPolicy,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            bookingService.requestBooking(principal.getName(), propertyId, startDate, endDate, cancelPolicy);
        } catch (IllegalArgumentException exception) {
            loadProperty(propertyId, model);
            model.addAttribute(CANCEL_POLICIES_ATTRIBUTE, CancelPolicy.values());
            addReservationDetails(model, startDate, endDate, cancelPolicy);
            model.addAttribute(ERROR_MESSAGE_ATTRIBUTE, exception.getMessage());
            return RESERVATION_VIEW;
        }
        redirectAttributes.addFlashAttribute("bookingRequested", "Solicitud enviada al propietario para su aprobación.");
        return "redirect:/perfil";
    }

    private void loadProperty(Long propertyId, Model model) {
        try {
            model.addAttribute(PROPERTY_ATTRIBUTE, bookingService.findProperty(propertyId));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private void addReservationDetails(Model model, LocalDate startDate, LocalDate endDate,
            CancelPolicy cancelPolicy) {
        model.addAttribute(START_DATE_ATTRIBUTE, startDate);
        model.addAttribute(END_DATE_ATTRIBUTE, endDate);
        model.addAttribute(CANCEL_POLICY_ATTRIBUTE, cancelPolicy);
    }

    private boolean addTotalOrReservationError(Long propertyId, LocalDate startDate, LocalDate endDate,
            Model model) {
        try {
            model.addAttribute(TOTAL_ATTRIBUTE, bookingService.calculateTotal(propertyId, startDate, endDate));
            return true;
        } catch (IllegalArgumentException exception) {
            model.addAttribute(CANCEL_POLICIES_ATTRIBUTE, CancelPolicy.values());
            model.addAttribute(ERROR_MESSAGE_ATTRIBUTE, exception.getMessage());
            return false;
        }
    }

    private String validatePayment(String cardholder, String cardNumber, String expiry, String cvv) {
        if (cardholder == null || cardholder.trim().length() < MIN_CARDHOLDER_LENGTH)
        {
            return "El titular es obligatorio.";
        }
        if (cardNumber == null) {
            return "El numero de tarjeta es obligatorio.";
        }
        String digits = WHITESPACE_PATTERN.matcher(cardNumber).replaceAll("");
        if (!CARD_NUMBER_PATTERN.matcher(digits).matches()) {
            return "El numero de tarjeta debe tener entre 13 y 19 digitos.";
        }
        if (cvv == null || !CVV_PATTERN.matcher(cvv).matches()) {
            return "El CVV debe tener 3 o 4 digitos.";
        }
        if (expiry == null || !EXPIRY_PATTERN.matcher(expiry).matches()) {
            return "La caducidad no es valida.";
        }
        try {
            YearMonth ym = YearMonth.parse(expiry);
            if (ym.isBefore(YearMonth.now())) {
                return "La tarjeta esta caducada.";
            }
        } catch (Exception e) {
            return "La caducidad no es valida.";
        }
        return null;
  }
}
