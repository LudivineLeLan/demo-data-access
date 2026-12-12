package org.sebsy.compta.service;

import org.sebsy.compta.domain.Bon;
import org.sebsy.compta.domain.Ligne;
import org.sebsy.compta.dto.BonDto;
import org.sebsy.compta.dto.LigneDto;
import org.sebsy.compta.repo.BonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BonService {

    private final BonRepository bons;

    public BonService(BonRepository bons) {
        this.bons = bons;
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


}