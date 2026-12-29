/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.model;

import br.edu.ifba.inf008.interfaces.IOccupancy;
import br.edu.ifba.inf008.interfaces.TimeInterval;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "maintenance_blocks")
public class MaintenanceBlock implements IOccupancy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_unit_id", nullable = false)
    private EquipmentUnit equipmentUnit;

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(name = "start_at", nullable = false, columnDefinition = "DATETIME")
    private Instant startAt;

    @Column(name = "end_at", nullable = false, columnDefinition = "DATETIME")
    private Instant endAt;

    protected MaintenanceBlock() {}

    public MaintenanceBlock(EquipmentUnit equipmentUnit, String reason, TimeInterval period) {
        this.equipmentUnit = Objects.requireNonNull(equipmentUnit, "equipmentUnit is required");
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("reason must not be blank");
        }
        Objects.requireNonNull(period, "period is required");
        this.reason = reason.trim();
        this.startAt = period.startAt();
        this.endAt = period.endAt();
    }

    private TimeInterval toInterval() {
        return new TimeInterval(startAt, endAt);
    }

    @Override
    public boolean blocks(TimeInterval requestedPeriod) {
        Objects.requireNonNull(requestedPeriod, "requestedPeriod is required");
        return toInterval().overlaps(requestedPeriod);
    }

    public Long getId() { return id; }
    public EquipmentUnit getEquipmentUnit() { return equipmentUnit; }
    public String getReason() { return reason; }
    public Instant getStartAt() { return startAt; }
    public Instant getEndAt() { return endAt; }
}