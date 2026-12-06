package org.sebsy.compta.domain;

import org.junit.jupiter.api.Test;
import org.sebsy.compta.infra.Jpa;

import static org.assertj.core.api.Assertions.assertThat;

class EtatsTest {

    @Test
    void etatTransient() {
        var stats = Jpa.statistiques();
        stats.clear();
        Fournisseur f = new Fournisseur("TP07 Etat Transient", Adresse.ville("Nantes"));

        Jpa.factory().callInTransaction(session -> {
            assertThat(session.contains(f)).isFalse();
            assertThat(f.getId()).isNull();
            return null;
        });
        assertThat(stats.getPrepareStatementCount()).isZero();
    }

    @Test
    void managed() {
        var stats = Jpa.statistiques();
        Fournisseur f = Jpa.factory().callInTransaction(session -> {
            Fournisseur nouveau = new Fournisseur("TP07 Etat Managed", Adresse.ville("Nantes"));
            session.persist(nouveau);
            return nouveau;
        });
        stats.clear();
        Jpa.factory().runInTransaction(session -> {
            Fournisseur managed = session.find(Fournisseur.class, f.getId());
            assertThat(session.contains(managed)).isTrue();
            managed.setNom("TP07 Etat Managed Renommé");
        });
        assertThat(stats.getEntityUpdateCount()).isEqualTo(1);
        Jpa.factory().runInTransaction(session -> {
            Fournisseur managed = session.find(Fournisseur.class, f.getId());
            session.remove(managed);
        });
    }

    @Test
    void detached() {
        var stats = Jpa.statistiques();
        Fournisseur f = Jpa.factory().callInTransaction(session -> {
            Fournisseur nouveau = new Fournisseur("TP07 Etat Detached", Adresse.ville("Nantes"));
            session.persist(nouveau);
            return nouveau;
        });
        stats.clear();
        f.setNom("Ne doit pas être sauvegardé");
        assertThat(stats.getEntityUpdateCount()).isZero();
        Jpa.factory().runInTransaction(session -> {
            Fournisseur base = session.find(Fournisseur.class, f.getId());
            session.remove(base);
        });
    }

    @Test
    void removed() {
        var stats = Jpa.statistiques();
        Fournisseur f = Jpa.factory().callInTransaction(session -> {
            Fournisseur nouveau = new Fournisseur("TP07 Etat Removed", Adresse.ville("Nantes"));
            session.persist(nouveau);
            return nouveau;
        });
        stats.clear();
        Jpa.factory().runInTransaction(session -> {
            Fournisseur removed = session.find(Fournisseur.class, f.getId());
            session.remove(removed);
            assertThat(session.contains(removed)).isFalse();
            assertThat(stats.getEntityDeleteCount()).isZero();
        });
        assertThat(stats.getEntityDeleteCount()).isEqualTo(1);
        Jpa.factory().runInTransaction(session ->
                assertThat(session.find(Fournisseur.class, f.getId())).isNull()
        );
    }
}
