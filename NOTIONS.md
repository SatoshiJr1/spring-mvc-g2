# Notions clés — révision entretien

Fiche courte. Une notion = une phrase.

---

## Java

- **JDK / JRE / JVM** : JDK pour développer, JRE pour exécuter, JVM exécute le bytecode.
- **Classe / Objet** : la classe est le modèle, l'objet une instance de ce modèle.
- **Encapsulation** : attributs `private`, accès par getters/setters.
- **Héritage** : `extends` — une classe hérite d'une autre.
- **Polymorphisme** : un même appel se comporte différemment selon l'objet réel.
- **Interface** : contrat de méthodes, sans code ; `implements` pour l'appliquer.
- **Classe abstraite** : ne s'instancie pas, sert de base commune.
- **Override** : redéfinir une méthode héritée.
- **Overload** : même nom de méthode, paramètres différents.
- **Collections** : `List` (ordonnée), `Set` (sans doublon), `Map` (clé → valeur).
- **Exception** : erreur gérée par `try / catch`.
- **Annotation** : métadonnée sur le code (`@Override`, `@Entity`…), lue par un framework.
- **Générique** : `List<Product>` — type paramétré, sûr à la compilation.

---

## Spring (le cœur)

- **Spring** : framework qui gère la création et le branchement des objets.
- **IoC (Inversion de Contrôle)** : c'est Spring qui crée les objets, pas toi avec `new`.
- **Conteneur / ApplicationContext** : l'endroit où vivent les objets gérés.
- **Bean** : un objet géré par Spring.
- **DI (Injection de Dépendances)** : Spring fournit à un objet ce dont il a besoin.
- **`@Autowired`** : demande à Spring d'injecter le bean.
- **`@Component`** : classe générique gérée par Spring.
- **`@Service`** : bean de logique métier.
- **`@Repository`** : bean d'accès aux données.
- **`@Configuration` + `@Bean`** : définir des beans en Java.
- **`@Transactional`** : la méthode s'exécute dans une transaction (tout ou rien).
- **Pourquoi Spring** : moins de code de branchement, couches découplées, testable.

---

## Spring MVC (le web)

- **MVC** : Modèle (données) — Vue (affichage) — Contrôleur (logique).
- **DispatcherServlet** : point d'entrée unique, reçoit toutes les requêtes et les distribue.
- **`@Controller`** : classe qui traite des requêtes web et renvoie une vue.
- **`@RestController`** : renvoie directement des données (JSON), pas une vue.
- **`@RequestMapping`** : associe une URL à une classe/méthode.
- **`@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping`** : par verbe HTTP.
- **`@PathVariable`** : lit une valeur dans l'URL (`/product/5`).
- **`@RequestParam`** : lit un paramètre (`?typeId=1`).
- **`@RequestBody`** : lit le corps JSON de la requête.
- **`@ModelAttribute`** : remplit un objet à partir des champs d'un formulaire.
- **Model** : transporte les données du contrôleur vers la vue.
- **ViewResolver** : transforme un nom (`"product"`) en fichier (`/WEB-INF/views/product.jsp`).
- **Flux** : requête → DispatcherServlet → Controller → Service → Repository → BD, puis retour vers la Vue.

---

## JEE / Web Java

- **Servlet** : classe Java qui répond à une requête HTTP.
- **Conteneur de servlets** : serveur qui exécute l'appli (**Tomcat**).
- **`web.xml`** : fichier de configuration de l'application web.
- **WAR** : format d'archive d'une application web Java (à déployer sur Tomcat).
- **JSP** : page HTML avec du code Java pour l'affichage dynamique.
- **JSTL** : balises pour les JSP (`c:forEach`, `c:if`, `c:out`).
- **EL (`${...}`)** : accès aux données dans la JSP.
- **javax vs jakarta** : ancien nom (`javax.servlet`) vs nouveau (`jakarta.servlet`).

---

## JPA / Hibernate (la base de données)

- **JPA** : la norme (les annotations) pour lier objets et tables.
- **Hibernate** : l'outil qui implémente JPA.
- **ORM** : fait correspondre une classe à une table, un objet à une ligne.
- **`@Entity`** : classe liée à une table.
- **`@Id`** : clé primaire.
- **`@GeneratedValue`** : id généré automatiquement.
- **EntityManager** : objet qui parle à la base (`persist`, `merge`, `find`, `remove`).
- **`persist` vs `merge`** : `persist` insère un nouvel objet, `merge` met à jour.
- **JPQL** : requêtes écrites sur les objets, pas sur les tables.

### Relations

- **`@OneToMany`** : un côté « un » a plusieurs éléments (un Type → plusieurs Products).
- **`@ManyToOne`** : le côté « plusieurs » pointe vers un seul (un Product → un Type).
- **`mappedBy`** : indique quel côté porte la clé étrangère.
- **`@JoinColumn`** : nomme la colonne de clé étrangère (`type_id`).
- **`cascade`** : les opérations se propagent aux entités liées.
- **`orphanRemoval`** : un enfant détaché du parent est supprimé.
- **`FetchType`** : `EAGER` (chargé tout de suite) ou `LAZY` (à la demande).

---

## Les 3 couches du projet

```
Controller / Rest   →   reçoit la requête
Service             →   logique métier + @Transactional
Repository          →   accès à la base (EntityManager)
Entity              →   les données (tables)
```

Chaque couche ne connaît que la suivante → code découplé et testable.
