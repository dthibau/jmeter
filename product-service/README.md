# product-service (projet fil rouge)

Application Spring Boot (2.2.6) / H2 : API REST de gestion de produits et de fournisseurs,
avec une IHM Web Thymeleaf. Les sources ont été reconstituées à partir des jars utilisés
dans les TPs (`TPs/*/product-service.jar`).

## Historique

| Commit | Jar d'origine | Contenu |
|---|---|---|
| sources reconstruites, version sans sécurité | `TPs/1_PremierTestPlan` | API REST + IHM Web, pas d'authentification |
| ajout de la sécurité | `TPs/4_Variabilisation` | JWT pour `/api/**`, formulaire de login pour le Web |
| exposition des endpoints actuator | `TPs/5_TestDeCharge` | `management.endpoints.web.exposure.include: "*"` |

## Construire et lancer

```bash
mvn package
java -jar target/product-service.jar
```

JDK 8 minimum. Le pom fixe `lombok.version` à 1.18.30 pour compiler avec un JDK récent (17, 21).

## Points d'entrée

- IHM Web : http://localhost:8080/ (login : `clovis` / `secret`, cf. `users.csv`)
- Swagger : http://localhost:8080/swagger-ui.html
- API :
  - `POST /api/authenticate?login=clovis&password=secret` → `{"id_token": "..."}` (+ en-tête `Authorization`)
  - `GET /api/produits`, `GET /api/produits/fournisseur/{id}`, `POST /api/produits`
  - `POST /api/produits/addCSV` (corps texte : `refFournisseur;refProduit;quantite` par ligne)
  - `GET /api/fournisseurs/{reference}`, `POST /api/fournisseurs`
  - Appels authentifiés : en-tête `Authorization: Bearer <id_token>`
- Actuator : http://localhost:8080/actuator

## Bogue connu (repris tel quel de l'original)

`GET /api/fournisseurs/{reference}` : le `@PathVariable("fournisseur")` ne correspond pas
au template `{reference}`, d'où une erreur 500.
