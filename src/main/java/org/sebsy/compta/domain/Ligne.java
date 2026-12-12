package org.sebsy.compta.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "compo")
public class Ligne {

    @EmbeddedId
    private LigneId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("articleId")
    @JoinColumn(name = "id_art")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("bonId")
    @JoinColumn(name = "id_bon")
    private Bon bon;

    @Column(name = "qte")
    private int quantite;

    protected Ligne() {
    }
    public BigDecimal getMontant() {
        return article.getPrix().multiply(BigDecimal.valueOf(quantite));
    }

    public void setQuantite(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être strictement positive : " + quantite);
        }
        this.quantite = quantite;
    }

    public int getQuantite() {
        return quantite;
    }
    public Article getArticle() {
        return article;
    }

    public Bon getBon() {
        return bon;
    }

    public void setBon(Bon bon) {
        this.bon = bon;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ligne other)) return false;
        return Objects.equals(article, other.getArticle())
                && Objects.equals(bon, other.getBon());
    }

    @Override
    public int hashCode() {
        return Objects.hash(article, bon);
    }

    Ligne(Article article, Bon bon, int quantite) {
        this.article = Objects.requireNonNull(article, "article est obligatoire");
        this.bon = Objects.requireNonNull(bon, "bon est obligatoire");
        setQuantite(quantite);
    }
}

