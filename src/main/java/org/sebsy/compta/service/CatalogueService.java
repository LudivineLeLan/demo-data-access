package org.sebsy.compta.service;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.repo.ArticleRepository;
import org.sebsy.compta.repo.FournisseurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogueService {

    private final FournisseurRepository fournisseurs;
    private final ArticleRepository articles;

    public CatalogueService(FournisseurRepository fournisseurs, ArticleRepository articles) {
        this.fournisseurs = fournisseurs;
        this.articles = articles;
    }

    public List<ArticleDto> parFournisseur(Long id) {
        if (!fournisseurs.existsById(id)) {
            throw new Introuvable("Fournisseur " + id + " introuvable");
        }
        return articles.findByFournisseurIdOrderByPrixAsc(id).stream()
                .map(this::versDto)
                .toList();
    }

    public List<ArticleDto> tous() {
        return articles.tousAvecFournisseurs().stream()
                .map(this::versDto)
                .toList();
    }

    public ArticleDto trouver(Long id) {
        return articles.findById(id)
                .map(this::versDto)
                .orElseThrow(() -> new Introuvable("Article " + id + " introuvable"));
    }

    public Page<ArticleDto> page(Pageable pageable) {
        return articles.findAll(pageable).map(this::versDto);
    }

    @Transactional
    public ArticleDto creer(NouvelArticle n) {
        Fournisseur fournisseur = fournisseurs.findById(n.fournisseurId())
                .orElseThrow(() -> new Introuvable("Fournisseur " + n.fournisseurId() + " introuvable"));

        if (articles.existsByRef(n.ref())) {
            throw new Conflit("Article " + n.ref() + " existe déjà");
        }

        Article article = new Article(n.ref(), n.prix(), n.designation(), true);
        fournisseur.ajouterArticle(article);
        Article sauvegarde = articles.save(article);
        return versDto(sauvegarde);
    }

    private ArticleDto versDto(Article article) {
        return new ArticleDto(
                article.getId(),
                article.getRef(),
                article.getDesignation(),
                article.getPrix()
        );
    }
}