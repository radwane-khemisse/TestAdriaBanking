package org.sid.beneficiaireservice.entities;

import jakarta.persistence.*;
import org.sid.beneficiaireservice.enums.BeneficiaireType;

import java.util.Objects;

@Entity
@Table(name = "beneficiaires", uniqueConstraints = {
        @UniqueConstraint(name = "uk_beneficiaire_rib", columnNames = "rib")
})
public class Beneficiaire {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nom;

    @Column(nullable = false, length = 50)
    private String prenom;

    @Column(nullable = false, unique = true, length = 34)
    private String rib;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BeneficiaireType type;

    public Beneficiaire() {
    }

    public Beneficiaire(Long id, String nom, String prenom, String rib, BeneficiaireType type) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getRib() {
        return rib;
    }

    public void setRib(String rib) {
        this.rib = rib;
    }

    public BeneficiaireType getType() {
        return type;
    }

    public void setType(BeneficiaireType type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Beneficiaire that = (Beneficiaire) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
