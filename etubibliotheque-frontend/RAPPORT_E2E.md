# Rapport des tests E2E Cypress

## Périmètre

Les tests E2E couvrent les parcours fonctionnels du front-end Angular avec les appels HTTP mockés via `cy.intercept()`.

| Écran / fonctionnalité | Scénarios couverts | Couvert |
|---|---:|:---:|
| Connexion | validation, succès, erreur 401 | Oui |
| Création de compte | validation, succès | Oui |
| Liste des étudiants | affichage, erreur API | Oui |
| Détail étudiant | consultation | Oui |
| Ajout étudiant | création + redirection | Oui |
| Modification étudiant | chargement + mise à jour | Oui |
| Suppression étudiant | confirmation + DELETE + rechargement | Oui |

**Couverture fonctionnelle des écrans : 7/7 = 100 %.**

Cette métrique mesure la couverture des écrans/parcours E2E demandés. Elle ne doit pas être confondue avec une couverture de lignes TypeScript (Istanbul/Jest).

## Exécution

```bash
npm install
npm run e2e:ci
```

Pour le mode interactif :

```bash
npm start
npm run e2e:open
```

Les réponses du back-end sont mockées dans Cypress ; aucun serveur back-end n'est nécessaire pour ces scénarios.

## Vérification dans cet environnement

La configuration et les scénarios ont été contrôlés statiquement. L'installation de Cypress n'a pas pu être terminée dans l'environnement de génération (téléchargement npm arrivé au délai maximal), donc l'exécution réelle de `cypress run` reste à effectuer localement après `npm install`.
