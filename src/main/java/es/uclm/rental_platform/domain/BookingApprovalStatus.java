package es.uclm.rental_platform.domain;

/** Approval state used by the owner review flow for a booking. */
public enum BookingApprovalStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}
