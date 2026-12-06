package org.sebsy.compta.domain;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bon")
public class Bon {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_fou", nullable = false)
    private Fournisseur fournisseur;

    public Bon(int numero, LocalDateTime dateCommande, Fournisseur fournisseur) {
        this.numero = numero;
        this.dateCommande = dateCommande;
        this.fournisseur = fournisseur;
    }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    void setFournisseur(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;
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

    @Override
    public boolean equals(Object other) {
        return other instanceof Bon autre && numero == autre.getNumero();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(numero);
    }
}