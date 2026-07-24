# Démarche — ce qui a été fait et pourquoi

Point de départ : le projet du cours (`makhmadane/spring-mvc-g2`), qui contenait un CRUD partiel sur `Product` uniquement.
Objectif : CRUD complet `Product` + `Type` avec relation OneToMany, puis image Docker publiée par GitHub Actions.

---

## 1. Corriger le build

Le projet **ne compilait pas** avec un JDK récent : le `pom.xml` n'avait aucune configuration de compilation, donc Maven retombait sur `source/target 1.6`, refusé depuis JDK 12.

Ajouté dans `pom.xml` : `maven-compiler-plugin` avec `<release>17</release>`, encodage UTF-8, et versions figées pour `maven-war-plugin` et `surefire` (sinon le build n'est pas reproductible d'une machine à l'autre).

## 2. Entité `Type` et relation OneToMany

```java
// Type.java — côté One
@OneToMany(mappedBy = "type", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
@JsonIgnore
private List<Product> products = new ArrayList<>();

// Product.java — côté Many, porte la clé étrangère
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "type_id")
@JsonIgnoreProperties({"products", "hibernateLazyInitializer", "handler"})
private Type type;
```

`mappedBy = "type"` désigne le champ propriétaire : c'est `Product` qui porte `type_id`, donc Hibernate ne crée **pas** de table de jointure.

Méthodes `addProduct()` / `removeProduct()` dans `Type` pour garder les deux côtés synchronisés en mémoire.

## 3. Les quatre pièges du OneToMany, traités

| Problème | Symptôme | Solution retenue |
|---|---|---|
| Récursion infinie JSON | `StackOverflowError` sur `/api/type` : Type → products → type → … | `@JsonIgnore` sur `Type.products`, `@JsonIgnoreProperties({"products"})` sur `Product.type`. Les produits d'un type restent accessibles via `/api/type/{id}/products`. |
| `LazyInitializationException` | Plantage à l'affichage des produits d'un type hors transaction | `LEFT JOIN FETCH` dans `findByIdWithProducts()` et `findAll()` |
| Entité détachée | `object references an unsaved transient instance` en enregistrant un produit | Le formulaire envoie `typeId`, pas un objet `Type`. `ProductServiceImpl.save()` recharge le `Type` via l'`EntityManager` avant l'enregistrement. |
| Doublons du `JOIN FETCH` | `NonUniqueResultException` sur `getSingleResult()` | `SELECT DISTINCT t FROM Type t LEFT JOIN FETCH t.products` |

## 4. CRUD complet — Web et API

Architecture conservée telle quelle : `entity` → `repository` → `service` → `controller` / `rest`.

- **Web (JSP)** : `TypeController` + `ProductController` — liste, détail, création, modification, suppression, filtrage par type.
- **API REST** : `TypeRestController` + `ProductRestController` — verbes HTTP corrects, `ResponseEntity`, `201` à la création, `404` sur ressource inexistante.
- `GET /api/type/{id}/products` expose explicitement le côté One de la relation.

Changement dans les repositories : `persist()` si l'id est `null`, `merge()` sinon. L'ancien code faisait toujours `merge()` — ça fonctionne, mais l'entité retournée est une copie et l'id généré n'est pas visible sur l'instance d'origine, donc l'API ne pouvait pas renvoyer l'objet créé.

`@Transactional` déplacé au niveau service (c'est là qu'est la logique métier), les repositories le gardent aussi pour rester utilisables seuls.

## 5. Vues JSP

Layout partagé (`fragments/header.jsp` + `footer.jsp`), Bootstrap 5 via CDN, messages flash succès/erreur.

Toutes les données utilisateur passent par `<c:out>` ou `fn:escapeXml()` : sans ça, un libellé contenant `<script>` s'exécute, et une apostrophe casse l'attribut HTML `value=""`.

`web.xml` passé du DTD 2.3 au schéma Servlet 4.0, avec :
- `CharacterEncodingFilter` en UTF-8 → sinon les accents arrivent en `Ã©` depuis les formulaires
- `session-config` en `COOKIE` → supprime les `;jsessionid=...` dans les URL
- `index.jsp` supprimé : il interceptait `/` en tant que welcome-file, la racine tombe maintenant sur `HomeController`

## 6. Configuration par variables d'environnement

L'URL de la base était en dur dans `AppConfig` (`localhost:5432`). Une image Docker avec une adresse en dur est inutilisable ailleurs.

`AppConfig.env(clé, défaut)` lit la variable d'environnement, puis la propriété système, puis retombe sur la valeur d'origine. **Le lancement depuis IntelliJ continue donc de marcher sans rien configurer.**

Variables : `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DB_DRIVER`, `HIBERNATE_DDL_AUTO`, `HIBERNATE_SHOW_SQL`.

Pool DBCP2 avec `testOnBorrow` + `validationQuery` : évite l'échec au démarrage si PostgreSQL n'est pas encore prêt.

## 7. Docker

`Dockerfile` multi-stage :
1. `maven:3.9-eclipse-temurin-17` → construit le WAR
2. `tomcat:9.0-jdk17-temurin` → reçoit le WAR en `ROOT.war`

Le `COPY pom.xml` + `dependency:go-offline` avant le `COPY src` fait que les dépendances Maven restent en cache tant que le `pom.xml` ne change pas.

`HEALTHCHECK` sur `/api/health` (endpoint ajouté pour ça).

`docker-compose.yml` : application + PostgreSQL 16, avec `depends_on: condition: service_healthy` pour que l'app ne démarre pas avant la base.

## 8. CI/CD — GitHub Actions

`.github/workflows/docker-publish.yml`, deux jobs :

1. **build** — Java 17, `mvn clean package`, WAR publié en artefact téléchargeable
2. **docker** — `needs: build`, login Docker Hub, build et push de l'image

Tags produits par `docker/metadata-action` : `latest`, `sha-<commit>`, et `1.2.3` / `1.2` sur un tag Git `v1.2.3`.

`if: github.event_name != 'pull_request'` : une PR est compilée mais ne publie pas d'image.

Secrets du dépôt : `DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`.

## 9. Vérifications effectuées

- CRUD REST complet sur les deux entités contre un vrai PostgreSQL
- `404` sur GET / PUT / DELETE d'une ressource inexistante
- Suppression en cascade : supprimer un type supprime ses produits
- Filtrage `?typeId=`, absence de récursion JSON
- Accents UTF-8 conservés en base, en JSON et à l'affichage
- Échappement XSS : `<script>alert(1)</script>` rendu en `&lt;script&gt;`
- Les 9 routes Web répondent `200`
- Image tirée depuis Docker Hub sur une base neuve → application fonctionnelle, healthcheck `healthy`

---

# Questions probables

**Pourquoi Tomcat 9 et pas Tomcat 10 ?**
Spring 5.3 utilise l'API `javax.servlet`. Tomcat 10 est passé à `jakarta.servlet`. Avec Tomcat 10, l'application ne démarre pas. Passer à Tomcat 10 imposerait Spring 6 + Jakarta EE.

**Pourquoi Java 17 et pas 21 ?**
17 est la version LTS supportée par Spring 5.3 et Hibernate 5.6. C'est aussi ce qu'attend l'image `tomcat:9.0-jdk17-temurin`.

**Pourquoi `@JsonIgnore` plutôt que `@JsonManagedReference` / `@JsonBackReference` ?**
Avec `@JsonBackReference` sur `Product.type`, un produit ne montrerait jamais son type — or c'est l'information la plus utile sur `/api/product`. La solution retenue affiche le type dans le produit, et les produits d'un type via un endpoint dédié.

**Pourquoi `EAGER` sur le `@ManyToOne` ?**
C'est déjà le défaut JPA, il est écrit explicitement pour la lisibilité. Il est nécessaire ici : le JSON est sérialisé après la fermeture de la transaction, un proxy lazy provoquerait une erreur.

**Pourquoi `LAZY` sur le `@OneToMany` ?**
Charger tous les produits à chaque lecture d'un type serait coûteux. Ils sont chargés à la demande par `LEFT JOIN FETCH`.

**Un produit peut-il exister sans type ?**
Oui, c'est un choix assumé. Le `@ManyToOne` n'a pas `optional = false` et le `@JoinColumn` pas `nullable = false`, donc la colonne `type_id` accepte `NULL`.

Justification :
- côté Many d'un OneToMany, JPA n'impose rien par défaut — rendre l'association obligatoire est une contrainte métier, pas une règle de la relation ;
- sans ça, on ne peut créer aucun produit tant qu'aucun type n'existe : ça impose un ordre de saisie à l'utilisateur ;
- un produit dont la catégorie n'est pas encore tranchée reste saisissable, il apparaît comme « Non classé ».

Conséquences visibles : le formulaire propose `-- Aucun type --`, l'API accepte `"type": null`, la liste affiche un badge « Non classé », et le filtre `?typeId=` ne remonte évidemment pas ces produits. La suppression en cascade d'un type ne les touche jamais, puisqu'ils ne sont rattachés à aucun type.

Pour rendre le type obligatoire : `@ManyToOne(optional = false)` + `@JoinColumn(nullable = false)`, validation `400` côté REST et `required` sur le `<select>`. Attention, `hbm2ddl.auto=update` échouerait à poser la contrainte `NOT NULL` si des lignes ont déjà `type_id NULL` — il faudrait les corriger d'abord.

**Que se passe-t-il si on supprime un type qui a des produits ?**
`cascade = ALL` + `orphanRemoval = true` : les produits sont supprimés avec le type. L'interface demande confirmation et l'API renvoie le nombre de produits supprimés.
*Alternative si le comportement souhaité est de détacher les produits* : retirer `cascade`/`orphanRemoval` et mettre `type = null` sur chaque produit avant la suppression.

**Pourquoi `hbm2ddl.auto=update` ?**
Pratique en développement : Hibernate crée et fait évoluer les tables seul. En production on utiliserait `validate` avec un outil de migration (Flyway, Liquibase), car `update` ne supprime ni ne modifie jamais une colonne existante.

**Où est le CD dans ce CI/CD ?**
Il n'y en a pas — c'est volontaire, le schéma du cours barrait le CD. Le pipeline s'arrête à la publication de l'image sur Docker Hub. Le déploiement est manuel (`docker run` ou `docker compose`).

**Le mot de passe de la base est-il dans le dépôt ?**
Celui du développement local uniquement (`passer`, valeur de repli dans le code et dans `docker-compose.yml`). En production il est injecté par `DB_PASSWORD`. Le `Dockerfile` ne définit volontairement pas de `DB_PASSWORD` par défaut.

**Pourquoi un WAR et pas Spring Boot ?**
C'est la structure du projet fourni en cours : Spring MVC classique, configuration XML + Java, déployé dans un Tomcat externe. Spring Boot aurait produit un JAR exécutable avec un Tomcat embarqué.
