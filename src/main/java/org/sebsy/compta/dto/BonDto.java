package org.sebsy.compta.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BonDto(
        int numero,
        LocalDateTime date,
        String fournisseur,
        String statut,
        List<LigneDto> lignes,
        BigDecimal totalHt
) {
}