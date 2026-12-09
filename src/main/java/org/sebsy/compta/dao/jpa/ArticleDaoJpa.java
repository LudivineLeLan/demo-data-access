package org.sebsy.compta.dao.jpa;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.sebsy.compta.dao.ArticleDao;
import org.sebsy.compta.dao.PersistenceFailure;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;
import org.sebsy.compta.dto.ArticleVue;
import org.sebsy.compta.dto.TotalBon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ArticleDaoJpa implements ArticleDao {

    private final SessionFactory factory;

    public ArticleDaoJpa() {
        this(Jpa.factory());
    }

    public ArticleDaoJpa(EntityManagerFactory emf) {
        this.factory = emf.unwrap(SessionFactory.class);
    }

    @Override
    public Optional<Article> parId(long id) {
        return entoure(() -> factory.callInTransaction(session ->
                Optional.ofNullable(session.find(Article.class, id))
        ));
    }

    @Override
    public Optional<Article> parRef(String ref) {
        return entoure(() -> factory.callInTransaction(session ->
                session.createQuery("select a from Article a where a.ref = :ref", Article.class)
                        .setParameter("ref", ref)
                        .getResultStream().findFirst()
        ));
    }

    @Override
    public List<Article> parFournisseur(long idFournisseur) {
        return entoure(() -> factory.callInTransaction(session ->
                session.createQuery(
                                "select a from Article a where a.fournisseur.id = :id", Article.class)
                        .setParameter("id", idFournisseur)
                        .getResultList()
        ));
    }

    @Override
    public List<Article> plusCherQue(BigDecimal seuil) {
        return entoure(() -> factory.callInTransaction(session ->
                session.createQuery(
                                "select a from Article a where a.prix > :seuil order by a.prix desc",
                                Article.class)
                        .setParameter("seuil", seuil)
                        .getResultList()
        ));
    }

    @Override
    public Article creer(Article article, long idFournisseur) {
        return entoure(() -> factory.callInTransaction(session -> {
            Fournisseur fournisseur =
                    session.getReference(Fournisseur.class, idFournisseur);

            fournisseur.ajouterArticle(article);

            session.persist(article);

            return article;
        }));
    }

    @Override
    public int remiser(String motifDesignation, BigDecimal facteur) {
        return entoure(() -> factory.callInTransaction(session ->
                session.createQuery(
                                "update Article a set a.prix = a.prix * :facteur "
                                        + "where a.designation like :motif")
                        .setParameter("facteur", facteur)
                        .setParameter("motif", motifDesignation)
                        .executeUpdate()
        ));
    }

    @Override
    public Optional<BigDecimal> prixMoyen() {
        return entoure(() -> factory.callInTransaction(session ->
                Optional.ofNullable(
                        session.createQuery("select avg(a.prix) from Article a", BigDecimal.class)
                                .getSingleResult())
        ));
    }

    @Override
    public List<ArticleVue> catalogue(int page, int taille) {
        return entoure(() -> factory.callInTransaction(session ->
                session.createQuery(
                                """
                                select new org.sebsy.compta.dto.ArticleVue(
                                    a.ref,
                                    a.designation,
                                    a.prix,
                                    a.fournisseur.nom
                                )
                                from Article a
                                where a.actif = true
                                order by a.ref
                                """,
                                ArticleVue.class
                        )
                        .setFirstResult(page * taille)
                        .setMaxResults(taille)
                        .getResultList()
        ));
    }

    @Override
    public List<TotalBon> tableauDeBord() {
        return entoure(() -> factory.callInTransaction(session ->
                session.createQuery(
                        """
                        select new org.sebsy.compta.dto.TotalBon(
                            b.numero,
                            b.fournisseur.nom,
                            count(l),
                            sum(l.quantite * l.article.prix)
                        )
                        from Bon b
                        join b.lignes l
                        group by b.id, b.numero, b.fournisseur.nom
                        order by sum(l.quantite * l.article.prix) desc
                        """,
                        TotalBon.class
                ).getResultList()
        ));
    }

    private static <T> T entoure(java.util.concurrent.Callable<T> operation) {
        try {
            return operation.call();
        } catch (Exception e) {
            throw new PersistenceFailure("Échec JPA", e);
        }
    }
}