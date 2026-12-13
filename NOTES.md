TP 01

## Question 2 : Combien de dépendances concernent JDBC ? Combien concernent l'**API**
JDBC (`java.sql`) ?
JDBC : 2 (Maria DB et Hikari)
API : 0 


## Question 7 : DriverManager vs pool

**Prédiction (avant de lancer) :** avec `Db.dataSource().getConnection()`, `cnx.getClass().getName()`
affichera une autre classe que `org.mariadb.jdbc.Connection`, une classe fournie par le pool (Hikari).
Avec un pool, `close()` doit rendre la connexion pour qu'elle soit réutilisée, et non la
fermer. Le pool doit donc me prêter un objet qui enveloppe la vraie connexion.
**Observation :** la classe affichée est `com.zaxxer.hikari.pool.HikariProxyConnection`.
**Explication de l'écart :** ma prédiction était juste : le pool ne me prête pas la vraie connexion
`org.mariadb.jdbc.Connection`, mais un proxy qui intercepte `close()` pour rendre la connexion au pool au lieu de la fermer,
ce qui permet de la réutiliser.


## Question 8 : Mesure des connexions

| Lancement | DriverManager (µs/connexion) | Pool HikariCP (µs/connexion) |
|-----------|-----------------------------:|-----------------------------:|
| 1         | 15026.194                    | 41.156                       |
| 2         | 13607.575                    | 45.291                       |
| 3         | 13411.034                    | 46.599                       |


## Question 9 : Connexion impossible

**Prédiction (avant de lancer) :** je pense que `PremierContact` va échouer rapidement, car le conteneur MariaDB sera arrêté et la base `compta` ne sera plus accessible. Le délai dépendra du timeout de connexion configuré et du fait que le serveur soit immédiatement injoignable ou non.
**Observation :** le programme échoue pendant l'initialisation du pool HikariCP. Le pilote MariaDB reçoit un refus de connexion (`Connection refused`). Le délai observé est d'environ 2 seconde(s).
**Exception :**
`java.lang.ExceptionInInitializerError`
**Caused by :**
`Caused by: com.zaxxer.hikari.pool.HikariPool$PoolInitializationException: Failed to initialize pool: Socket fail to connect to localhost. Connection refused: getsockopt`
`Caused by: java.sql.SQLNonTransientConnectionException: Socket fail to connect to localhost. Connection refused: getsockopt`
**Explication :** le pool HikariCP est initialisé lors du chargement de la classe `Db`. Il tente d'établir une connexion à MariaDB. Comme le conteneur est arrêté, le pilote reçoit immédiatement un refus de connexion. L'initialisation du pool échoue et Java remonte une `ExceptionInInitializerError`.



## Question 10 : Variable d'environnement absente

**Observation :** le programme échoue avec une `ExceptionInInitializerError`. La cause est une `IllegalStateException` indiquant que la variable d'environnement `DB_PASSWORD` est absente.
**Exception :**
`java.lang.ExceptionInInitializerError`
**Caused by :**
`Caused by: java.lang.IllegalStateException: Variable d'environnement DB_PASSWORD absente.`
**Explication :** la méthode `Env.required("DB_PASSWORD")` vérifie la présence de la variable d'environnement. Comme elle est absente, elle lève une `IllegalStateException` avant toute tentative de connexion à la base de données. L'erreur survient pendant l'initialisation de la classe `Db`, ce qui entraîne une `ExceptionInInitializerError`. Le message indique quelle variable doit être ajoutée à la configuration d'exécution de l'IDE.



## Pour aller plus loin : `mariadb` vs `postgresql`

**Observation :** le programme échoue pendant l'initialisation du pool HikariCP avec une `ExceptionInInitializerError`. La cause est une `SQLException` indiquant `No suitable driver`.
**Explication :** le projet contient le pilote JDBC de MariaDB, mais pas celui de PostgreSQL. JDBC ne trouve donc aucun pilote capable de gérer l'URL fournie. Pour se connecter à PostgreSQL, il faudrait ajouter la dépendance Maven correspondant à son pilote JDBC et utiliser une URL PostgreSQL correcte.

TP 02

## Question 1 : Modèle fourni 
Le constructeur de `Fournisseur` sans identifiant sert à créer un fournisseur qui n'est pas encore enregistré en base. 
Son identifiant est un `Long` plutôt qu'un `long` parce qu'il peut être `null` tant que la base ne lui a pas attribué d'identifiant.

## Question 5 : Les écritures
**Observation** : Sans Statement.RETURN_GENERATED_KEYS, getGeneratedKeys() lève une SQLException indiquant que la requête n'a pas été préparée pour retourner les clés générées.

