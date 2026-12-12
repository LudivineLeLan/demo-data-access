package org.sebsy.compta.dto;

import java.math.BigDecimal;

public record LigneDto(
        String ref,
        String designation,
        int quantite,
        BigDecimal montant
) {
}