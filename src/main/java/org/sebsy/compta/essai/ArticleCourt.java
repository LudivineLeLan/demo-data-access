package org.sebsy.compta.essai;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

    @Entity(name = "article_court")
    @Table(name = "article")
    public class ArticleCourt {
        @Id
        Integer id;
        String ref;
    }