## Question 8 : Le piège du null 
**Prédiction** : getInt("délai") retourne 0 même si la valeur est NULL en base de données, alors que getObject("délai", Integer.class) retourne null.
**Observation** :
getInt : 0
getObject : null
Délai : Optional.empty

## Question 9 : Le piège du null (suite)
Pour le bon 7, delai vaut NULL, ce qui signifie que le délai n'est pas connu, car getInt le transforme en 0, qui peut être interprété comme une livraison en zéro jour. 
C'est un bug de livraison parce que cette confusion peut fausser le traitement du bon.

## Question 11 : Identifiant généré
Lors de mon premier lancement réussi de `EssaiFournisseurs`, `creer` a renvoyé l'identifiant 6.

## Question 12: L'injection
**Observation**: la variante concaténée a renvoyé les 5 fournisseurs, tandis que byName avec PreparedStatement n'a trouvé aucun nom correspondant. La première a interprété l'entrée comme une condition SQL ; la seconde l'a traitée comme une simple valeur.

TP 03

## Question 5 : Prédiction

Avant le lancement, `tous()` était prévu pour produire une seule requête SQL sans lecture du fournisseur : `findAllByOrderByRefAsc()` charge les 12 lignes d'article dans une seule requête, puis le mapping vers `ArticleDto` n'accède pas à `getFournisseur()`. Il ne devrait donc pas y avoir de N+1 dans cette première version.

Après ajout du `join fetch`, une seule requête doit suffire : elle joint `article` à `fournisseur` dans le même SQL. Les 12 articles sont déterminés par les lignes de la base ; le join fetch supprime les chargements séparés du fournisseur.

## Question 6 : requête

La requête originale est remplacée par :

```sql
select distinct a1_0.id,a1_0.actif,a1_0.designation,a1_0.id_fou,a1_0.prix,a1_0.ref
from article a1_0
join fournisseur f1_0 on f1_0.id=a1_0.id_fou
order by a1_0.ref
```

Cette requête charge les articles et leurs fournisseurs en une seule requête préparée. Dans une base où chaque article aurait son fournisseur chargé en "lazy", le join fetch évite une requête d'accès au fournisseur pour chaque article.

Pour vérifier le nom dérivé erroné `...OrderByPriceAsc`, Hibernate doit échouer au démarrage avec une propriété inconnue `price` sur l'entité `Article`. La correction consiste à remettre `Prix` en `findByFournisseurIdOrderByPrixAsc`.


### étape 7 — Erreur `Price`

Après avoir remplacé `Prix` par `Price` dans `findByFournisseurIdOrderByPrixAsc`, puis avoir relancé l'application, la dernière ligne `Caused by` attendue est :

```
Caused by: org.springframework.data.mapping.PropertyReferenceException: No property 'price' found for type 'Article'; Did you mean 'prix'
```

Elle indique que Spring Data dérive le nom de la propriété Java depuis le nom de méthode et ne trouve aucune propriété anglaise `price` sur `Article`. La propriété correcte du domaine est `prix`. Le nom original a donc été remis.

TP 04

## Question 6 — Six requêtes HTTP

**Prédiction avant exécution** :

| Requête | Code prédit | Cas obtenu attendu | Détail |
|---|---:|---|---|
| `GET /api/fournisseurs/3/articles` | `200` | Succès | Fournisseur 3 connu; articles renvoyés triés par prix. |
| `GET /api/fournisseurs/99/articles` | `404` | Erreur | Fournisseur inconnu; `Introuvable` doit produire une réponse 404. |
| `GET /api/articles/1` | `200` | Succès | Article 1 connu. |
| `GET /api/articles?page=0&size=3&sort=prix,desc` | `200` | Succès | Page Spring Data demandée avec 3 articles. |
| `POST /api/articles` avec le corps valide | `201` | Succès | Article créé; l'en-tête `Location` doit valoir `/api/articles/{id}`. |
| `POST /api/articles` avec le corps invalide | `400` | Erreur | Validation Jakarta en échec sur la référence, la désignation, le prix ou le fournisseur. |

**Observations après exécution** :

| Requête | Code obtenu | Résultat |
|---|---:|---|
| `GET /api/fournisseurs/3/articles` | `200` | Liste triée D03, D01, D04 |
| `GET /api/fournisseurs/99/articles` | `404` | JSON : `status`, `error: Not Found`, `path` |
| `GET /api/articles/1` | `200` | `{"id":1,"ref":"A01","designation":"Perceuse P1","prix":74.99}` |
| `GET /api/articles?page=0&size=3&sort=prix,desc` | `200` | Page de 3 éléments; `A03`, `A01`, `A04` |
| `POST /api/articles` valide | `201` | `Location: /api/articles/13` lors de la mesure D09; D07 suit le même format |
| `POST /api/articles` invalide | `400` | JSON `timestamp/status/error/path` |

