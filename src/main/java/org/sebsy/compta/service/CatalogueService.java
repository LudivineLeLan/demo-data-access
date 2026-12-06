package org.sebsy.compta.service;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.repo.ArticleRepository;
import org.sebsy.compta.repo.FournisseurRepository;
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

    private ArticleDto versDto(Article article) {
        return new ArticleDto(
                article.getId(),
                article.getRef(),
                article.getDesignation(),
                article.getPrix()
        );
    }
}
