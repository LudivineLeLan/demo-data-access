package org.sebsy.compta.repo;

import org.sebsy.compta.domain.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {
}

