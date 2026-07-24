# spring-mvc-g2 — Gestion Produits / Types

Application **Spring MVC 5** (WAR, Tomcat 9) avec **Hibernate/JPA** et **PostgreSQL**.
Projet du cours Spring MVC — ISI L3GL, Groupe 2 — complété avec :

- le **CRUD complet** sur `Product` et sur `Type` (côté Web JSP **et** côté API REST)
- une relation **`Type` 1 —— N `Product`** (`@OneToMany` / `@ManyToOne`)
- une **image Docker** construite et publiée automatiquement sur Docker Hub par **GitHub Actions**

[![CI - Build & Push Docker Image](https://github.com/SatoshiJr1/spring-mvc-g2/actions/workflows/docker-publish.yml/badge.svg)](https://github.com/SatoshiJr1/spring-mvc-g2/actions/workflows/docker-publish.yml)

> Le détail des choix techniques et les réponses aux questions probables : [DEMARCHE.md](DEMARCHE.md)

---

## Architecture

```
GitHub  ──push──►  GitHub Actions  ──build──►  Docker Image  ──push──►  Docker Hub
                                                                      satoshijr/spring-mvc-g2
```

```
src/main/java/groupe2/
├── config/      AppConfig            → DataSource, EntityManagerFactory, TransactionManager
├── entity/      Product, Type        → entités JPA + relation OneToMany
├── repository/  *Repository + impl   → couche d'accès aux données (EntityManager)
├── service/     *Service + impl      → logique métier + @Transactional
├── controller/  *Controller          → partie Web (rend des vues JSP)
└── rest/        *RestController      → partie API (JSON)
```

## Le modèle : `Type` 1 —— N `Product`

```java
// Type.java — côté "One"
@OneToMany(mappedBy = "type", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
@JsonIgnore
private List<Product> products = new ArrayList<>();

// Product.java — côté "Many" (porte la clé étrangère type_id)
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "type_id")
@JsonIgnoreProperties({"products", "hibernateLazyInitializer", "handler"})
private Type type;
```

Points d'attention traités :

| Problème classique | Solution retenue ici |
|---|---|
| Récursion infinie en JSON (`Type` → `Product` → `Type` → …) | `@JsonIgnore` sur `Type.products` + `@JsonIgnoreProperties` sur `Product.type` |
| `LazyInitializationException` hors transaction | `LEFT JOIN FETCH` dans `findByIdWithProducts()` / `findAll()` |
| Type détaché venant du formulaire ou du JSON | Le service recharge le `Type` par son id avant l'enregistrement |
| Suppression d'un `Type` référencé | `cascade = ALL` + `orphanRemoval` : les produits liés sont supprimés |

## Routes

### Web (JSP)

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/` | Tableau de bord |
| GET | `/product` | Liste des produits (`?typeId=` pour filtrer) |
| GET | `/product/new` | Formulaire de création |
| GET | `/product/{id}` | Détail |
| GET | `/product/edit/{id}` | Formulaire de modification |
| POST | `/product` | Création / modification |
| GET | `/product/delete/{id}` | Suppression |
| GET | `/type` | Liste des types |
| GET | `/type/new` | Formulaire de création |
| GET | `/type/{id}` | Détail du type **+ ses produits** |
| GET | `/type/edit/{id}` | Formulaire de modification |
| POST | `/type` | Création / modification |
| GET | `/type/delete/{id}` | Suppression (cascade sur les produits) |

### API REST

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/api/product` | Liste (`?typeId=` pour filtrer) |
| GET | `/api/product/{id}` | Détail |
| POST | `/api/product` | Création → `201` |
| PUT | `/api/product/{id}` | Modification |
| DELETE | `/api/product/{id}` | Suppression |
| GET | `/api/type` | Liste |
| GET | `/api/type/{id}` | Détail |
| GET | `/api/type/{id}/products` | **Produits du type (côté One de la relation)** |
| POST | `/api/type` | Création → `201` |
| PUT | `/api/type/{id}` | Modification |
| DELETE | `/api/type/{id}` | Suppression (cascade) |
| GET | `/api/health` | Sonde utilisée par le HEALTHCHECK Docker |

Exemples :

```bash
# Créer un type
curl -X POST http://localhost:8080/api/type \
  -H "Content-Type: application/json" \
  -d '{"libelle":"Informatique","description":"Materiel informatique"}'

# Créer un produit rattaché au type 1
curl -X POST http://localhost:8080/api/product \
  -H "Content-Type: application/json" \
  -d '{"libelle":"Clavier","prix":15000,"type":{"id":1}}'

# Lister les produits d'un type
curl http://localhost:8080/api/type/1/products
```

---

## Lancer le projet

### Option 1 — Docker Compose (application + PostgreSQL)

```bash
docker compose up --build
```

Application : <http://localhost:8080> · PostgreSQL exposé sur le port `5433`.

### Option 2 — Image publiée sur Docker Hub

```bash
docker run -d -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://mon-hote:5432/groupe2_mvc \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=passer \
  satoshijr/spring-mvc-g2:latest
```

### Option 3 — En local (IntelliJ + Tomcat 9)

Nécessite un PostgreSQL local avec une base `groupe2_mvc`. Les valeurs par défaut du code
(`localhost:5432`, `postgres` / `passer`) sont utilisées si aucune variable d'environnement n'est définie.

```bash
mvn clean package
# puis déployer target/gestion_g2_spring_mvc.war sur Tomcat 9
```

### Variables d'environnement

| Variable | Défaut |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/groupe2_mvc` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | `passer` |
| `DB_DRIVER` | `org.postgresql.Driver` |
| `HIBERNATE_DDL_AUTO` | `update` |
| `HIBERNATE_SHOW_SQL` | `true` (`false` dans l'image Docker) |

---

## CI/CD — GitHub Actions

Workflow : [`.github/workflows/docker-publish.yml`](.github/workflows/docker-publish.yml)

1. **build** — Java 17 + `mvn clean package`, le WAR est publié en artefact.
2. **docker** — build de l'image et push sur Docker Hub (`satoshijr/spring-mvc-g2`).

Déclenché sur : push sur `main`, tags `v*.*.*`, pull requests (build seul, sans push) et manuellement.

Tags produits : `latest`, `sha-<commit>` et, pour un tag Git `v1.2.3`, les tags `1.2.3` et `1.2`.

### Secrets à configurer

Dans **Settings → Secrets and variables → Actions** du dépôt :

| Secret | Valeur |
|---|---|
| `DOCKERHUB_USERNAME` | `satoshijr` |
| `DOCKERHUB_TOKEN` | Un *access token* Docker Hub (Account Settings → Personal access tokens) |

---

## Stack

Spring MVC 5.3 · Hibernate 5.6 · PostgreSQL 16 · JSTL / JSP · Bootstrap 5 · Java 17 · Tomcat 9 · Maven · Docker · GitHub Actions
