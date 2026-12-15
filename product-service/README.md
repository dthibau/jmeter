# product-service (projet fil rouge)

Application Spring Boot (3.5) / H2 : API REST de gestion de produits et de fournisseurs,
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
