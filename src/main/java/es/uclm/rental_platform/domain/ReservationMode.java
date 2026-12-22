package es.uclm.rental_platform.domain;

/** Determines whether a reservation is confirmed directly or reviewed by its owner. */
public enum ReservationMode {
    DIRECT("Reserva directa"),
    OWNER_APPROVAL("Bajo confirmación del propietario");

    private final String displayName;

    ReservationMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
