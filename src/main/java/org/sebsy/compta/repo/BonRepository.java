
package org.sebsy.compta.repo;

import org.sebsy.compta.domain.Bon;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface BonRepository extends JpaRepository<Bon, Long> {

    Optional<Bon> findByNumero(int numero);

    @Query("select coalesce(max(b.numero), 0) from Bon b")
    int dernierNumero();

    Page<Bon> findByFournisseurId(Long fournisseurId, Pageable pageable);
}
