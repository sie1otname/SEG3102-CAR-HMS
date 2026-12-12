# CAR-HMS — Système de gestion des événements de randonnée du Cairn

SEG 3502 · Automne 2026 · Sie Samuel Traore (300445506) · GitHub : `sie1otname`

| Livrable | Branche | Document |
|---|---|---|
| 1 — Domaine initial | [`contracts`](https://github.com/sie1otname/SEG3102-CAR-HMS/tree/contracts) | `Rapport_SEG3502_Livrable1_CAR_HMS_Corrige.pdf` |
| 2 — Domaine | [`domain`](https://github.com/sie1otname/SEG3102-CAR-HMS/tree/domain) | [`docs/Livrable2.md`](docs/Livrable2.md) |
| 3 — Infrastructure | [`infrastructure`](https://github.com/sie1otname/SEG3102-CAR-HMS/tree/infrastructure) | [`docs/Livrable3.md`](docs/Livrable3.md) |

## Architecture (livrable 3)

```
frontend/                         Interface Angular 20 (application monopage, TypeScript)
src/main/kotlin/seg3102/carhms/
  domain/                         Domaine (livrable 2) : 7 sous-domaines, Kotlin pur
  application/                    Cas d'utilisation, DTO, interfaces des services extérieurs (Kotlin pur)
  infrastructure/
    web/                          API web REST (contrôleurs Spring MVC)
    securite/                     Authentification (session, BCrypt) et autorisation par rôle, CSRF
    persistance/                  Entités JPA, dépôts Spring Data, adaptateurs vers les dépôts du domaine, fabriques
    services/                     Open-Meteo (météo), SMTP (courriel), réplication des sentiers de la CCN
    planification/                Planificateur : fermeture des randonnées, rappels quotidiens
    configuration/                Assemblage des façades et des cas d'utilisation (transactions, verrou des places)
    donnees/                      Données de démonstration
```

## Démarrer avec Docker (recommandé)

Prérequis : Docker Desktop.

```bash
docker compose up --build
```

| Service | Adresse |
|---|---|
| Interface (Angular servie par nginx) | http://localhost:4200 |
| API REST (Spring Boot) | http://localhost:8080/api/randonnees |
| Courriels envoyés (Mailpit) | http://localhost:8025 |
| Base de données | PostgreSQL 16 (volume `donnees-carhms`) |

Pour repartir de zéro : `docker compose down -v`.

## Démarrer sans Docker (développement)

Prérequis : JDK 21, Node 20+ et, pour voir les courriels, Mailpit (`docker run -p 8025:8025 -p 1025:1025 axllent/mailpit`).

```bash
./gradlew bootRun                 # API sur http://localhost:8080 (base H2 locale dans build/donnees)
cd frontend && npm install && npm start   # interface sur http://localhost:4200 (relaie /api vers 8080)
```

Variables d'environnement : `CARHMS_DB_URL`, `CARHMS_DB_USER`, `CARHMS_DB_PASSWORD` (PostgreSQL),
`CARHMS_SMTP_HOTE`, `CARHMS_SMTP_PORT`, `CARHMS_METEO_URL`, `CARHMS_DEMO` (données de démonstration),
`CARHMS_PLANIFICATION` (tâches planifiées).

## Comptes de test

Les données de démonstration sont créées au premier démarrage, par les cas d'utilisation eux-mêmes.

| Rôle | Courriel | Mot de passe |
|---|---|---|
| Administrateur | `admin@cairn.ca` | `Admin2026!` |
| Organisateur (certifié, niveau Très difficile) | `marie.tremblay@cairn.ca` | `Organisateur2026!` |
| Randonneur (avancé) | `alex.roy@cairn.ca` | `Randonneur2026!` |
| Randonneuse (experte) | `jade.nguyen@cairn.ca` | `Randonneur2026!` |
| Randonneur (avancé, en liste d'attente) | `samuel.cote@cairn.ca` | `Randonneur2026!` |
| Randonneur (débutant) | `noah.gagnon@cairn.ca` | `Randonneur2026!` |

Codes d'invitation libres pour tester l'adhésion : `CAIRN-2026-006` à `CAIRN-2026-012`.

Randonnées de démonstration : une demain matin (rappel), une complète avec liste d'attente (Des Loups),
une dont la date limite d'inscription arrive 3 minutes après le démarrage (fermeture automatique), et deux autres.

## Tester les tâches planifiées

Le planificateur ferme chaque minute les randonnées dont la date limite est atteinte et envoie chaque jour à 8 h les
rappels des randonnées du lendemain. Pour ne pas attendre :

- Interface : connecté comme administrateur, page **Tâches** (« Exécuter maintenant »), ou page **Gestion**
  (boutons « Fermer » et « Rappel » d'une randonnée précise).
- API (session administrateur) : `POST /api/admin/taches/fermetures`, `POST /api/admin/taches/rappels`,
  `POST /api/admin/randonnees/{id}/fermeture`, `POST /api/admin/randonnees/{id}/rappel`.

Les courriels (confirmation, liste d'attente, promotion, annulation, fermeture, rappel avec météo) apparaissent dans Mailpit.

### Service météo indisponible

```bash
CARHMS_METEO_URL=http://meteo-invalide.local docker compose up --build
```

Le rappel est quand même envoyé aux participants confirmés, simplement sans l'alerte météo (aucune erreur n'est
affichée; l'appel au service est abandonné après 5 secondes).

## Tests

```bash
./gradlew test
```

106 tests : 93 scénarios Cucumber (contrats du livrable 2, plus le point de rencontre), 4 tests de persistance JPA,
9 tests de l'API web (sécurité, rôles, CSRF, rappel sans météo, tracé). Rapport : `build/reports/cucumber/contrats.html`.

## Fonctionnalité bonus : carte

Carte Leaflet/OpenStreetMap derrière un port (`frontend/src/app/carte/carte.service.ts`) : points de rencontre sur la
page des randonnées, tracé du sentier de la CCN et point de rencontre sur la page d'une randonnée, choix du point de
rencontre par clic lors de la création (à moins de 15 km du départ du sentier, règle vérifiée par le domaine).