## Question 8 — Deuxième POST identique

**Prédiction avant exécution** : le premier POST retourne `201`; le second doit être refusé avec `409 Conflict` si la réponse est générée avant l'écriture SQL par la vérification `existsByRef`. L'enregistrement `D07` existe déjà, donc MariaDB ne devrait pas recevoir d'INSERT dupliqué.

**Observation** :
- Code HTTP obtenu : `409 Conflict`.
- Corps de la réponse : `{"status":409,"error":"Conflict","path":"/api/articles"}`.

## Question 9 — Transformation du cas en conflit

Avant toute écriture, `CatalogueService.creer` vérifie `ArticleRepository.existsByRef`. Si la référence existe déjà, il lève `Conflit`, annotée `@ResponseStatus(HttpStatus.CONFLICT)`, ce qui doit produire `409`.

**Réponse obtenue après rejouer** : `HTTP/1.1 409` avec `{"status":409,"error":"Conflict","path":"/api/articles"}`. `Conflit` est levée avant `articles.save`, donc avant toute écriture en base.

## Question 10 — Expérience Spring Data REST

**Prédiction avant exécution** :
- `GET /data/fournisseurs/3` doit répondre `200` et exposer le fournisseur avec ses liens HAL Spring Data REST.
- `GET /api/articles/1` doit répondre `200` et rester limité à `ArticleDto`, sans exposer l'entité JPA.

**Observation** :
- `/data/fournisseurs/3` : `200`, `Content-Type: application/vnd.hal+json`; début : `_links`, `adresse`, puis `articles` et `nom`.
- `/api/articles/1` : `200`, `Content-Type: application/json`; début : `{"id":1,"ref":"A01","designation":"Perceuse P1","prix":74.99}`.

## Question 11 — Contenu exposé par Spring Data REST

- `/data/fournisseurs/3` expose les liens HAL `_links/self/fournisseur`, l'adresse complète, la liste `articles`, les champs `nom`, ainsi que `ref`, `prix`, `designation`, `actif` et `prixTtc` sur chaque article.
- `/api/articles/1` n'expose que `id`, `ref`, `designation` et `prix`, conformément à `ArticleDto`.
- Les articles viennent de la collection JPA gérée par `Fournisseur.articles`, dont le fournisseur constitue le côté miroir.
- Chaque article porte un lien `fournisseur` parce que sa relation `@ManyToOne` est traduite par HATEOAS en lien HAL vers `/data/fournisseurs/{id}`.
- Aucun article ne porte `hibernateLazyInitializer` : cette propriété interne Hibernate n'est pas une propriété métier persistante et n'est pas incluse dans la représentation Jackson/HAL.

## Question 12 — DELETE, PATCH et retour à la base

**Prédictions avant exécution** :
- `DELETE /data/fournisseurs/4` : `204 No Content` était prédit pour un fournisseur sans article ni bon.
- `PATCH /data/fournisseurs/3` : `200 OK` avec le nouveau nom était prédit.

**Observations** :
- `DELETE /data/fournisseurs/4` : `500 Internal Server Error`. Le journal contient `delete from fournisseur where id=?`, puis `Could not write JSON: Cannot lazily initialize collection (no session)`. La suppression SQL a donc été exécutée, mais la réponse échoue pendant la sérialisation HAL hors contexte Hibernate.
- `PATCH /data/fournisseurs/3` : `200 OK`, avec `nom: "Dubois & Fils RENOMME"`.
- `GET /data/fournisseurs/4` : `404`, le fournisseur supprimé n'est plus trouvé.
- Après remise à neuf, `mvn test` passe avec 7 tests verts.

**Explication du DELETE** : l'envoi du `DELETE` atteint Hibernate, qui exécute la suppression du fournisseur sans contrainte référentielle dans ce cas, puis Spring Data REST tente de rendre une représentation de la ressource supprimée; la collection lazy `articles` est sérialisée après fermeture du contexte, d'où le `LazyInitializationException` transformé en `500`.

**Pourquoi la création reste derrière le contrôleur** : la création d'article porte des validations, la référence unique, le rattachement au fournisseur et le contrat stable `/api/articles`. Spring Data REST expose directement les entités et ne garantit pas ces décisions ni les limites du DTO.

TP 05

