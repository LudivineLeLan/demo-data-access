package org.sebsy.compta.dto;

import java.math.BigDecimal;

public record ArticleVue(
        String ref,
        String designation,
        BigDecimal prix,
        String fournisseur
) {
}