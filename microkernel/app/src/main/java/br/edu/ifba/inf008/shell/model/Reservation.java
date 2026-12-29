package br.edu.ifba.inf008.shell.model;

import br.edu.ifba.inf008.interfaces.exceptions.InvalidStateTransitionException;
import br.edu.ifba.inf008.interfaces.IOccupancy;
import br.edu.ifba.inf008.interfaces.ReservationStatus;
import br.edu.ifba.inf008.interfaces.TimeInterval;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "reservations")
public class Reservation implements IOccupancy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private Requester requester;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_unit_id", nullable = false)
    private EquipmentUnit equipmentUnit;

    @Column(name = "start_at", nullable = false, columnDefinition = "DATETIME")
    private Instant startAt;

    @Column(name = "end_at", nullable = false, columnDefinition = "DATETIME")
    private Instant endAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ReservationStatus status;

    protected Reservation() {}

    public Reservation(Requester requester, EquipmentUnit equipmentUnit, TimeInterval period) {
        this.requester = Objects.requireNonNull(requester, "requester is required");
        this.equipmentUnit = Objects.requireNonNull(equipmentUnit, "equipmentUnit is required");
        Objects.requireNonNull(period, "period is required");
        this.startAt = period.startAt();
        this.endAt = period.endAt();
        this.status = ReservationStatus.CONFIRMED;
    }

    public TimeInterval toInterval() {
        return new TimeInterval(startAt, endAt);
    }

    @Override
    public boolean blocks(TimeInterval requestedPeriod) {
        Objects.requireNonNull(requestedPeriod, "requestedPeriod is required");
        return status == ReservationStatus.CONFIRMED && toInterval().overlaps(requestedPeriod);
    }

    public void cancel(Instant referenceTime) {
        Objects.requireNonNull(referenceTime, "referenceTime is required");
        if (status != ReservationStatus.CONFIRMED) {
            throw new InvalidStateTransitionException("Only CONFIRMED reservations can be cancelled.");
        }
        if (!referenceTime.isBefore(startAt)) {
            throw new InvalidStateTransitionException("Reservation can only be cancelled before it starts.");
        }
        this.status = ReservationStatus.CANCELLED;
    }

    public Long getId() { return id; }
    public Requester getRequester() { return requester; }
    public EquipmentUnit getEquipmentUnit() { return equipmentUnit; }
    public Instant getStartAt() { return startAt; }
    public Instant getEndAt() { return endAt; }
    public ReservationStatus getStatus() { return status; }
}