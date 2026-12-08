package org.sebsy.compta.domain;

import jakarta.persistence.Embeddable;

@Embeddable

public record LigneId(Long articleId, Long bonId) {

}
