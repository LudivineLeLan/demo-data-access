package org.sebsy.compta.service;

import java.math.BigDecimal;

public record ArticleDto(
        Long id,
        String ref,
        String designation,
        BigDecimal prix
) {
}

