package org.sebsy.compta.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bon")
public class Bon {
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