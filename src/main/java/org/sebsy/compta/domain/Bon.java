package org.sebsy.compta.domain;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.*;
import org.sebsy.compta.service.Conflit;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "bon")
public class Bon {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_fou", nullable = false)
    private Fournisseur fournisseur;

    @OneToMany(mappedBy = "bon", cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Ligne> lignes = new ArrayList<>();

    public Bon(int numero, LocalDateTime dateCommande, Fournisseur fournisseur) {
        this.numero = numero;
        this.dateCommande = dateCommande;
        this.fournisseur = fournisseur;
        this.statut = Statut.BROUILLON;
    }

    public Ligne ajouterLigne(Article article, int quantite) {
        boolean dejaPresente = lignes.stream()
                .anyMatch(l -> Objects.equals(l.getArticle(), article));
        if (dejaPresente) {
            throw new Conflit("Article déjà présent dans le bon : " + article.getRef());
        }
        Ligne ligne = new Ligne(article, this, quantite);
        lignes.add(ligne);
        return ligne;
    }

    public void retirerLigne(Ligne ligne) {
        lignes.remove(ligne);
    }

    public void valider() {
        if (lignes.isEmpty()) {
            throw new IllegalStateException("Impossible de valider un bon sans ligne");
        }
        this.statut = Statut.VALIDE;
    }

    public void livrer(int delai) {
        if (statut != Statut.VALIDE) {
            throw new IllegalStateException("Seul un bon VALIDE peut être livré, statut actuel : " + statut);
        }
        if (delai <= 0) {
            throw new IllegalArgumentException("Le délai doit être strictement positif : " + delai);
        }
        this.delai = delai;
        this.statut = Statut.LIVRE;
    }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    void setFournisseur(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;
    }

    public List<Ligne> getLignes() {
        return lignes;
    }


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, updatable = false)
    private int numero;

    @Column(name = "date_cmde", updatable = false)
    private LocalDateTime dateCommande;

    private Integer delai;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)

    private Statut statut;

    protected Bon() {
    }

    public int getNumero() {
        return numero;
    }

    public LocalDateTime getDateCommande() {
        return dateCommande;
    }

    public BigDecimal getMontant() {
        return lignes.stream()
                .map(Ligne::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Bon autre && numero == autre.getNumero();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(numero);
    }

    public Long getId() {
        return id;
    }

    public Statut getStatut() {
        return statut;
    }

    public Integer getDelai() {
        return delai;
    }
}