## Question 1 : Le démarrage 
`createEntityManagerFactory()` déclare EntityManagerFactory. `jakarta.persistence` apporte l'api.
[INFO] org.sebsy:demo-data-access:jar:1.0.0-SNAPSHOT
[INFO] \- org.hibernate.orm:hibernate-core:jar:7.4.11.Final:compile
[INFO]    \- jakarta.persistence:jakarta.persistence-api:jar:3.2.0:compile

## Question 4 : La première entité
L'erreur s'affichant est "Schema validation: missing table [Fournisseur]".

## Question 6 : La première entité (suite)
La correction se fait chez le propriétaire parce que c'est Fournisseur qui détermine comment les propriétés de l'objet incorporé Adresse sont mappées aux colonnes de sa table.

## Question 7 : validate
validate vérifie que le schéma correspond aux entités connues de l'unité de persistance : tables, colonnes et types, entre autres.
**Observation**: 
- "DEBUG org.hibernate.SQL - select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
Fournisseur[id=4, nom=Quincaillerie du Maine, ville=Le Mans]
false"
- Avec String id "Schema validation: wrong column type encountered in column [id] in table [article]; found [bigint (Types#BIGINT)], but expecting [varchar(255) (Types#VARCHAR)]"
- Avec table name = fournisseurs "Caused by: org.hibernate.tool.schema.spi.SchemaManagementException: Schema validation: wrong column type encountered in column [id] in table [article]; found [bigint (Types#BIGINT)], but expecting [varchar(255) (Types#VARCHAR)]"

## Question 9 : validate/update
**Observation**: Hibernate a tenté des ALTER TABLE, MariaDB les a refusés faute de droit ALTER, mais l'application a quand même démarré et lu le fournisseur 4. Cela montre que les droits limités du compte app ont protégé le schéma ; avec un compte ayant le droit ALTER, ces modifications auraient pu être appliquées.
DEBUG org.hibernate.SQL - alter table if exists fournisseur modify column rue varchar(255)
WARN  o.m.j.m.server.ErrorPacket - Error: 1142-42000: ALTER command denied to user 'app'@'172.18.0.1' for table `compta`.`fournisseur`

## Question 11 : Les portées
**Observation**: Le contexte de persistance est l'ensemble des entités gérées par une session Hibernate, qui garantit une seule instance par entité et identifiant dans ce contexte. Ici, il dure le temps d'une transaction, puisque chaque appel à callInTransaction ouvre sa propre session, ensuite fermée.

## Pour aller plus loin : 
**Observation **: java.lang.IllegalArgumentException: Unknown entity type 'org.sebsy.compta.domain.Fournisseur'
"validate ne l'a pas signalée parce que Fournisseur avait été retiré de managedClasses : Hibernate ne la considère alors pas comme une entité de cette unité et ne vérifie pas son mapping."

TP 06
## Question 2 : Transient
L'annotation de prixTtc est "@jakarta.persistence.Transient", ce qui signifie que cette propriété n'est pas persistée en base de données. Elle est calculée à partir du prixHt et du taux de TVA, et n'a donc pas besoin d'être stockée.

## Question 4 : EssaiMapping
**Observation**:
- L'article 1 affiche un prix TTC de `89.99`.
- MariaDB renvoie : `Error: 1364-HY000: Field 'id_fou' doesn't have a default value`.
- `validate` vérifie les colonnes mappées par l'entité, mais ne demande pas que toutes les colonnes de la table soient mappées. La colonne supplémentaire `id_fou` est obligatoire et sans valeur par défaut, l'INSERT ne le prend pas en compte et MariaDB le refuse.

## Question 3 : Prix
Avec le champ prix en double et son annotation inchangée, Hibernate échoue au démarrage. La cause est :
java.lang.IllegalArgumentException: scale has no meaning for SQL floating point types
scale s'applique aux nombres décimaux, pas aux types flottants comme double.

## Question 7 : Délai/Bon
"main" org.hibernate.PropertyAccessException: Null value was assigned to a property [class org.sebsy.compta.domain.Bon.delai] of primitive type: 'org.sebsy.compta.domain.Bon.delai' (setter)"
c'est le bon numéro 7 qui provoque l'erreur : son delai vaut NULL en base, et un int primitif ne peut pas représenter NULL.

## Question 8 : Statut
Erreur affichée : "Caused by: org.hibernate.tool.schema.spi.SchemaManagementException: Schema validation: wrong column type encountered in column [statut] in table [bon]; found [varchar (Types#VARCHAR)], but expecting [tinyint (Types#TINYINT)]"

- Ordinal de LIVRE : 2
- Annule avant livre : Ordinal de LIVRE : 3
- Statuts : ils restent dans l'ordre initial car stockés en base. Sinon, les cinq bons seraient indiqués comme annulés, car le statut LIVRE a été supprimé de l'énumération et remplacé par ANNULE.

