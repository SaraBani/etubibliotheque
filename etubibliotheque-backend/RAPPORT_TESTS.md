# Corrections et contrôles — 17 novembre 2026

## Périmètre et environnement

Back-end Spring Boot 3.5.5 uniquement. Aucun dépôt Angular ni énoncé intégral
fourni dans l'espace de travail. L'archive ne contient pas de dossier `.git` :
aucun commit n'a été créé. Aucun CRUD étudiant supplémentaire n'a été déduit
du seul README. L'état initial des tests n'a pas été exécuté avant modification.

Java système : Microsoft OpenJDK 11.0.16.1, incompatible avec le projet.
Validation réalisée avec le JDK portable Temurin 21.0.13+9 dans `../.tools/jdk21`
et Maven Wrapper 3.9.11. Maven global absent. Client Docker 24.0.6 présent,
mais moteur inaccessible (pipe `docker_engine` absent).

## Anomalies corrigées

| Problème | Cause | Correction et fichiers |
| --- | --- | --- |
| Le formulaire JSON ne fournit pas les identifiants au contrôleur | `@RequestBody` absent | Ajout de `@RequestBody` et `@Valid` dans `UserController` ; champs `@NotBlank` dans `LoginRequestDTO` |
| Un compte valide ne peut pas se connecter | `matches(password, password)` compare la saisie à elle-même ; le constructeur de UserDetails ne fournit pas de mot de passe | Comparaison au hash enregistré et transmission de l'entité User à `JwtService`, dans `UserService` |
| Échec d'identification traité comme une mauvaise requête | `IllegalArgumentException` | `BadCredentialsException`, traitée en `401` par le gestionnaire existant |
| Connexion sans token | `JwtService.generateToken` retourne `null` | Génération et validation HS256 par Spring Security/Nimbus, clé externe et expiration configurable ; dépendance Resource Server dans `pom.xml` |
| Token sans prise en charge sur les routes protégées | Aucun mécanisme Bearer actif | Activation du Resource Server dans `SpringSecurityConfig` |
| Appels directs Angular bloqués par CORS | CORS désactivé | Origine locale configurable et prévol HTTP autorisé dans `SpringSecurityConfig` |
| Risque d'enregistrer les mots de passe en niveau DEBUG | Journalisation du corps des requêtes activée | Désactivation de `includePayload` dans `RequestLoggingFilterConfig` |

Configuration ajoutée : `application.yml`, `.env.example`, exclusion de `.env`
dans `.gitignore`. `AppConfig` accepte désormais l'absence du fichier `.env`
afin de permettre une configuration par variables d'environnement.
Aucun secret ni token actif n'est reproduit dans ce rapport.

## Résultats exécutés

- `mvnw.cmd -Dtest=UserServiceTest,JwtServiceTest test` : **10 tests réussis**.
- `mvnw.cmd test` : **16 tests réussis, 0 assertion en échec**, mais échec global
  au démarrage de `UserControllerTest` : Testcontainers ne trouve pas de moteur
  Docker. Les scénarios de cette classe ne sont pas exécutés.
- `mvnw.cmd -Dtest=UserServiceTest,JwtServiceTest,LoginHttpTest package` :
  **BUILD SUCCESS, 16 tests réussis**, JAR exécutable produit dans
  `target/etudiant-backend-1.0.0-SNAPSHOT.jar`. Résultat conservé dans
  `validation.log` ; rapports détaillés dans `target/surefire-reports`.

| Classe | Vérifications |
| --- | --- |
| UserServiceTest — 6 tests | Inscription existante, connexion valide au hash stocké, mauvais mot de passe et compte inconnu sans génération JWT |
| JwtServiceTest — 4 tests | Identité et durée du JWT vérifié, clé différente refusée, token signé expiré refusé, configuration invalide refusée |
| LoginHttpTest — 6 tests | JSON traité avec services et BCrypt réels, token utilisable sur une route de test protégée, statuts 401/400, route sans token ou avec token malformé refusée, prévol Angular |
| UserControllerTest — MySQL, non exécuté | Tests d'inscription existants et quatre scénarios ajoutés pour la connexion (valide, mauvais mot de passe, compte inconnu, champs absents) |

`LoginHttpTest` utilise MockMvc avec chaîne de sécurité et services réels ; le
repository est simulé. Il ne remplace pas la validation MySQL. Les clés fixes
des tests sont exclusivement des données de test.

## Limites restantes

Lancer Docker et les tests MySQL, vérifier le démarrage réel, l'inscription
en base et le parcours Angular–Java. Confirmer le format de réponse attendu
par Angular (texte conservé actuellement), ainsi que la durée JWT et les
livrables dans l'énoncé intégral. Aucun parcours manuel navigateur ou contrôle
en base n'a été effectué. Voir [DEMARRAGE.md](DEMARRAGE.md) pour reproduire.
