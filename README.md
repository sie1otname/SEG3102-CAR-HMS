# CAR-HMS — Système de gestion des événements de randonnée du Cairn

SEG 3502 · Automne 2026 · Sie Samuel Traore (300445506) · GitHub : `sie1otname`

| Livrable | Branche | Document |
|---|---|---|
| 1 — Domaine initial | [`contracts`](https://github.com/sie1otname/SEG3102-CAR-HMS/tree/contracts) | `Rapport_SEG3502_Livrable1_CAR_HMS_Corrige.pdf` |
| 2 — Domaine | [`domain`](https://github.com/sie1otname/SEG3102-CAR-HMS/tree/domain) | [`docs/Livrable2.md`](docs/Livrable2.md) |

## Livrable 2 — contenu

- `src/main/kotlin/seg3102/carhms/domain/<sous-domaine>` : entités, objets-valeurs, événements de domaine, interfaces de
  fabriques et de dépôts, services de domaine et façade de chacun des 7 sous-domaines (+ noyau partagé `commun`).
- `src/main/kotlin/seg3102/carhms/application/usecases/implementation` : réalisations des 9 commandes du livrable 1.
- `src/main/kotlin/seg3102/carhms/application/services` : services extérieurs au domaine (`ServiceCourriel`, `ServiceMeteo`).
- `src/test/resources/contracts` : 9 contrats Cucumber (89 scénarios); `src/test/kotlin/seg3102/carhms/contracts` :
  définitions d'étapes et stubs (dépôts, fabriques, émetteur d'événements, services).
- `.github/workflows/contrats.yml` : exécution manuelle des contrats dans GitHub Actions.

## Exécuter les contrats

Prérequis : JDK 21.

```bash
./gradlew test
```

Rapport : `build/reports/cucumber/contrats.html` (et `build/reports/tests/test/index.html`).
