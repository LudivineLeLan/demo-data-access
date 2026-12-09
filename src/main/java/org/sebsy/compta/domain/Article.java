package org.sebsy.compta.domain;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Entity
@Table(name = "article")
public class Article {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_fou", nullable = false)
    private Fournisseur fournisseur;

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    void setFournisseur(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 13, unique = true, updatable = false)
    private String ref;

    @Column(nullable = false, precision = 7, scale = 2)
    private BigDecimal prix;

    private String designation;
    private boolean actif;

    @Transient
    private BigDecimal prixTtc;

    protected Article() {
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Article autre && ref.equals(autre.getRef());
    }

    @Override
    public int hashCode() {
        return ref.hashCode();
    }
    public Article(String ref, BigDecimal prix, String designation, boolean actif) {
        this.ref = Objects.requireNonNull(ref, "ref is mandatory");
        this.prix = Objects.requireNonNull(prix, "prix is mandatory");
        this.designation = designation;
        this.actif = actif;
    }

    public Long getId() {
        return id;
    }

    public String getRef() {
        return ref;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = Objects.requireNonNull(prix, "prix is mandatory")
                .setScale(2, RoundingMode.HALF_UP);
    }

    public String getDesignation() {
        return designation;
    }
    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public boolean isActif() {
        return actif;
    }

    public BigDecimal getPrixTtc() {
        prixTtc = prix.multiply(new BigDecimal("1.20"))
                .setScale(2, RoundingMode.HALF_UP);
        return prixTtc;
    }
}