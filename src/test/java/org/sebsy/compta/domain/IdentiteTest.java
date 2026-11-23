package org.sebsy.compta.domain;

import jakarta.persistence.*;
import org.assertj.core.api.Assertions;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.jpa.HibernatePersistenceConfiguration;
import org.hibernate.tool.schema.Action;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.infra.Env;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

class IdentiteTest {
    private static SessionFactory factory;

    @BeforeAll
    static void ouvrirFactory() {
        factory = new HibernatePersistenceConfiguration("identite-test")
                .managedClasses(Fournisseur.class, Article.class, FournisseurParId.class)
                .jdbcUrl(Env.required("DB_URL"))
                .jdbcCredentials(
                        Env.required("DB_USER"),
                        Env.required("DB_PASSWORD"))
                .schemaToolingAction(Action.VALIDATE)
                .createEntityManagerFactory()
                .unwrap(SessionFactory.class);
    }

    @AfterAll
    static void fermerFactory() {
        factory.close();
    }

    @Test
    void identiteParIdPerdLaRechercheDansLeHashSetApresPersist() {
        try (Session session = factory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {

                FournisseurParId fournisseur =
                        new FournisseurParId(nomUnique(), "Nantes");
                Set<FournisseurParId> ensemble = new HashSet<>();
                ensemble.add(fournisseur);

                session.persist(fournisseur);

                Assertions.assertThat(ensemble).hasSize(1);
                Assertions.assertThat(ensemble.contains(fournisseur)).isFalse();
            } finally {
                transaction.rollback();
            }
        }
    }

    @Test
    void identiteParNomResteTrouvableDansLeHashSetApresPersist() {
        try (Session session = factory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Fournisseur fournisseur =
                        new Fournisseur(nomUnique(), Adresse.ville("Nantes"));
                Set<Fournisseur> ensemble = new HashSet<>();
                ensemble.add(fournisseur);

                session.persist(fournisseur);

                Assertions.assertThat(ensemble).hasSize(1);
                Assertions.assertThat(ensemble.contains(fournisseur)).isTrue();
            } finally {
                transaction.rollback();
            }
        }
    }

    @Test
    void articleChargeEstEgalAuProxyObtenuDansUnAutreGestionnaire() {
        try (Session premier = factory.openSession();
             Session second = factory.openSession()) {
            Transaction txPremier = premier.beginTransaction();
            Transaction txSecond = second.beginTransaction();
            try {
                Article charge = premier.find(Article.class, 1L);
                Article reference = second.getReference(Article.class, 1L);

                Assertions.assertThat(reference.getClass())
                        .isNotEqualTo(Article.class);
                Assertions.assertThat(charge).isEqualTo(reference);
            } finally {
                txSecond.rollback();
                txPremier.rollback();
            }
        }
    }
    private static String nomUnique() {
        return "test-" + UUID.randomUUID();
    }
}

@Entity
@Table(name = "fournisseur")
class FournisseurParId {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60, unique = true)
    private String nom;

    @Column(nullable = false)
    private String ville;

    protected FournisseurParId() {
    }

    FournisseurParId(String nom, String ville) {
        this.nom = nom;
        this.ville = ville;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof FournisseurParId that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}