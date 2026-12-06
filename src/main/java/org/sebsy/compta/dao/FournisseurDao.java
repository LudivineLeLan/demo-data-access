package org.sebsy.compta.dao;

import org.sebsy.compta.domain.Fournisseur;

import java.util.List;
import java.util.Optional;

public interface FournisseurDao {
    List<Fournisseur> toutes();
    Optional<Fournisseur> parId(long id);
    Optional<Fournisseur> parNom(String nom);
    List<Fournisseur> parVille(String ville);
    Fournisseur creer(Fournisseur fournisseur);
    boolean renommer(long id, String nom);
    boolean supprimer(long id);
}

