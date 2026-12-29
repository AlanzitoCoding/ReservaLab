/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.model;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "equipment_units")
public class EquipmentUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_type_id", nullable = false)
    private EquipmentType equipmentType;

    @Column(name = "asset_tag", nullable = false, unique = true, length = 40)
    private String assetTag;

    protected EquipmentUnit() {}

    public EquipmentUnit(EquipmentType equipmentType, String assetTag) {
        this.equipmentType = Objects.requireNonNull(equipmentType, "equipmentType is required");
        if (assetTag == null || assetTag.isBlank()) {
            throw new IllegalArgumentException("assetTag must not be blank");
        }
        this.assetTag = assetTag.trim();
    }

    public Long getId() { return id; }
    public EquipmentType getEquipmentType() { return equipmentType; }
    public String getAssetTag() { return assetTag; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EquipmentUnit other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}