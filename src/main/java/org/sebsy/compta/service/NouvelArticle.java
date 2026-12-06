package org.sebsy.compta.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record NouvelArticle(
        @NotBlank @Size(max = 13) String ref,
        @NotBlank String designation,
        @NotNull @PositiveOrZero BigDecimal prix,
        @NotNull Long fournisseurId
) {
}

