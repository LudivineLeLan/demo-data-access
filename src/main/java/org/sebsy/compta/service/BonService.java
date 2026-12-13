package org.sebsy.compta.service;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Bon;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.domain.Ligne;
import org.sebsy.compta.dto.BonDto;
import org.sebsy.compta.dto.LigneDto;
import org.sebsy.compta.repo.ArticleRepository;
import org.sebsy.compta.repo.BonRepository;
import org.sebsy.compta.repo.FournisseurRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;

@Service
@Transactional(readOnly = true)
public class BonService {

    private final BonRepository bons;
    private final FournisseurRepository fournisseurs;
    private final ArticleRepository articles;

    public BonService(
            BonRepository bons,
            FournisseurRepository fournisseurs,
            ArticleRepository articles
    ) {
        this.bons = bons;
        this.fournisseurs = fournisseurs;
        this.articles = articles;
    }

    public BonDto trouver(int numero) {
        return bons.findByNumero(numero)
                .map(this::versDto)
                .orElseThrow(() -> new Introuvable("Bon " + numero + " introuvable"));
    }

    private BonDto versDto(Bon bon) {
        return new BonDto(
                bon.getNumero(),
                bon.getDateCommande(),
                bon.getFournisseur().getNom(),
                bon.getStatut().name(),
                bon.getLignes().stream()
                        .map(this::ligneVersDto)
                        .toList(),
                bon.getMontant()
        );
    }

    private LigneDto ligneVersDto(Ligne ligne) {
        return new LigneDto(
                ligne.getArticle().getRef(),
                ligne.getArticle().getDesignation(),
                ligne.getQuantite(),
                ligne.getMontant()
        );
    }

    @Transactional
    public BonDto creer(NouveauBon nouveauBon) {
        Fournisseur fournisseur = fournisseurs.findById(nouveauBon.fournisseurId())
                .orElseThrow(() -> new Introuvable(
                        "Fournisseur " + nouveauBon.fournisseurId() + " introuvable"
                ));

        int numero = bons.dernierNumero() + 1;
        Bon bon = new Bon(numero, java.time.LocalDateTime.now(), fournisseur);
        for (NouvelleLigne nouvelleLigne : nouveauBon.lignes()) {
            Article article = articles.findById(nouvelleLigne.articleId())
                    .orElseThrow(() -> new Introuvable(
                            "Article " + nouvelleLigne.articleId() + " introuvable"
                    ));
            if (!article.getFournisseur().getId().equals(fournisseur.getId())) {
                throw new Conflit(
                        "L'article " + article.getRef()
                                + " n'appartient pas au fournisseur sélectionné"
                );
            }
            bon.ajouterLigne(article, nouvelleLigne.quantite());
        }
        Bon sauvegarde = bons.save(bon);
        return versDto(sauvegarde);    }

    public Page<BonDto> trouverParFournisseur(Long fournisseurId, Pageable pageable) {
        if (!fournisseurs.existsById(fournisseurId)) {
            throw new Introuvable("Fournisseur " + fournisseurId + " introuvable");
        }

        return bons.findByFournisseurId(fournisseurId, pageable)
                .map(this::versDto);
    }
}