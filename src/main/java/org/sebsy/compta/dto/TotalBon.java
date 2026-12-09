package org.sebsy.compta.dto;

import java.math.BigDecimal;

public record TotalBon(
        int numero,
        String fournisseur,
        long nbLignes,
        BigDecimal montant
) {
}