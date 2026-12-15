# product-service (projet fil rouge)

Application Spring Boot (4.2) / H2 : API REST de gestion de produits et de fournisseurs,
avec une IHM Web Thymeleaf. Les sources ont été reconstituées à partir des jars utilisés
dans les TPs (`TPs/*/product-service.jar`).

## Historique

| Commit | Jar d'origine | Contenu |
|---|---|---|
| sources reconstruites, version sans sécurité | `TPs/1_PremierTestPlan` | API REST + IHM Web, pas d'authentification |
| ajout de la sécurité | `TPs/4_Variabilisation` | JWT pour `/api/**`, formulaire de login pour le Web |
| exposition des endpoints actuator | `TPs/5_TestDeCharge` | `management.endpoints.web.exposure.include: "*"` |
| correction de GET /api/fournisseurs/{reference} | | `@PathVariable` mal nommé (erreur 500) |
| springfox -> springdoc | | OpenAPI 3, prérequis pour Boot >= 2.6 |
| Spring Boot 2.7.18 | | |
| sécurité sans WebSecurityConfigurerAdapter | | beans `SecurityFilterChain` |
| jjwt 0.12.6 | | clé HS512 de 512 bits minimum |
| Spring Boot 3.5.16 | | Java 17, Jakarta EE, page de login propre |
| Spring Boot 4.2.0 | | Spring Framework 7, Spring Security 7, Hibernate 7 |

Les URLs, paramètres et réponses utilisés par les TPs JMeter (`Solutions/*.jmx`) sont
conservés à chaque étape : `id_token`, code 403 sans jeton valide, page de login avec
`form-signin` et `Bad credentials`, versions des webjars dans les URLs, etc.

## Construire et lancer

```bash
mvn package
java -jar target/product-service.jar
```

Version sans sécurité (TPs 1 à 3 : aucune authentification, requêtes SQL affichées) :

```bash
mvn package -Psans-securite
```

Jars des TPs : `TPs/1_PremierTestPlan` = profil `sans-securite`, `TPs/4_Variabilisation` et
`TPs/5_TestDeCharge` = version par défaut (sécurisée).

JDK 17 minimum (testé avec JDK 21).

## Points d'entrée

- IHM Web : http://localhost:8080/ (login : `clovis` / `secret`, cf. `users.csv`)
- Swagger UI : http://localhost:8080/swagger-ui.html (OpenAPI 3 : `/v3/api-docs/product-service-api`)
- API :
  - `POST /api/authenticate?login=clovis&password=secret` → `{"id_token": "..."}` (+ en-tête `Authorization`)
  - `GET /api/produits`, `GET /api/produits/fournisseur/{id}`, `POST /api/produits`
  - `POST /api/produits/addCSV` (corps texte : `refFournisseur;refProduit;quantite` par ligne)
  - `GET /api/fournisseurs/{reference}`, `POST /api/fournisseurs`
  - Appels authentifiés : en-tête `Authorization: Bearer <id_token>`
- Actuator : http://localhost:8080/actuator

La clé de signature des JWT (`appli.secretKey`, Base64, au moins 512 bits) peut être
surchargée, par exemple avec la variable d'environnement `APPLI_SECRETKEY`.
