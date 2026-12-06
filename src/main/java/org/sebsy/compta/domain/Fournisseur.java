package org.sebsy.compta.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A supplier, as the JDBC layer of chapter 1 reads and writes it.
 *
 * <p>Two choices look arbitrary today and become requirements in chapter 2: the class is not
 * final and has a protected no-argument constructor (the ORM instantiates it by reflection),
 * and the identifier is a {@code Long} (an unsaved supplier has none, which a {@code long}
 * cannot express).
 */
@Entity
@Table(name = "fournisseur")
public class Fournisseur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 60, unique = true)
    private String nom;
    @Embedded
    @AttributeOverride(
            name = "codePostal",
            column = @Column(name = "code_postal")
    )
    private Adresse adresse;

    @OneToMany(mappedBy = "fournisseur", fetch = FetchType.LAZY)
    private List<Article> articles = new ArrayList<>();

    protected Fournisseur() {
    }

    /** A supplier not yet saved: no identifier. */
    public Fournisseur(String nom, Adresse adresse) {
        this.nom = Objects.requireNonNull(nom, "nom is mandatory");
        this.adresse = Objects.requireNonNull(adresse, "adresse is mandatory");
    }

    /** A supplier read from the database, identifier known. */

    public Fournisseur(Long id, String nom, Adresse adresse) {
        this(nom, adresse);
        this.id = id;
    }

    public void ajouterArticle(Article article) {
        Objects.requireNonNull(article, "article is mandatory");
        articles.add(article);
        article.setFournisseur(this);
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = Objects.requireNonNull(nom);
    }

    public Adresse getAdresse() {
        return adresse;
    }

    public void setAdresse(Adresse adresse) {
        this.adresse = Objects.requireNonNull(adresse);
    }

    public List<Article> getArticles() {
        return List.copyOf(articles);
    }
    /**
     * Identity on {@code nom}: UNIQUE NOT NULL in the table, so a stable business key. The
     * generated id would change the hash code on insertion and lose the object in a HashSet.
     */
    @Override
    public boolean equals(Object other) {
        return other instanceof Fournisseur autre && nom.equals(autre.getNom());
    }

    @Override
    public int hashCode() {
        return nom.hashCode();
    }

    @Override
    public String toString() {
        return "Fournisseur[id=%s, nom=%s, ville=%s]".formatted(id, nom, adresse.ville());
    }
}