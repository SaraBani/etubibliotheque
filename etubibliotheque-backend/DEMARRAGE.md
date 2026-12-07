# Démarrage et vérifications du back-end

## Prérequis et configuration

Java 21, Docker Desktop démarré et Docker Compose sont nécessaires.
Le lanceur `mvnw.cmd` fournit Maven 3.9.11, sans installation globale.
Copier `.env.example` vers `.env` uniquement si `.env` n'existe pas, puis
renseigner `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`
et, facultativement, `JWT_EXPIRATION_SECONDS` (3 600 secondes par défaut).
Ces paramètres peuvent aussi être fournis comme variables d'environnement.
Le fichier `.env` est ignoré par Git.

Générer une clé aléatoire en PowerShell et copier le résultat dans `JWT_SECRET`
de `.env`. Ne pas publier la clé :

```powershell
$jwtKey = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($jwtKey)
[Convert]::ToBase64String($jwtKey)
$rng.Dispose()
```

Dans cet espace de travail, un JDK 21 portable est disponible dans le dossier
parent `.tools/jdk21`. Depuis le dossier contenant `pom.xml`, l'activer pour
la console courante :

```powershell
$env:JAVA_HOME = (Get-ChildItem '..\.tools\jdk21' -Directory | Select-Object -First 1).FullName
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
java -version
.\mvnw.cmd -version
```

Sur un autre poste, définir `JAVA_HOME` vers son installation Java 21.

## Lancement

Depuis le dossier contenant `pom.xml` et après démarrage de Docker Desktop :

```powershell
.\mvnw.cmd spring-boot:run
```

Spring Boot démarre MySQL via Compose. L'API écoute sur `http://localhost:8080`.
Compose publie MySQL sur un port hôte dynamique ; Spring Boot découvre la
connexion du service Compose. Pour une base externe, utiliser
`SPRING_DOCKER_COMPOSE_ENABLED=false` et configurer les variables `DB_*`.
Le lancement réel avec MySQL reste à vérifier sur ce poste, Docker étant indisponible lors des contrôles.

## Tests et compilation

```powershell
# Suite complète : nécessite Docker, crée une base MySQL temporaire.
.\mvnw.cmd clean test

# Tests sans Docker et construction du JAR.
.\mvnw.cmd '-Dtest=UserServiceTest,JwtServiceTest,LoginHttpTest' package
```

Cette sélection ne valide pas la persistance MySQL. Les résultats sont détaillés
dans [RAPPORT_TESTS.md](RAPPORT_TESTS.md). Sous Linux/macOS, utiliser `./mvnw`.

## Contrat HTTP

- `POST /api/register` : JSON avec `firstName`, `lastName`, `login`, `password`.
  Succès `201` sans corps ; doublon de login ou champs invalides : `400`.
- `POST /api/login` : JSON `{"login":"agent","password":"mot-de-passe"}`.
  Succès `200` avec le JWT en **texte brut**, retour conservé du contrôleur.
  Angular doit utiliser `responseType: 'text'` si nécessaire ; à vérifier dans
  le dépôt front-end avant de décider d'une éventuelle réponse JSON.
- Identifiant inconnu ou mauvais mot de passe : `401` ; champs absents ou vides : `400`.
- Routes protégées : envoyer `Authorization: Bearer <token>`.

Le JWT est signé avec HS256. Il contient le login (`sub`), l'émetteur
`etudiant-backend` (`iss`), la création (`iat`) et l'expiration (`exp`).
Signature, émetteur et dates sont vérifiés par Spring Security/Nimbus, avec
sa tolérance d'horloge par défaut. Aucun mot de passe n'est placé dans le JWT.
Référence : [API NimbusJwtEncoder de Spring Security 6.5](https://docs.spring.io/spring-security/reference/6.5/api/java/org/springframework/security/oauth2/jwt/NimbusJwtEncoder.html).

L'origine CORS autorisée est `http://localhost:4200` par défaut ; la propriété
`app.frontend-origin` permet de la remplacer (`APP_FRONTEND_ORIGIN`).

## Contrôles restant à effectuer

Démarrer Docker, relancer la suite complète, puis tester une inscription et
une connexion depuis Angular. Dans MySQL, consulter seulement les données
nécessaires (par exemple `SELECT id, login FROM user;`), sans afficher les hashes.
Le front-end et l'énoncé intégral ne sont pas présents dans ce dossier.
