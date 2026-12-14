<div align="center">

# CAR-HMS — Système de gestion des événements de randonnée du Cairn

## Livrable 3 : Infrastructure et système complet

**Équipe : Sie Samuel Traore** (équipe d'un seul membre)

| | |
|---|---|
| **Produit / projet** | CAR-HMS — Club de randonnée Cairn |
| **Cours** | SEG 3502 — Architecture et conception logicielle, automne 2026 |
| **Professeur** | Kalonji Kalala |
| **Livrable** | 3 — Infrastructure et système complet |
| **Date** | 12 décembre 2026 |
| **Membre** | Sie Samuel Traore — n° d'étudiant 300445506 — GitHub : [`sie1otname`](https://github.com/sie1otname) |
| **Dépôt / branche** | [`sie1otname/SEG3102-CAR-HMS`](https://github.com/sie1otname/SEG3102-CAR-HMS/tree/infrastructure), branche `infrastructure` |

</div>

---

## Table des matières

1. [Résumé](#1-résumé)
2. [Description de l'équipe et des rôles](#2-description-de-léquipe-et-des-rôles)
3. [Hypothèses et modifications du domaine et de l'application](#3-hypothèses-et-modifications-du-domaine-et-de-lapplication)
4. [Justification architecturale](#4-justification-architecturale)
5. [Conception de l'expérience utilisateur](#5-conception-de-lexpérience-utilisateur)
6. [Démonstration](#6-démonstration)
7. [Fonctionnalité bonus : Carte de randonnée](#7-fonctionnalité-bonus--carte-de-randonnée)
8. [Déclaration d'utilisation de l'IA générative](#8-déclaration-dutilisation-de-lia-générative)
9. [Références](#9-références)

---

## 1. Résumé

**Objet.** Ce document présente l'infrastructure qui transforme le domaine du livrable 2 en un système complet :
interface Angular, API web REST, persistance PostgreSQL, sécurité, services externes (données de la CCN, météo,
courriel), planificateur et déploiement Docker Compose, ainsi que la fonctionnalité bonus de carte.
**Lecteurs visés.** L'enseignant et les correcteurs du cours, ainsi que l'équipe qui maintiendra le CAR-HMS.
**Résumé.** L'architecture propre du livrable 2 est conservée : le domaine et la couche application restent en Kotlin
pur et toute technologie est branchée par des adaptateurs injectés (Spring Boot); chaque cas d'utilisation est
exécutable de bout en bout, de l'interface à la base de données, et les attributs de qualité (authentification,
autorisation, confidentialité, indisponibilité des services externes, concurrence) sont justifiés ci-dessous.

## 2. Description de l'équipe et des rôles

| Membre | N° d'étudiant | GitHub | Tâches réalisées pour ce livrable | Part du travail |
|---|---|---|---|---|
| Sie Samuel Traore | 300445506 | `sie1otname` | Persistance JPA (entités, dépôts, adaptateurs, fabriques); réplication des sentiers de la CCN; services météo (Open-Meteo) et courriel (SMTP); sécurité (Spring Security); API REST; planificateur; requêtes et rapport de la couche application; interface Angular; carte (bonus); Docker Compose; README; tests d'intégration; maquettes, storyboards et rédaction du document; vidéo de démonstration | 100 % |

L'équipe ne compte qu'un seul membre : toutes les tâches lui ont été attribuées. L'historique des commits de la
branche `infrastructure` montre la progression du travail en cinq étapes (persistance, API et sécurité, interface,
carte et déploiement, documentation).

## 3. Hypothèses et modifications du domaine et de l'application

Les hypothèses H1 à H13 et les décisions D1 à D14 du livrable 2 restent valides.

### 3.1 Hypothèses du livrable 3

| # | Hypothèse |
|---|---|
| I1 | L'identifiant de connexion est le **courriel** (insensible à la casse). La session dure 60 minutes d'inactivité. |
| I2 | Trois rôles : **ADMINISTRATEUR** (compte du sous-domaine Authentification, sans profil de randonneur), **RANDONNEUR** (compte créé par l'adhésion) et **organisateur**, qui n'est pas un rôle stocké : un randonneur est organisateur tant qu'il détient une certification de chef de randonnée (vérifiée par le domaine à chaque création, à la date de la randonnée). |
| I3 | Aucun cas d'utilisation ne crée d'administrateur ni de code d'invitation (processus externes, H9 du livrable 2) : ils sont créés par les données de démonstration au premier démarrage. |
| I4 | Les sentiers proviennent de la couche ArcGIS *NCC Paths and Trails* de la CCN. Ils sont **répliqués** (un sentier par nom, tracé fusionné et simplifié, libellés en français) dans `src/main/resources/ccn/` par `outils/repliquer_sentiers_ccn.py`, puis chargés en base au démarrage si la table est vide. La réplication évite qu'une panne de l'API de la CCN bloque le système; elle est relancée au besoin. |
| I5 | Le planificateur ferme **chaque minute** les randonnées OUVERTE ou COMPLETE dont la date limite est atteinte et envoie **chaque jour à 8 h** (fuseau America/Toronto) les rappels des randonnées du lendemain. Il agit avec l'acteur `SYSTEME`. Un administrateur peut déclencher les mêmes commandes manuellement (tests et démonstration). |
| I6 | Les prévisions viennent d'**Open-Meteo** (gratuit, sans clé) : prévision quotidienne au point de départ du sentier; un avertissement est ajouté au rappel s'il est prévu de la pluie, des averses ou de la neige. |
| I7 | Les courriels sont envoyés par **SMTP**; en développement et avec Docker Compose, Mailpit les capture et les affiche (http://localhost:8025). |
| I8 | Le rapport d'utilisation des sentiers (administrateur) porte sur les randonnées dont la date de départ est dans la période choisie : nombre de randonnées, de participants confirmés (randonnées non annulées) et de randonnées annulées, par sentier. |
| I9 | Un visiteur anonyme ne voit que les randonnées **à venir OUVERTE ou COMPLETE** (liste et détail) et le tracé des sentiers (bonus). Toute autre fonction exige une connexion. |
| I10 | Le randonneur voit seulement son profil et ses inscriptions; la liste des participants d'une randonnée (avec leurs contacts d'urgence) n'est visible que par son organisateur et les administrateurs. |

### 3.2 Modifications du domaine et de la couche application

| # | Modification | Couche | Justification |
|---|---|---|---|
| M1 | Méthodes de lecture ajoutées aux dépôts : `RandonneeRepository.findAll/findBySentier/findByOrganisateur`, `InscriptionRepository.findByRandonneur`, `RandonneurRepository.findAll`, `SentierRepository.findAll`. | Domaine | Requêtes nécessaires aux vues (mes inscriptions, randonnées gérées, liste des randonneurs, choix d'un sentier) et au rapport. Les implémentations JPA et les ébauches de test ont été mises à jour. |
| M2 | Méthodes de façade : `RandonneesFacade.aFermer`, `aRappeler`, `toutes`, `parSentier`, `parOrganisateur`; `InscriptionsFacade.inscriptionsDuRandonneur`, `inscriptionsActives`, `positionAttente`; `RandonneursFacade.tous`; `SentiersFacade.tous`; `AuthentificationFacade.trouverCompte`. | Domaine | Le planificateur doit trouver les randonnées échues (règles « date limite atteinte » et « veille de la randonnée » gardées dans le domaine); les requêtes de la couche application passent par les façades, jamais par les dépôts. |
| M3 | Nouvelles requêtes de la couche application (`application/usecases/Consultations.kt`) : `ConsulterIdentite`, `ConsulterSentiers`, `ConsulterRandonnee`, `ConsulterMesInscriptions`, `ConsulterRandonneesGerees`, `ConsulterRandonneurs`, `ConsulterEcheances` et le cas **Générer le rapport d'utilisation des sentiers** (`GenererRapportUtilisation`), avec leurs DTO (`application/dtos`). | Application | Les contrôleurs ne doivent appeler que la couche application. Les règles de confidentialité (I9, I10) sont appliquées dans ces requêtes, donc indépendantes du web. |
| M4 | `MotifRefus` : la réalisation d'une commande consigne le message de l'`ExceptionDomaine` qui la refuse (variable propre au fil d'exécution); les commandes retournent toujours `Boolean`. | Application | Conserve les interfaces du livrable 1 tout en permettant à l'interface d'expliquer un refus (« la date limite est dépassée », « niveau insuffisant », etc.). |
| M5 | `EnvoyerRappelImpl` ignore toute exception du `ServiceMeteo` (rappel envoyé sans avertissement) et indique le point de rencontre (bonus). | Application | Attribut de qualité « indisponibilité des services externes ». |
| M6 | Point de rencontre : objet-valeur `PointRencontre`, attribut `Randonnee.pointRencontre`, paramètres de `RandonneeFactory`, `RandonneesFacade.creerRandonnee` et `CreateHikeDto`; interface `application.services.ServiceDonneesCcn`; requête `ConsulterTraceSentier`. | Domaine et application | Fonctionnalité bonus (section 7). |

Les ébauches (stubs) du livrable 2 restent dans `src/test/kotlin/.../contracts/stubs` et les 93 scénarios Cucumber
réussissent avec `./gradlew test` (106 tests au total avec les tests de persistance et de l'API web).

## 4. Justification architecturale

### 4.1 Vue d'ensemble : architecture propre

```mermaid
flowchart LR
    subgraph Client["Navigateur"]
        UI["Angular 20<br/>vues · ApiService · gardes · CarteService"]
    end
    subgraph Infra["infrastructure (Spring Boot)"]
        WEB["web : contrôleurs REST"]
        SEC["securite : session, rôles, CSRF"]
        PLAN["planification : @Scheduled"]
        CONF["configuration : assemblage,<br/>transactions, verrou des places"]
        PERS["persistance : entités JPA,<br/>dépôts Spring Data, adaptateurs, fabriques"]
        SERV["services : Open-Meteo, SMTP,<br/>réplication CCN"]
    end
    subgraph App["application (Kotlin pur)"]
        UC["cas d'utilisation<br/>commandes et requêtes"]
        PORTS["application.services<br/>ServiceMeteo · ServiceCourriel · ServiceDonneesCcn"]
    end
    subgraph Dom["domain (Kotlin pur)"]
        FAC["façades des 7 sous-domaines"]
        DEP["interfaces des dépôts et fabriques"]
    end
    UI -- "HTTP/JSON /api" --> WEB
    WEB --> UC
    PLAN --> UC
    SEC --> UC
    UC --> FAC
    UC --> PORTS
    FAC --> DEP
    PERS -. "implémente" .-> DEP
    SERV -. "implémente" .-> PORTS
    CONF -. "injecte" .-> UC
```

* **Dépendances vers l'intérieur.** `domain` et `application` n'importent ni Spring ni JPA (vérifiable par
  `grep`); l'infrastructure implémente leurs interfaces (dépôts, fabriques, services) et les injecte.
* **Contrôleurs minces.** Les contrôleurs de `infrastructure/web` n'appellent que des interfaces de cas
  d'utilisation; ils traduisent HTTP ↔ DTO et ne touchent jamais aux dépôts ni aux façades du domaine.
* **Modèle de persistance séparé.** Les entités JPA (`persistance/entites`) sont distinctes des entités du domaine;
  les adaptateurs (`persistance/adaptateurs`) font la conversion. Le domaine n'a donc aucune annotation.
* **Transactions et concurrence à la frontière.** `ConfigurationApplication` enveloppe chaque cas d'utilisation
  dans un mandataire transactionnel (Spring `TransactionInterceptor`) sans modifier le code de l'application.

### 4.2 Attributs de qualité

| Attribut de qualité | Mécanisme de l'architecture |
|---|---|
| **Authentification** | Spring Security, connexion par `POST /api/auth/connexion` (courriel et mot de passe) vérifiée par un `AuthenticationManager` dont le `UserDetailsService` passe par la requête `ConsulterIdentite`. Session côté serveur, cookie `JSESSIONID` *HttpOnly* et *SameSite=Lax*, identifiant de session renouvelé à la connexion (fixation de session), déconnexion par `POST /api/auth/deconnexion` qui invalide la session. Toute requête non authentifiée vers une ressource protégée reçoit `401`. |
| **Stockage sécurisé des mots de passe** | Hachage **BCrypt** (sel aléatoire, facteur de coût) par la fabrique `FabriqueUtilisateurs`; seul le haché est enregistré; le mot de passe n'est jamais retourné par l'API. |
| **Autorisation par rôle** | Trois niveaux de contrôle : (1) règles d'URL (`ConfigurationSecurite`) : seules `GET /api/randonnees`, `GET /api/randonnees/{id}`, le tracé des sentiers, l'adhésion et la connexion sont publiques; `/api/admin/**` exige `ROLE_ADMINISTRATEUR`; tout le reste exige une connexion; (2) la couche application vérifie l'acteur (ex. seul l'organisateur ou un administrateur annule une randonnée, seul un administrateur génère le rapport); (3) le domaine vérifie les règles métier (certification valide pour créer une randonnée). L'interface masque aussi les menus et protège les routes par des gardes Angular, mais la sécurité ne repose pas sur elle. |
| **Protection des requêtes** | Jeton **CSRF** (cookie `XSRF-TOKEN` lu par Angular et renvoyé dans l'en-tête `X-XSRF-TOKEN`) exigé pour tout `POST/PUT/DELETE`; validation des entrées (`jakarta.validation`) et erreurs uniformes (`GestionErreursWeb`) sans trace de pile. |
| **Confidentialité des informations des randonneurs** | Règles I9 et I10 appliquées dans la couche application : les DTO publics ne contiennent ni courriel ni téléphone; la liste des participants et les contacts d'urgence ne sont remplis que si le lecteur est l'organisateur de la randonnée ou un administrateur; un randonneur ne peut lire ou modifier que son propre profil (`/api/randonneurs/moi`). Les courriels sont envoyés individuellement (aucune liste de destinataires exposée). |
| **Indisponibilité des services externes** | Les services sont derrière des interfaces de `application.services`. **Météo** : délais de connexion et de lecture de 5 s; toute erreur est captée dans `EnvoyerRappelImpl`, et le rappel part **sans l'alerte météo** (testé dans `ApiWebTest` avec une adresse invalide). **Courriel** : un échec d'envoi n'annule pas la commande; la notification est conservée avec le statut `ECHEC_ENVOI` (H12). **CCN** : les sentiers sont répliqués localement (I4), donc l'API de la CCN n'est pas sur le chemin critique. **Carte** : si les tuiles OpenStreetMap ne se chargent pas, seule la carte est vide; les informations textuelles restent affichées. |
| **Intégrité des inscriptions en concurrence** | Chaque cas d'utilisation s'exécute dans une transaction. Les commandes qui changent les places (`signUpForHike`, `cancelSignUp`, `cancelHike`, `closeHike`) sont en plus **sérialisées** par un verrou équitable : deux randonneurs ne peuvent pas prendre la dernière place en même temps, et l'ordre d'arrivée détermine l'ordre de la liste d'attente. |
| **Traçabilité** | L'historique des statuts de chaque randonnée (acteur et date) est persisté; chaque événement de domaine est enregistré dans la table `journal_evenement` et publié comme événement Spring. |
| **Modifiabilité** | Ports et adaptateurs : remplacer PostgreSQL, le fournisseur météo, le serveur SMTP ou le fournisseur de cartes ne modifie qu'un adaptateur (section 7). |

### 4.3 Concurrence et déploiement

**Style choisi : application monopage (SPA) avec une API REST sans état métier côté client.** L'interface Angular
est téléchargée une fois puis échange du JSON avec le backend. Justification :

* **Contrainte technique** du cahier des charges (Angular + TypeScript, Kotlin + Spring Boot) : une SPA est le style
  naturel d'Angular, et l'API REST reflète directement les commandes et requêtes de la couche application.
* **Concurrence côté serveur, simple côté client** : toutes les règles métier et les décisions de concurrence
  (places, liste d'attente) sont prises par le backend, dans des transactions; le client n'est qu'une vue. Plusieurs
  utilisateurs peuvent donc agir en même temps sans incohérence, et un client modifié ne peut pas contourner les règles.
* **Expérience utilisateur** : navigation sans rechargement, messages immédiats, carte interactive.
* **Même origine** : nginx sert l'interface et relaie `/api` vers le backend; le cookie de session et le jeton CSRF
  restent donc *same-site*, sans configuration CORS.
* **Tâches de fond** : le planificateur s'exécute dans le processus du backend (`@Scheduled`) et appelle les mêmes
  cas d'utilisation que l'interface, sous le même verrou.

```mermaid
flowchart LR
    U(["Navigateur<br/>(utilisateur)"])
    subgraph Hote["Docker Compose (docker compose up)"]
        F["frontend<br/>nginx 1.27 + Angular<br/>:80 → hôte :4200"]
        B["backend<br/>Spring Boot · JRE 21<br/>:8080"]
        P[("postgres<br/>PostgreSQL 16<br/>:5432 · volume donnees-carhms")]
        M["mailpit<br/>SMTP :1025 · web :8025"]
    end
    OM["api.open-meteo.com<br/>(prévisions)"]
    OSM["tile.openstreetmap.org<br/>(tuiles de la carte)"]
    U -- "HTTP :4200 (pages, /api)" --> F
    F -- "HTTP /api (proxy)" --> B
    B -- "JDBC" --> P
    B -- "SMTP" --> M
    B -- "HTTPS (délai 5 s)" --> OM
    U -- "HTTP :8025 (courriels)" --> M
    U -- "HTTPS" --> OSM
```

Les données de la CCN sont incluses dans l'image du backend (réplication, I4). Les variables `CARHMS_*` de
`docker-compose.yml` configurent la base, le SMTP et l'adresse du service météo (`CARHMS_METEO_URL`, utilisée pour
la démonstration d'indisponibilité).

## 5. Conception de l'expérience utilisateur

### 5.1 Maquette filaire

La maquette montre le gabarit commun (barre de navigation selon le rôle, bandeau de messages) et les deux vues
principales. Les autres vues (connexion, adhésion, mes inscriptions, profil, création, gestion, administration)
réutilisent le même gabarit avec un formulaire ou un tableau dans une carte.

![Maquette filaire](images/maquette-filaire.svg)

### 5.2 Storyboards

Les captures proviennent de l'application exécutée avec Docker Compose et les données de démonstration.

#### Connexion

```mermaid
flowchart LR
    A["① Randonnées<br/>(visiteur)"] -- "Se connecter" --> B["② Connexion<br/>courriel + mot de passe"]
    B -- "Se connecter (valide)" --> C["③ Randonnées<br/>menu du rôle + « Bienvenue »"]
    B -- "invalide" --> B2["② message « Courriel ou mot de passe invalide »"]
```

| ① Visiteur | ② Formulaire | ③ Connecté |
|---|---|---|
| ![](images/connexion-1-parcourir.jpg) | ![](images/connexion-2-formulaire.jpg) | ![](images/connexion-3-connecte.jpg) |

Une page protégée ouverte sans session (ex. *Mes inscriptions*) mène à ② puis, après la connexion, revient à la page demandée.

#### Déconnexion

```mermaid
flowchart LR
    A["① Toute vue<br/>(connecté)"] -- "Se déconnecter" --> B["② Randonnées<br/>(visiteur)"]
    B -- "page protégée" --> C["③ Connexion"]
```

| ① Connecté (bouton en haut à droite) | ② Session fermée | ③ Page protégée → connexion |
|---|---|---|
| ![](images/deconnexion-1-menu.jpg) | ![](images/deconnexion-2-anonyme.jpg) | ![](images/deconnexion-3-garde.jpg) |

#### Créer une randonnée (organisateur)

```mermaid
flowchart LR
    A["① Mes randonnées"] -- "+ Créer une randonnée" --> B["② Formulaire<br/>sentier, titre, dates, capacité,<br/>point de rencontre sur la carte"]
    B -- "Créer (accepté)" --> C["③ Mes randonnées<br/>« Randonnée créée »"]
    B -- "refusé" --> B2["② motif affiché<br/>(ex. certification insuffisante)"]
    C -- "titre" --> D["Détail de la randonnée"]
```

| ① Mes randonnées | ② Formulaire et carte | ③ Randonnée créée |
|---|---|---|
| ![](images/creer-1-gestion.jpg) | ![](images/creer-2-formulaire.jpg) | ![](images/creer-3-creee.jpg) |

#### S'inscrire à une randonnée (randonneur)

```mermaid
flowchart LR
    A["Randonnées"] -- "carte d'une randonnée" --> B["① Détail<br/>bouton « M'inscrire »"]
    B -- "M'inscrire" --> C["② Détail<br/>Confirmée ou En attente (#n)"]
    C -- "menu" --> D["③ Mes inscriptions"]
    C -. "courriel" .-> E["Confirmation (Mailpit)"]
```

| ① Détail | ② Inscription confirmée | ③ Mes inscriptions | Courriel |
|---|---|---|---|
| ![](images/inscription-1-detail.jpg) | ![](images/inscription-2-confirmee.jpg) | ![](images/inscription-3-mes-inscriptions.jpg) | ![](images/courriels-mailpit.jpg) |

#### Vues d'administration

| Randonneurs (adhésion, certification) | Rapport d'utilisation des sentiers | Tâches planifiées (déclenchement manuel) |
|---|---|---|
| ![](images/admin-randonneurs.jpg) | ![](images/admin-rapport.jpg) | ![](images/admin-taches.jpg) |

### 5.3 Correspondance entre les cas d'utilisation et l'interface

| Cas d'utilisation | Vue / action | Point d'entrée REST |
|---|---|---|
| Se connecter / Se déconnecter | Connexion; bouton « Se déconnecter » | `POST /api/auth/connexion`, `POST /api/auth/deconnexion` |
| Enregistrer un randonneur | Adhésion (code d'invitation) | `POST /api/randonneurs` |
| Mettre à jour un randonneur | Mon profil; Administration › Randonneurs | `PUT /api/randonneurs/moi`, `PUT /api/admin/randonneurs/{courriel}` |
| Parcourir les randonnées | Randonnées (filtres, carte) | `GET /api/randonnees` |
| Créer une randonnée | Créer | `POST /api/randonnees` |
| S'inscrire à une randonnée | Détail › M'inscrire | `POST /api/randonnees/{id}/inscriptions` |
| Annuler une inscription | Détail ou Mes inscriptions › Annuler | `DELETE /api/inscriptions/{id}` |
| Annuler une randonnée | Détail › Annuler la randonnée (motif) | `POST /api/randonnees/{id}/annulation` |
| Fermer une randonnée | Planificateur (chaque minute); Gestion › Fermer; Tâches | `POST /api/admin/randonnees/{id}/fermeture`, `POST /api/admin/taches/fermetures` |
| Envoyer un rappel de randonnée | Planificateur (8 h); Gestion › Rappel; Tâches | `POST /api/admin/randonnees/{id}/rappel`, `POST /api/admin/taches/rappels` |
| Générer le rapport d'utilisation des sentiers | Administration › Rapport (CSV) | `POST /api/admin/rapports/utilisation` |

## 6. Démonstration

**Vidéo de démonstration (8 min 14 s, MP4) :
<https://github.com/sie1otname/SEG3102-CAR-HMS/blob/infrastructure/docs/video/demo-livrable3.mp4>**
(fichier `docs/video/demo-livrable3.mp4` du dépôt; « View raw » pour la télécharger).

La vidéo n'a pas de narration : une carte de titre présente chaque cas d'utilisation, puis le cas est exécuté dans
l'application lancée avec `docker compose up` (Angular, Spring Boot, PostgreSQL, Mailpit). Des légendes expliquent
chaque étape et les courriels envoyés sont montrés dans Mailpit.

1. **Parcourir les randonnées** (visiteur) : filtres, carte des points de rencontre (bonus), détail public.
2. **Enregistrer un randonneur** : adhésion avec un code d'invitation; une mineure doit indiquer un tuteur légal.
3. **Se connecter** : refus d'un mauvais mot de passe, puis connexion.
4. **Mettre à jour un randonneur** : modification du profil.
5. **S'inscrire à une randonnée** : inscription confirmée, puis liste d'attente (randonnée Des Loups); courriels.
6. **Se déconnecter.**
7. **Annuler une inscription** : la place libérée est attribuée au premier de la liste d'attente; courriel de
   promotion.
8. **Créer une randonnée** (organisatrice) : refus d'une date limite invalide, choix du point de rencontre sur la
   carte (bonus), tracé du sentier et liste des participants.
9. **Annuler une randonnée** : motif, historique et courriel aux participants.
10. **Mettre à jour un randonneur (administrateur)** : certification d'organisateur, suspension d'une adhésion.
11. **Générer le rapport d'utilisation des sentiers** (CSV).
12. **Fermer une randonnée** : déclenchée manuellement depuis la page Tâches (le planificateur est désactivé pour la
    démonstration).
13. **Envoyer un rappel de randonnée** : déclenché manuellement; courriel de rappel avec l'alerte météo.
14. **Service météo injoignable** : le backend est redémarré avec `CARHMS_METEO_URL=http://meteo-invalide.local`;
    le rappel est quand même envoyé, sans l'alerte météo.

## 7. Fonctionnalité bonus : Carte de randonnée

Exigences : (1) l'itinéraire d'un sentier est affiché sur une carte, (2) l'organisateur choisit un point de rencontre
sur la carte, (3) les autres utilisateurs voient le point de rencontre et le tracé. Captures : page Randonnées
(points de rencontre) et détail d'une randonnée créée avec un point choisi.

| Randonnées : points de rencontre | Détail : tracé du sentier et point de rencontre |
|---|---|
| ![](images/bonus-1-parcourir-carte.jpg) | ![](images/bonus-2-detail-carte.jpg) |

Modifications de la conception, chacune avec sa justification :

| # | Modification | Où | Justification |
|---|---|---|---|
| B1 | Objet-valeur **`PointRencontre`** (latitude, longitude, distance par la formule de haversine) et attribut facultatif `Randonnee.pointRencontre`. | `domain.randonnees` | Le point de rencontre est une donnée métier de la randonnée, sans identité propre : un objet-valeur dans l'agrégat. Il est propre au sous-domaine Randonnées (référence au sentier par identifiant seulement, D2), et ne dépend d'aucun fournisseur de cartes. Facultatif pour les randonnées existantes. |
| B2 | Règle : le point choisi doit être à **moins de 15 km** du départ du sentier; sans choix, le **départ du sentier** de la CCN est retenu. Vérifiée par `RandonneesFacadeImpl.creerRandonnee` avant toute création. | Domaine | Évite un point saisi par erreur loin du parc; le randonneur a toujours un point de rencontre. |
| B3 | `RandonneeFactory.creerRandonnee` et `RandonneesFacade.creerRandonnee` reçoivent le point; `CreateHikeDto` reçoit `rencontreLat`/`rencontreLon` (facultatifs, les deux ou aucun). | Domaine et application | La commande `createHike` du livrable 1 transporte la nouvelle donnée; les appels existants restent valides (valeurs par défaut). |
| B4 | **Contrat `createHike` mis à jour** : postcondition et précondition sur le point de rencontre, 4 nouveaux scénarios (point conservé, départ du sentier par défaut, point trop éloigné, coordonnées invalides). | `src/test/resources/contracts/CreateHike.feature` | Exigence du bonus; les 93 scénarios réussissent. |
| B5 | `HikeSummaryDto` et `HikeDetailsDto` exposent le point de rencontre (ou le départ du sentier); le rappel indique le point de rencontre. | Application | Les autres utilisateurs voient le point (exigence 3) sans appel supplémentaire. |
| B6 | Interface **`ServiceDonneesCcn`** (`application.services`) et requête `ConsulterTraceSentier`; adaptateur `ServiceDonneesCcnReplique` qui lit le tracé répliqué; point d'entrée public `GET /api/sentiers/{id}/trace`. | Application et infrastructure | Le tracé vient des données publiées par la CCN, comme les autres informations des sentiers; l'origine (réplication ou API ArcGIS) peut changer sans toucher à l'application. |
| B7 | Colonnes `rencontre_latitude` et `rencontre_longitude` de `randonnee` (mise à jour automatique du schéma). | Persistance | Persistance du nouvel attribut, conversion dans `DepotRandonneesJpa`. |
| B8 | **Port cartographique** `CarteService` (interface `Carte` : afficher un tracé, des marqueurs, un point; clic) et **adaptateur** `CarteLeaflet` (Leaflet + tuiles OpenStreetMap), lié dans `app.config.ts`; composant réutilisable `app-carte`. | `frontend/src/app/carte` | Le service de cartographie est hors des couches domaine et application : remplacer le fournisseur (ex. Google Maps, MapLibre) ne change que `carte-leaflet.ts` et une ligne de configuration; les vues ne connaissent que le port. |
| B9 | Vues : carte des points de rencontre (Randonnées), tracé et point (Détail), sélection par clic avec retour au départ du sentier (Créer). | `frontend/src/app/pages` | Les trois exigences du bonus. |

## 8. Déclaration d'utilisation de l'IA générative

**Outil utilisé** : Claude (Anthropic).

**Utilisation** : j'ai utilisé Claude comme outil d'assistance au développement, principalement pour générer
certaines portions de code répétitives, du code de liaison entre les différents composants et certaines
configurations techniques. Je l'ai également utilisé pour m'assister dans la génération des tests d'intégration,
des diagrammes Mermaid, de la maquette filaire et dans la rédaction de la documentation. Enfin, Claude a réalisé
la vidéo de démonstration à partir des scénarios de test que j'ai personnellement conçus.

**Contribution personnelle et vérification** : j'ai réalisé la majeure partie de l'implémentation du système,
notamment le développement de l'infrastructure et la conception des scénarios de test. La validation du système a
porté sur les 106 tests automatisés (`./gradlew test`), le fonctionnement des cas d'utilisation de bout en bout
(`docker compose up`), les règles d'autorisation et le comportement du système lorsque le service météorologique
est injoignable.

**Responsabilité** : j'assume l'entière responsabilité du contenu remis. Aucune donnée personnelle réelle n'a été
utilisée. Les comptes de démonstration sont fictifs.

## 9. Références

1. K. Kalala, *CAR-Req-01 — Système de gestion des événements de randonnée du Cairn : document des exigences
   initiales*, SEG 3102/3502, Université d'Ottawa, automne 2026.
2. *Livrable 3 : Infrastructure et système complet*, énoncé du projet SEG 3502, automne 2026.
3. S. S. Traore, *CAR-HMS — Livrable 2 : Domaine*, branche `domain` du dépôt
   [`sie1otname/SEG3102-CAR-HMS`](https://github.com/sie1otname/SEG3102-CAR-HMS/tree/domain), décembre 2026.
4. SEG3102-Fall2026, *auction-system-spring-mvc* (exemple d'infrastructure, de persistance et de sécurité),
   https://github.com/SEG3102-Fall2026/auction-system-spring-mvc.
5. Commission de la capitale nationale, *NCC Paths and Trails* (ArcGIS Feature Service, données ouvertes),
   https://services2.arcgis.com/WLyMuW006nKOfa5Z/ArcGIS/rest/services/NCC_Paths_and_Trails/FeatureServer.
6. Open-Meteo, *Weather Forecast API*, https://open-meteo.com/en/docs.
7. R. C. Martin, *Clean Architecture: A Craftsman's Guide to Software Structure and Design*, Prentice Hall, 2017.
8. Spring, *Spring Boot 3.4*, *Spring Security* (authentification par formulaire, CSRF pour les SPA) et
   *Spring Data JPA*, https://docs.spring.io.
9. Angular, *Angular 20 documentation* (composants autonomes, signaux, routeur, HttpClient), https://angular.dev.
10. Leaflet, *Leaflet 1.9 API reference*, https://leafletjs.com; OpenStreetMap, *Tile Usage Policy*,
    https://operations.osmfoundation.org/policies/tiles.
11. Docker, *Compose file reference*, https://docs.docker.com/compose; Mailpit, https://mailpit.axllent.org.
12. Mermaid, *Flowcharts*, https://mermaid.js.org.
