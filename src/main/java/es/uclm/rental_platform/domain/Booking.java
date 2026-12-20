package es.uclm.rental_platform.domain;

import java.time.LocalDate;

import org.springframework.cglib.core.Local;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Table;

@Entity 
@Table(name = "booking")
public class Booking {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) //IDENTITY hace que el atributo id sea autoincremental 
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)// LAZY solo carga el objeto cuando se usa
    @JoinColumn(name = "property_id")
    private Property property;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "renter_id")
    private Renter renter;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING) // Pillar los valores posibles del enum
    @Column(name = "cancel_policy", nullable = false)
    private CancelPolicy cancelPolicy;

    @Column(name = "total_price")
    private Double totalPrice;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private boolean paid;

    // Nullable during schema evolution so existing rows remain readable; null is
    // normalized to ACCEPTED because the existing flow creates confirmed bookings.
    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status")
    private BookingApprovalStatus approvalStatus = BookingApprovalStatus.ACCEPTED;

    // Constructor requerido por JPA para reconstruir reservas desde la base de datos.
    protected Booking() {
    }

    public Booking(Property property,Renter renter, LocalDate startDate, LocalDate endDate)
    {
        this(property, renter, startDate, endDate, BookingApprovalStatus.ACCEPTED);
    }

    /** Constructor for new approval-based reservation flows. */
    public Booking(Property property, Renter renter, LocalDate startDate, LocalDate endDate,
            BookingApprovalStatus approvalStatus) {
        this.property = property;
        this.renter = renter;
        this.startDate = startDate;
        this.endDate = endDate;
        setApprovalStatus(approvalStatus);
    }

    public Long getId() {
        return id;
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }

    public Renter getRenter() {
        return renter;
    }

    public void setRenter(Renter renter) {
        this.renter = renter;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public CancelPolicy getCancelPolicy() {
        return cancelPolicy;
    }

    public void setCancelPolicy(CancelPolicy cancelPolicy) {
        this.cancelPolicy = cancelPolicy;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public BookingApprovalStatus getApprovalStatus() {
        return approvalStatus == null ? BookingApprovalStatus.ACCEPTED : approvalStatus;
    }

    public void setApprovalStatus(BookingApprovalStatus approvalStatus) {
        if (approvalStatus == null) {
            throw new IllegalArgumentException("El estado de aprobación es obligatorio");
        }
        this.approvalStatus = approvalStatus;
    }

    @PostLoad
    @PrePersist
    @PreUpdate
    private void normalizeApprovalStatus() {
        if (approvalStatus == null) {
            approvalStatus = BookingApprovalStatus.ACCEPTED;
        }
    }


    
}
