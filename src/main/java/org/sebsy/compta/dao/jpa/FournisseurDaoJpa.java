package org.sebsy.compta.dao.jpa;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.sebsy.compta.dao.FournisseurDao;
import org.sebsy.compta.dao.PersistenceFailure;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;

import java.util.List;
import java.util.Optional;

public class FournisseurDaoJpa implements FournisseurDao {

    private final SessionFactory factory;

    public FournisseurDaoJpa() {
        this(Jpa.factory());
    }

    public FournisseurDaoJpa(EntityManagerFactory emf) {
        this.factory = emf.unwrap(SessionFactory.class);
    }

    @Override
    public List<Fournisseur> toutes() {
        return entoure(() -> factory.callInTransaction(session ->
                session.createQuery("select f from Fournisseur f", Fournisseur.class).getResultList()
        ));
    }

    @Override
    public Optional<Fournisseur> parId(long id) {
        return entoure(() -> factory.callInTransaction(session ->
                Optional.ofNullable(session.find(Fournisseur.class, id))
        ));
    }

    @Override
    public Optional<Fournisseur> parNom(String nom) {
        return entoure(() -> factory.callInTransaction(session ->
                session.createQuery(
                                "select f from Fournisseur f where f.nom = :nom", Fournisseur.class)
                        .setParameter("nom", nom)
                        .getResultStream().findFirst()
        ));
    }

    @Override
    public List<Fournisseur> parVille(String ville) {
        return entoure(() -> factory.callInTransaction(session ->
                session.createQuery(
                                "select f from Fournisseur f where f.adresse.ville = :ville", Fournisseur.class)
                        .setParameter("ville", ville)
                        .getResultList()
        ));
    }

    @Override
    public Fournisseur creer(Fournisseur fournisseur) {
        return entoure(() -> factory.callInTransaction(session -> {
            session.persist(fournisseur);
            return fournisseur;
        }));
    }

    @Override
    public boolean renommer(long id, String nom) {
        return entoure(() -> factory.callInTransaction(session -> {
            Fournisseur fournisseur = session.find(Fournisseur.class, id);
            if (fournisseur == null) return false;
            fournisseur.setNom(nom);
            return true;
        }));
    }

    @Override
    public boolean supprimer(long id) {
        return entoure(() -> factory.callInTransaction(session -> {
            Fournisseur fournisseur = session.find(Fournisseur.class, id);
            if (fournisseur == null) return false;
            session.remove(fournisseur);
            return true;
        }));
    }

    public List<Fournisseur> findAll() {
        return toutes();
    }

    public Optional<Fournisseur> findById(long id) {
        return parId(id);
    }

    public Optional<Fournisseur> byName(String nom) {
        return parNom(nom);
    }

    public List<Fournisseur> byVille(String ville) {
        return parVille(ville);
    }

    private static <T> T entoure(java.util.concurrent.Callable<T> operation) {
        try {
            return operation.call();
        } catch (RuntimeException e) {
            throw new PersistenceFailure("Échec JPA", e);
        } catch (Exception e) {
            throw new PersistenceFailure("Échec JPA", e);
        }
    }
}
