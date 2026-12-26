# Guide d'équipe & workflow Git (3 étudiants)

Ce guide permet à l'équipe de travailler en parallèle sans conflits majeurs et avec une répartition claire pour la soutenance / le rendu de TP.

## 1. Répartition des rôles

| Membre | Périmètre | Packages / Fichiers | Branche Git |
|--------|-----------|---------------------|-------------|
| **Membre 1** | Modèle domaine, exceptions, SQL & JDBC | `model/`, `exception/`, `dao/`, `resources/sql/` | `feat/modele-dao` |
| **Membre 2** | Services métier & tests unitaires JUnit 5 | `service/` (hors CSV si délégué), `src/test/` | `feat/services-tests` |
| **Membre 3** | Interface console, export CSV & documentation | `ui/`, `ExportCsvService.java`, `Main.java`, `README.md`, `docs/` | `feat/ui-export-docs` |

## 2. Stratégie de branches (simple et efficace)

```text
main        (version stable prête pour la démo)
 └── develop (branche d'intégration quotidienne)
      ├── feat/modele-dao
      ├── feat/services-tests
      └── feat/ui-export-docs
```

### Commandes Git essentielles

```bash
# 1. Créer sa branche depuis develop
git checkout develop
git pull origin develop
git checkout -b feat/services-tests

# 2. Sauvegarder régulièrement son travail
git add .
git commit -m "feat(service): ajout du calcul de renouvellement"

# 3. Récupérer les nouveautés de develop avant d'ouvrir une PR
git checkout develop
git pull origin develop
git checkout feat/services-tests
git merge develop

# 4. Pousser et ouvrir une Pull Request vers develop
git push -u origin feat/services-tests
```

## 3. Ordre conseillé de fusion (intégration)

1. **Étape 1** : `feat/modele-dao` -> `develop` (fournit les classes `model`, `exception` et `dao` aux deux autres).
2. **Étape 2** : `feat/services-tests` -> `develop` (lance `mvn test` pour valider les règles métier).
3. **Étape 3** : `feat/ui-export-docs` -> `develop` (branche l'UI console sur les services et finalise le `README.md`).
4. **Étape 4** : Validation complète en équipe -> merge `develop` vers `main` avec un tag `v1.0.0`.

## 4. Bonnes pratiques de démo / soutenance

- Chaque membre présente **2 minutes** sur sa couche (code + choix techniques).
- Garder des commits courts et lisibles (`feat:`, `fix:`, `test:`, `docs:`).
- Avant la soutenance, supprimer `data/gym.db` si vous voulez repartir d'une base de démonstration fraîche (elle se recrée automatiquement avec `seed.sql`).
