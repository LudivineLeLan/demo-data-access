package org.sebsy.compta.repo;

import org.sebsy.compta.domain.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findByFournisseurIdOrderByPrixAsc(Long fournisseurId);

    Optional<Article> findByRef(String ref);

    boolean existsByRef(String ref);

    List<Article> findAllByOrderByRefAsc();

    @Query("select distinct a from Article a join fetch a.fournisseur order by a.ref asc")
    List<Article> tousAvecFournisseurs();
}
