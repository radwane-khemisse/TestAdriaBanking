package org.sid.virementservice.entities;

import jakarta.persistence.*;
import org.sid.virementservice.enums.VirementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "virements", indexes = {
        @Index(name = "idx_virement_beneficiaire", columnList = "beneficiaireId")
})
public class Virement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long beneficiaireId;

    @Column(nullable = false, length = 34)
    private String sourceRib;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false)
    private LocalDateTime dateVirement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VirementType type;

    public Virement() {
    }

    public Virement(Long id, Long beneficiaireId, String sourceRib, BigDecimal montant,
                    String description, LocalDateTime dateVirement, VirementType type) {
        this.id = id;
        this.beneficiaireId = beneficiaireId;
        this.sourceRib = sourceRib;
        this.montant = montant;
        this.description = description;
        this.dateVirement = dateVirement;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBeneficiaireId() {
        return beneficiaireId;
    }

    public void setBeneficiaireId(Long beneficiaireId) {
        this.beneficiaireId = beneficiaireId;
    }

    public String getSourceRib() {
        return sourceRib;
    }

    public void setSourceRib(String sourceRib) {
        this.sourceRib = sourceRib;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDateVirement() {
        return dateVirement;
    }

    public void setDateVirement(LocalDateTime dateVirement) {
        this.dateVirement = dateVirement;
    }

    public VirementType getType() {
        return type;
    }

    public void setType(VirementType type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Virement virement = (Virement) o;
        return Objects.equals(id, virement.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
