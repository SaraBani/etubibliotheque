# Plan simple de tests

## Tests deja presents dans le back-end

- `UserServiceTest` : tests unitaires avec JUnit 5, Mockito (`@Mock`, `@InjectMocks`) et AssertJ/JUnit assertions.
- `JwtServiceTest` : tests unitaires du service JWT.
- `UserControllerTest` : tests d'integration avec `@SpringBootTest`, `MockMvc` et une vraie base MySQL lancee par Testcontainers.
- `LoginHttpTest` : tests HTTP/securite avec `@WebMvcTest` et dependances simulees.

## Nouvelles fonctionnalites Student - pyramide de tests

### 1. Tests unitaires du service (`StudentServiceTest`)

| Cas | Entree | Sortie attendue |
| --- | --- | --- |
| Creer un etudiant | DTO Jane/Doe/jane.doe@example.com | DTO cree avec id |
| Lister les etudiants | Repository contenant Jane Doe | Liste contenant le DTO Jane Doe |
| Trouver par id | id=1 existant | DTO correspondant a l'id 1 |
| Modifier | id=1 + nouvelles donnees | DTO avec donnees mises a jour |
| Supprimer | id=1 existant | Appel de suppression effectue |

Conformement a la consigne de l'exercice, ce plan ne rajoute pas de cas d'erreur.

### 2. Tests d'integration du controller (`StudentControllerTest`)

Ces tests utilisent la meme strategie que `UserControllerTest` : contexte Spring complet, `MockMvc`, token JWT et MySQL Testcontainers.

| Route | Entree | Sortie attendue |
| --- | --- | --- |
| POST `/api/students` | JSON valide + Bearer token | 201 + etudiant cree |
| GET `/api/students` | Bearer token | 200 + liste |
| GET `/api/students/{id}` | id existant + token | 200 + etudiant |
| PUT `/api/students/{id}` | id existant + JSON valide + token | 200 + etudiant modifie |
| DELETE `/api/students/{id}` | id existant + token | 204 |

## Couverture back-end

JaCoCo est configure dans `pom.xml` pour produire le rapport pendant les tests et verifier un seuil global minimum de 80 % de lignes lors de `mvn verify`.

Commandes :

```powershell
.\\mvnw.cmd clean verify
```

Rapport HTML : `target/site/jacoco/index.html`.

## Front-end

Le ZIP fourni contient uniquement le back-end Spring Boot. Aucun projet Angular, fichier `package.json`, configuration Jest ou Cypress n'est present. Les tests front ne peuvent donc pas etre implementes dans ce projet.

Lorsque le front-end sera fourni, le plan recommande est :

1. Jest unitaire : chaque service Angular, appels HTTP mockes, entree -> valeur observable attendue.
2. Jest composants : rendu initial, interactions utilisateur principales et resultat affiche, sans cas d'erreur selon la consigne.
3. Cypress E2E : inscription, connexion, puis chaque ecran fonctionnel ; appels API mockes avec `cy.intercept()`.
4. Generer les rapports de couverture et viser au minimum 80 % pour le front et la campagne E2E selon les outils de couverture configures dans le projet.
