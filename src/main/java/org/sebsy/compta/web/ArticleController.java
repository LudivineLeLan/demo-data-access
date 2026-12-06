package org.sebsy.compta.web;

import jakarta.validation.Valid;
import org.sebsy.compta.service.ArticleDto;
import org.sebsy.compta.service.CatalogueService;
import org.sebsy.compta.service.NouvelArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ArticleController {

    private final CatalogueService catalogue;

    public ArticleController(CatalogueService catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping("/fournisseurs/{id}/articles")
    public List<ArticleDto> articlesDuFournisseur(@PathVariable Long id) {
        return catalogue.parFournisseur(id);
    }

    @GetMapping("/articles/{id}")
    public ArticleDto trouver(@PathVariable Long id) {
        return catalogue.trouver(id);
    }

    @GetMapping("/articles")
    public Page<ArticleDto> page(Pageable pageable) {
        return catalogue.page(pageable);
    }

    @PostMapping("/articles")
    public ResponseEntity<ArticleDto> creer(@Valid @RequestBody NouvelArticle nouvelArticle) {
        ArticleDto cree = catalogue.creer(nouvelArticle);
        URI location = URI.create("/api/articles/" + cree.id());
        return ResponseEntity.created(location).body(cree);
    }
}

