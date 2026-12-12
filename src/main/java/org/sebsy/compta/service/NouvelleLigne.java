
package org.sebsy.compta.service;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NouvelleLigne(
        @NotNull Long articleId,
        @NotNull @Positive Integer quantite
) {
}
