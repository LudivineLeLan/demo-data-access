package org.sebsy.compta.repo;

import org.sebsy.compta.domain.Bon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BonRepository extends JpaRepository<Bon, Long> {
    Optional<Bon> findByNumero(int numero);
}