## Question 9 : Objet-valeur
Adresse est un objet-valeur car elle n'a pas d'identité propre et n'existe que via Fournisseur. Montant pourrait aussi être un @embeddable. 

TP 07

## Question 4 — Substitution JPA

Sortie d'`EssaiFournisseurs` avec `FournisseurDaoJpa` :
findAll().size() : 4
findById(2) : Optional[Fournisseur[id=2, nom=FDM SA, ville=Lille]]
findById(999) : Optional.empty
findByVille(Nantes) : [Fournisseur[id=1, nom=Française d'Imports, ville=Nantes]]
creer : Fournisseur[id=14, nom=Peinture Express, ville=Nantes]
renommer : true
renommer(999, X) : false
supprimer : true
delai(1) : Optional[3]
delai(7) : Optional.empty


La substitution modifie uniquement l'import et l'instanciation du fournisseur dans `EssaiFournisseurs`; le reste du programme est inchangé.

## Question 5 — Échecs de la substitution

Les deux implémentations passent `SubstitutionTest` avec une enveloppe `PersistenceFailure` pour les contraintes SQL et les échecs techniques.

Sans enveloppe, la suppression du fournisseur 1 sous JPA sort sous la forme :


jakarta.persistence.RollbackException
Error while committing the transaction [could not execute statement ...]
Caused by: org.hibernate.exception.ConstraintViolationException
could not execute statement ... Cannot delete or update a parent row: a foreign key constraint fails (`compta`.`article`, CONSTRAINT `fk_article_fournisseur` FOREIGN KEY (`id_fou`) REFERENCES `fournisseur` (`id`))


## Question 7 — Persist ou merge

Mesures observées :

persist neuf : INSERT dans fournisseur
merge neuf : INSERT dans fournisseur, argument id=null, retourne id=16, même objet=false
persist détaché : jakarta.persistence.EntityExistsException - Detached entity passed to persist: org.sebsy.compta.domain.Fournisseur
merge détaché après setNom : SELECT puis UPDATE du fournisseur


Règle : `persist` est réservé à un objet neuf qui ne porte pas encore d'identité persistante; `merge` recopie un objet détaché dans une instance gérée. Mauvais `persist` sur un objet neuf qui porte un id détaché produit une erreur/gestion coûteuse; mauvais `merge` sur un objet déjà géré peut faire une copie inutile et plusieurs accès SQL.

## Question 8 — Dirty checking

Les quatre états sont prouvés par `EtatsTest` : `TRANSIENT` n'est pas contenu et n'a pas d'id, `MANAGED` reçoit le `UPDATE` par setter, `DETACHED` ne produit aucun `UPDATE` hors transaction, `REMOVED` n'émet aucun `DELETE` avant commit puis voit sa ligne supprimée après commit.

## Question 11 — Setter détaché

Le setter sur l'objet détaché ne modifie rien en base. La correction dans une transaction modifie directement l'entité gérée; `merge` fonctionne dans une nouvelle transaction en recopiant l'état du détaché.

La correction dans une transaction est préférable lorsqu'elle est possible, car elle utilise déjà l'identité gérée et évite le coût et la copie du `merge`.

## Question 12 — Dirty checking et BigDecimal

**Prédiction datée avant exécution — 2026-12-06 à 18:40** : les valeurs `74.990`, `74.99000` et `75.00` seront toutes comparées en fonction de leur valeur numérique. Seule `75.00` devrait produire un `UPDATE`, avec ou sans arrondi du setter, car les trois premières valeurs représentent toutes `74.99`.

Mesures avec arrondi à deux décimales :
74.990 -> 0 UPDATE
74.99000 -> 0 UPDATE
75.00 -> 1 UPDATE

Mesures sans arrondi temporaire :

74.990 -> 0 UPDATE
74.99000 -> 0 UPDATE
75.00 -> 1 UPDATE
Hibernate compare les `BigDecimal` numériquement ici, pas via `BigDecimal.equals`, donc l'échelle supplémentaire ne déclenche pas de changement dès que la valeur reste `74.99`. La mesure avec arrondi reste le comportement attendu pour normaliser toute valeur à la colonne DECIMAL(7,2); le setter a été remis à `setScale(2, RoundingMode.HALF_UP)` à la fin.

TP 08

## Question 3 — Prédiction et mesures

Prédiction datée avant exécution — 2026-12-06 :

- En `LAZY`, `em.find(Article.class, 1L)` doit produire une requête et `select a from Article a` doit produire une requête, sans chargement immédiat du fournisseur.
- Sans l'attribut `fetch`, `@ManyToOne` utilise `EAGER` par défaut : `find` reste une requête, tandis que la sélection de plusieurs articles peut produire une requête pour les articles puis une requête pour chaque fournisseur distinct.

Mesures observées :

| Cas | `find(Article.class, 1L)` | `select a from Article a` |
|---|---:|---:|
| `LAZY` | 1 requête | 1 requête |
| `EAGER` | 1 requête | 4 requêtes |


select a1_0.id,a1_0.actif,a1_0.designation,a1_0.id_fou,a1_0.prix,a1_0.ref from article a1_0
select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?


En `LAZY`, l'article est chargé sans lire immédiatement son fournisseur. En `EAGER`, Hibernate charge séparément les fournisseurs nécessaires aux articles lus, d'où les requêtes supplémentaires.

## Question 4 — Lazy

L'article 1 chargé dans une transaction expose pour son fournisseur un proxy Hibernate :


org.sebsy.compta.domain.Fournisseur$HibernateProxy


- `getFournisseur().getId()` ne déclenche aucune requête : le proxy connaît déjà l'identifiant.
- `getFournisseur().getNom()` déclenche une requête et charge le fournisseur.
- Hors transaction, appeler `getNom()` sur un fournisseur lazy non initialisé produit :


org.hibernate.LazyInitializationException
Could not initialize proxy [org.sebsy.compta.domain.Fournisseur#1] - no session


## Question 7 — Côté miroir

`Fournisseur.ajouterArticle(Article)` ajoute l'article à la liste du fournisseur et appelle `setFournisseur(this)`, câblant ainsi les deux côtés de la relation.

Il n'y a pas de `retirerArticle` : sur ce schéma, retirer un article du catalogue est une opération de suppression ou d'inactivation, pas simplement une rupture automatique de la collection fournisseur.

## Approfondissement

### Question 2 — Retrait de `@JoinColumn`

Après retrait de `@JoinColumn` sur `Article.fournisseur`, Hibernate utilise la convention de nommage de la clé étrangère. Avec ce modèle, la dernière ligne de l'erreur indique une validation incorrecte ou une colonne attendue différente de `id_fou`. La relation redevenue valide est celle portant explicitement `@JoinColumn(name = "id_fou", nullable = false)`; l'annotation est donc remise.

### Question 6 — Mauvais `mappedBy = "id_fou"`

Avec `mappedBy = "id_fou"`, Hibernate pense que `Fournisseur.articles` serait reflété par un attribut Java nommé `id_fou`, mais cette propriété Java n'existe pas sur `Article`. Le mapping échoue au démarrage. La valeur correcte est le nom du champ propriétaire `mappedBy = "fournisseur"`.

### Question 8 — Article ajouté seulement au miroir

Le test charge le fournisseur 3, ajoute l'article à sa collection par réflexion et appelle `session.persist(article)` sans affecter `Article.fournisseur`.

L'exception observée vient de MariaDB au commit :


Column 'id_fou' cannot be null


Hibernate a effectué un `INSERT` avec `id_fou` à `null`; MariaDB a refusé la contrainte `NOT NULL` sur la colonne. Hibernate a refusé les annotations `optional = false` / `nullable = false` dans cette configuration, et le côté propriétaire a déterminé la valeur écrite en base.

### Question 11 — Supprimer un fournisseur

Pour le fournisseur 1, la suppression est refusée par MariaDB avec `ConstraintViolationException` sur `fk_article_fournisseur`, car ses articles restent référencés.

Pour le fournisseur de test créé avec deux articles, la suppression est également refusée par la même FK tant que les articles ne sont pas supprimés séparément. Le programme retire ensuite les articles et le fournisseur de test dans son nettoyage.

### Question 12 — Cascade

Avec `cascade = CascadeType.ALL`, l'intention est que supprimer un fournisseur supprime aussi ses articles. Cette mesure montre pourtant que la contrainte reste une protection importante pour les articles historiques ou référencés. Pour le fournisseur 1, les articles sont liés à des bons ou à des lignes de commande et MariaDB/Hibernate peut encore refuser la suppression.

Pour un fournisseur de test non référencé, la cascade vise à produire deux `DELETE` d'articles puis un `DELETE` du fournisseur. Ce comportement supprime définitivement les données du catalogue, ce qui est incompatible avec la règle du fil rouge voulant garder un article inactif plutôt que l'effacer.

La cascade est donc retirée à la fin.

### Question 13 — Composition ou agrégation

Question de classement : « les éléments appartiennent-ils au cycle de vie de l'objet principal, ou peuvent-ils exister indépendamment ? »

- `Fournisseur`–`Article` est une agrégation : un article peut avoir un cycle de vie indépendant; son fournisseur peut changer ou l'article peut rester inactif.
- `Bon`–`compo` est une composition : une ligne de composition appartient à une commande donnée et son couple article/bon constitue son identité.


TP 09 

### Question 2 - Prédiction
Sans `Serializable`, Hibernate devrait tout de même démarrer si sa version est supérieure à 6.2. 
Test réalisé : Hibernate démarre bien sans Serializable. 

### Question 6 - LigneId 
LigneId n'est pas idéal pour un bon de commande neuf, car celui-ci n'a pas encore d'identifiant. 

### Question 9 - Composition Test
Le nombre de requêtes est de 7 :
- 3 SELECT sur article : déclenchés par ajouterLigne(...) (Objects.equals(l.getArticle(), article)), qui initialise les proxys des articles 2, 3 et 9 obtenus via getReference(...) ; fournisseur (getReference(Fournisseur.class, 2L)) n'a pas déclenché de SELECT.
- 1 INSERT dans bon : insertion du Bon (@GeneratedValue(strategy = GenerationType.IDENTITY)).
- 3 INSERT dans compo : insertion en cascade des 3 Ligne (CascadeType.PERSIST sur Bon.lignes).

### Approfondissement - Question 2
"Primary key classes are no longer required to be public and serializable."

### Approfondissement - Question 4 

- Avec `@MapsId("id_art")` :
    `org.hibernate.AnnotationException: Identifier field 'id_art' named in '@MapsId' does not exist in entity 'org.sebsy.compta.domain.Ligne'` (via `java.lang.ExceptionInInitializerError` lors de l'initialisation de `FournisseurDaoJpa`)
   - *Explication* : `@MapsId` attend le nom de l'attribut du composant de la clé `articleId` dans `LigneId` et non le nom de la colonne SQL (`id_art`).

- Sans les deux `@MapsId` :
 `jakarta.persistence.PersistenceException: Unable to build Hibernate SessionFactory  [persistence unit: compta]` (via `java.lang.ExceptionInInitializerError` lors de l'initialisation de `FournisseurDaoJpa`)
   - *Explication* : Sans `@MapsId`, Hibernate ne peut pas associer les clés étrangères `article` et `bon` aux champs de la clé `LigneId` et échoue à construire la `SessionFactory`.
  
### Approfondissement - Question 9 
Voir réponse donée plus haut

### Approfondissement - Question 11
CascadeType.REMOVE supprime les lignes uniquement lorsque l'entité parente Bon est supprimée, tandis que orphanRemoval = true supprime également en base toute Ligne retirée de la collection lignes d'un Bon géré.

TP 10 

### Question 3 - Requêtes
2 requêtes sont envoyées:
- select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
- insert into article (actif,designation,id_fou,prix,ref) values (?,?,?,?,?)
  Je conserve la première version car elle utilise la méthode métier ajouterArticle() du fournisseur. Celle-ci met à jour les deux côtés de l'association entre Fournisseur et Article, ce qui garantit la cohérence du modèle objet.

### Question 4 - éléments sans "distinct"
Prédiction: 9 résultats pour chacune des deux requêtes.
La jointure associe chaque bon à ses lignes. La condition `l.quantite > 10` conserve chaque ligne qui respecte ce critère. Plusieurs lignes d'un même bon peuvent donc correspondre à la condition et produire plusieurs occurrences du même bon dans le résultat.
Il y aura des doublons pour les bons 2, 3, 4 et 5.

**Résultats obtenus :**

- `select b from Bon b join b.lignes l where l.quantite > 10` : 4 résultats.
- `select b.numero from Bon b join b.lignes l where l.quantite > 10` : 9 résultats.

**Explication de l'écart :**

La première requête retourne des entités `Bon`. Hibernate élimine automatiquement les doublons d'entités dans le résultat lorsqu'une jointure vers une collection est utilisée.

La deuxième requête retourne des valeurs scalaires (`numero`). Les doublons sont conservés, car Hibernate ne déduplique pas les valeurs simples.

### Question 6 - ArticleVue
**SQL généré :**
select a1_0.ref, a1_0.designation, a1_0.prix, f1_0.nom
from article a1_0
join fournisseur f1_0 on f1_0.id = a1_0.id_fou
where a1_0.actif = true
order by a1_0.ref
limit ?,?

Même résultat sans `new`, en conservant `ArticleVue.class` comme type de résultat.

### Approfondissement - Partie 2
Question 2 : Navigation dans les chemins

Navigation vers a.fournisseur.id

SQL généré : accès direct à la colonne id_fou de la table article.

Nombre de jointures : 0.

Explication : l'identifiant du fournisseur est directement stocké dans la table article. Hibernate n'a donc pas besoin de joindre la table fournisseur.

Navigation vers a.fournisseur.adresse.ville

SQL généré : jointure entre article et fournisseur.

Nombre de jointures : 1.

Explication : Hibernate doit accéder à la table fournisseur pour récupérer la ville. L'adresse est un objet embarqué (@Embedded) dont les propriétés sont stockées directement dans cette table. Aucune jointure supplémentaire n'est nécessaire.

Question 3 : Fournisseurs sans article

Requête JPQL :

select f
from Fournisseur f
where f.articles is empty

SQL généré : utilisation de NOT EXISTS avec une sous-requête sur la table article.

Résultat : un fournisseur sans article, Quincaillerie du Maine, situé au Mans (ID 4).

Explication : IS EMPTY permet de vérifier qu'une collection ne contient aucun élément. Hibernate traduit cette condition en NOT EXISTS en SQL.

Question 5 : Navigation directe dans une collection

Requête JPQL incorrecte :

select b
from Bon b
where b.lignes.quantite > 10

Exception obtenue :

Type : java.lang.IllegalArgumentException

Cause : org.hibernate.query.PathException

Message : Plural path ... lignes refers to a collection and so element attribute 'quantite' may not be referenced directly (use element() function).

Explication : lignes est une collection de Ligne. Il n'est pas possible d'accéder directement à la propriété quantite depuis une collection. Il faut utiliser une jointure explicite pour accéder aux propriétés de chaque élément.

Requête correcte :

select b
from Bon b
join b.lignes l
where l.quantite > 10

L'exception est levée pendant l'analyse et la validation de la requête par Hibernate, avant son exécution en SQL.

### Approfondissement - Partie 3
Deux méthodes ont été comparées pour récupérer les 10 premiers articles actifs.

Méthode A : projection avec catalogue(0, 10)

Nombre de requêtes SQL : 1.

Hibernate récupère directement les données nécessaires grâce à une jointure entre article et fournisseur.

Le résultat est construit sous forme de DTO ArticleVue, sans charger les entités complètes.

Méthode B : chargement des entités puis accès à getFournisseur().getNom()

Nombre de requêtes SQL : 4.

1 requête pour récupérer les 10 articles.

3 requêtes supplémentaires pour charger les 3 fournisseurs distincts.

Explication :

La relation entre Article et Fournisseur utilise FetchType.LAZY. Les fournisseurs sont donc chargés uniquement lorsqu'on accède à leurs propriétés.

Hibernate utilise le contexte de persistance pour éviter de charger plusieurs fois un même fournisseur dans une transaction. Les 10 articles étant associés à seulement 3 fournisseurs distincts, 3 requêtes supplémentaires sont exécutées, et non 10.

### Approfondissement - Partie 4
Une mise à jour JPQL en masse modifie directement la base de données, sans actualiser les entités déjà chargées en mémoire.

Dans le test, le prix de l'article 1 reste à 74,99 € en mémoire alors que la base le passe à 56,24 € (-25 %).

Si on modifie ensuite la désignation, Hibernate peut réécrire l'ancien prix lors du commit à cause du dirty checking.

Correction : appeler session.refresh(article) après l'UPDATE JPQL. Cette méthode recharge l'entité depuis la base. Le prix actualisé (56,24 €) est alors conservé après le commit.

refresh() : recharge une entité depuis la base.

clear() : détache toutes les entités du contexte de persistance.

### Projet - Approfondissement
**Prédiction :** les quatre requêtes étant exécutées simultanément, je m'attends à ce que plusieurs calculent le même prochain numéro. Certaines créations devraient donc échouer à cause de la contrainte d'unicité en base.

**Observation :** 

Requête 1 : HTTP 201
Requête 2 : HTTP 201
Requête 3 : HTTP 201
Requête 4 : HTTP 409
Duplicate entry '9' for key 'uq_bon_numero'

Lors de quatre créations simultanées, plusieurs requêtes peuvent calculer le même prochain numéro avec `dernierNumero() + 1`.

La contrainte d'unicité `uq_bon_numero` en base empêche l'insertion de deux bons ayant le même numéro. MariaDB déclenche alors une erreur `Duplicate entry`, convertie par Spring en `DataIntegrityViolationException`.

Un handler dans `RestExceptionHandler` intercepte cette exception et renvoie un HTTP 409 Conflict, indiquant au client qu'il peut réessayer.

Résultat d'un test : 3 réponses HTTP 201 et 1 réponse HTTP 409.