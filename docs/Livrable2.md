<div align="center">

# CAR-HMS — Système de gestion des événements de randonnée du Cairn

## Livrable 2 : Domaine

**Équipe : Sie Samuel Traore** (équipe d'un seul membre)

| | |
|---|---|
| **Produit / projet** | CAR-HMS — Club de randonnée Cairn |
| **Cours** | SEG 3502 — Architecture et conception logicielle, automne 2026 |
| **Professeur** | Kalonji Kalala |
| **Livrable** | 2 — Domaine |
| **Date** | 5 décembre 2026 |
| **Membre** | Sie Samuel Traore — n° d'étudiant 300445506 — GitHub : [`sie1otname`](https://github.com/sie1otname) |
| **Dépôt / branche** | [`sie1otname/SEG3102-CAR-HMS`](https://github.com/sie1otname/SEG3102-CAR-HMS/tree/domain), branche `domain` |

</div>

---

## Table des matières

1. [Sommaire exécutif](#1-sommaire-exécutif)
2. [Description de l'équipe et des rôles](#2-description-de-léquipe-et-des-rôles)
3. [Hypothèses et décisions de conception](#3-hypothèses-et-décisions-de-conception)
4. [Modèle du domaine](#4-modèle-du-domaine)
5. [Réalisations de cas d'utilisation](#5-réalisations-de-cas-dutilisation)
6. [Code, contrats exécutables et intégration continue](#6-code-contrats-exécutables-et-intégration-continue)
7. [Déclaration d'utilisation de l'IA générative](#7-déclaration-dutilisation-de-lia-générative)
8. [Références](#8-références)

---

## 1. Sommaire exécutif

**Objet.** Ce document présente la conception tactique du domaine du CAR-HMS : le modèle du domaine de chacun des
sept sous-domaines identifiés au livrable 1 et la réalisation, sous forme de collaborations d'objets du domaine, des
neuf cas d'utilisation dont les commandes ont été spécifiées au livrable 1.
**Lecteurs visés.** L'enseignant et les correcteurs du cours, ainsi que l'équipe de maintenance de Rio Valden.
**Résumé.** Chaque sous-domaine est modélisé en agrégats (entités, objets-valeurs, événements de domaine, fabriques,
dépôts, services) exposés par une façade; chaque cas d'utilisation est réalisé par une classe de la couche application
qui orchestre ces façades. L'implémentation Kotlin reflète ces diagrammes et est vérifiée par 89 scénarios Cucumber
exécutés avec `./gradlew test`, localement et dans GitHub Actions.

## 2. Description de l'équipe et des rôles

| Membre | N° d'étudiant | GitHub | Tâches réalisées pour ce livrable | Part du travail |
|---|---|---|---|---|
| Sie Samuel Traore | 300445506 | `sie1otname` | Révision des sous-domaines, cas d'utilisation et contrats du livrable 1; modèle du domaine (7 diagrammes de classes); réalisations de niveau 1 et 2 (9 cas d'utilisation); implémentation Kotlin du domaine et de la couche application; stubs, définitions d'étapes et contrats Cucumber; workflow GitHub Actions; rédaction du document | 100 % |

L'équipe ne compte qu'un seul membre : toutes les tâches lui ont donc été attribuées. Aucun autre étudiant n'a
participé à la conception, au code ou à la rédaction de ce livrable (voir l'historique des commits du dépôt).

## 3. Hypothèses et décisions de conception

Les hypothèses A1 à A12 du livrable 1 restent valides. Les éléments suivants ont été ajoutés ou précisés pendant la
conception tactique; toute décision des diagrammes qui ne découle pas directement des exigences ou des contrats est
listée ici.

### 3.1 Hypothèses

| # | Hypothèse |
|---|---|
| H1 | La consultation des randonnées (Parcourir) retourne les randonnées **à venir** dont le statut est OUVERTE **ou COMPLETE** : une randonnée complète reste visible et accepte des inscriptions en liste d'attente jusqu'à sa fermeture (décision B1 du livrable 1). |
| H2 | Une inscription n'est possible que si la randonnée est OUVERTE ou COMPLETE **et** que sa date limite n'est pas atteinte. La même règle s'applique à l'annulation d'une inscription (« aucune inscription ni annulation n'est acceptée » après la fermeture). |
| H3 | La règle « niveau d'habileté ou un niveau au-dessus » compare les rangs des deux échelles : DEBUTANT=1 ↔ FACILE=1, INTERMEDIAIRE=2 ↔ MODERE=2, AVANCE=3 ↔ DIFFICILE=3, EXPERT=4 ↔ TRES_DIFFICILE=4; une randonnée est admissible si `difficulté.rang ≤ niveau.rang + 1`. |
| H4 | Saisons d'ouverture de la CCN : **été** = mai à octobre, **hiver** = novembre à avril, **toute l'année** = toujours. |
| H5 | La date limite d'inscription doit précéder le début de la randonnée d'**au plus 14 jours** (bornes incluses) et ne peut pas être postérieure au début. La randonnée et sa date limite doivent être dans le futur au moment de la création. |
| H6 | La place libérée par l'annulation d'une inscription **confirmée** est attribuée au premier randonneur en liste d'attente (ordre de l'horodatage, stable en cas d'égalité). L'annulation d'une inscription en liste d'attente ne libère aucune place. Si aucune inscription n'est promue, une randonnée COMPLETE redevient OUVERTE. |
| H7 | Le randonneur qui prend la dernière place (ou qui libère une place) est consigné comme acteur du passage à COMPLETE (ou du retour à OUVERTE). Les transitions automatiques (fermeture, terminée) ont pour acteur `SYSTEME`. |
| H8 | Le randonneur modifie seul ses informations personnelles (nom, téléphone, adresse, niveau); l'administrateur modifie seul le statut d'adhésion et la certification de chef. Un administrateur n'est pas nécessairement un randonneur : il existe dans le sous-domaine Authentification avec le rôle ADMINISTRATEUR. |
| H9 | Le code d'invitation est émis par un processus externe (gestion des adhésions hors portée); le CAR-HMS conserve seulement les codes valides et les marque comme utilisés. Un code ne sert qu'une fois. |
| H10 | L'enregistrement d'un randonneur crée aussi son compte de connexion (courriel + mot de passe d'au moins 8 caractères, rôle RANDONNEUR) : le DTO `RegisterHikerDto` reçoit donc un champ `motDePasse`. |
| H11 | Le rappel est envoyé la veille de la randonnée aux seules inscriptions CONFIRMEE. Les prévisions sont demandées pour le point de départ du sentier; un avertissement est ajouté s'il est prévu de la pluie ou de la neige. Une erreur du service météo n'empêche pas le rappel. |
| H12 | Un échec d'envoi de courriel n'annule pas la commande métier déjà effectuée : la notification est conservée avec le statut ECHEC_ENVOI pour être retentée (décision B5 du livrable 1). |
| H13 | Un randonneur mineur (moins de 18 ans à la date d'enregistrement) doit fournir le nom de son tuteur légal; une date de naissance future est invalide. |

### 3.2 Décisions de conception

| # | Décision | Justification |
|---|---|---|
| D1 | **Noyau partagé** `domain.commun` : `Difficulte`, `NiveauHabilete`, `RacineAgregat`, `EvenementDomaine`, `EmetteurEvenements`, exceptions du domaine. | Les échelles de difficulté et de niveau sont utilisées par Sentiers, Randonnées, Randonneurs et Inscriptions; les dupliquer créerait des traductions inutiles. |
| D2 | Les agrégats se référencent **uniquement par identifiant** : `Randonnee.sentierId`, `Randonnee.organisateurId`, `Inscription.randonneeId`, `Inscription.randonneurId`, `CodeInvitation.utilisePar`. | Règle des agrégats DDD : chaque agrégat est une frontière de cohérence enregistrée par son propre dépôt. |
| D3 | **Inscription est un agrégat distinct** de Randonnee (sous-domaine Inscriptions). La randonnée garde sa capacité et son statut; la façade Inscriptions décide CONFIRMEE / EN_ATTENTE et signale à l'application que la randonnée est devenue complète. | Évite un agrégat Randonnee géant et les conflits de concurrence entre inscriptions; respecte le découpage en sous-domaines du livrable 1. |
| D4 | L'historique des statuts (`ChangementStatut`) est un objet-valeur **à l'intérieur** de l'agrégat Randonnee (agrégation UML). | Exigence « enregistrer l'utilisateur qui a effectué chaque étape » : l'historique n'a pas d'identité propre et change avec la randonnée. |
| D5 | La difficulté d'une randonnée est **copiée** depuis son sentier à la création. | Les données de la CCN peuvent changer; la randonnée doit conserver la difficulté validée lors de sa création. |
| D6 | Chaque racine d'agrégat **enregistre** ses événements de domaine lors d'un changement d'état; la façade les **retire et les émet** par `EmetteurEvenements` après `save`. | Un événement n'est émis que si le changement est enregistré; chaque postcondition de changement d'état correspond à un événement. |
| D7 | Les créations passent par une méthode `creer(...)` de la racine (invariants + événement de création); la **fabrique** (interface) attribue l'identifiant et délègue à `creer`. Le constructeur primaire sert à la reconstitution par les dépôts. | Les fabriques sont des interfaces au livrable 2 (stubs dans les tests) : les règles métier doivent rester dans le domaine. |
| D8 | Les **courriels** et la **météo** sont des services extérieurs au domaine : interfaces `ServiceCourriel` et `ServiceMeteo` dans `application.services`. Le sous-domaine Communications rédige et conserve les notifications; la classe `Notificateur` de la couche application les envoie. | Consigne du livrable; le domaine ne dépend d'aucun service technique. |
| D9 | Les DTO du livrable 1 utilisent maintenant des types `java.time` (`LocalDate`, `LocalDateTime`) au lieu de chaînes; `UpdateHikerDto` reçoit `acteur` (utilisateur connecté), `BrowseHikesDto` reçoit `courriel` (randonneur connecté, facultatif). | Validation des dates à la frontière et contrôle des autorisations dans la réalisation. |
| D10 | `ParcourirRandonnees.browseHikes` retourne `List<HikeSummaryDto>` au lieu de `Boolean`. | C'est une requête : elle doit retourner les randonnées, le sentier, l'organisateur et les places restantes. |
| D11 | Les commandes retournent `true` si elles sont acceptées et `false` si une `ExceptionDomaine` est levée; toutes les vérifications ont lieu avant le premier changement d'état. | Conserve les interfaces du livrable 1; une commande refusée ne modifie rien et n'émet aucun événement (vérifié par les contrats). |
| D12 | Le temps est injecté (`java.time.Clock`) dans chaque réalisation. | Rend les règles temporelles (date limite, veille de la randonnée) testables de façon déterministe. |
| D13 | Le domaine n'utilise aucun cadriciel (Kotlin pur, sans Spring). Spring Boot sera ajouté au livrable 3 pour les adaptateurs (dépôts JPA, contrôleurs REST). | Isolation du domaine (architecture hexagonale); compilation et tests plus rapides. |
| D14 | Les contrats Cucumber du livrable 1 (scénarios génériques « préconditions respectées ») ont été **réécrits** avec des données concrètes : chaque précondition non respectée est un exemple d'un `Plan du scénario`, et chaque postcondition est vérifiée (état, historique, événements, courriels). | Rendre les contrats exécutables et vérifiables (89 scénarios). |

## 4. Modèle du domaine

### 4.1 Vue d'ensemble

Les sous-domaines du livrable 1 sont conservés (Randonnées et Inscriptions : cœur; Randonneurs, Sentiers, Rapports :
support; Communications et Authentification : génériques). Chaque sous-domaine est un paquetage
`seg3102.carhms.domain.<sous-domaine>` découpé en `entites`, `objetsvaleurs`, `evenements`, `fabriques`, `depots`,
`services` et `facade`. Le schéma ci-dessous montre les agrégats et leurs **références par id** entre sous-domaines.

```mermaid
flowchart LR
    subgraph SEN["Sentiers (support)"]
        S[Sentier]
    end
    subgraph RDR["Randonneurs (support)"]
        R[Randonneur]
        C[CodeInvitation]
    end
    subgraph RAN["Randonnées (cœur)"]
        H[Randonnee]
    end
    subgraph INS["Inscriptions (cœur)"]
        I[Inscription]
    end
    subgraph AUT["Authentification (générique)"]
        U[Utilisateur]
    end
    subgraph COM["Communications (générique)"]
        N[Notification]
    end
    subgraph RAP["Rapports (support)"]
        P[RapportUtilisationSentier]
    end
    H -- "sentierId" --> S
    H -- "organisateurId" --> R
    I -- "randonneeId" --> H
    I -- "randonneurId" --> R
    C -- "utilisePar" --> R
    U -. "même courriel" .- R
    N -. "destinataire (courriel)" .- R
    P -- "sentierId" --> S
```

**Légende des diagrammes de classes.** Le stéréotype indique la classification de chaque concept :
`«entité racine»` (entité racine d'agrégat), `«entité»`, `«objet-valeur»`, `«énumération»`. Une agrégation UML
(losange vide) relie les éléments **d'un même agrégat**; un attribut `xxxId` (ou un ensemble d'ids) remplace une
association vers un concept d'un **autre agrégat**. Les multiplicités sont indiquées sur chaque association.

### 4.2 Sous-domaine Randonnées (cœur)

```mermaid
classDiagram
    direction LR
    class Randonnee {
        <<entité racine>>
        id : RandonneeId
        titre : String
        description : String
        sentierId : SentierId
        organisateurId : RandonneurId
        debut : LocalDateTime
        duree : Duration
        dateLimite : LocalDateTime
        capacite : Int
        difficulte : Difficulte
        statut : StatutRandonnee
        motifAnnulation : String [0..1]
        accepteInscriptions(maintenant) Boolean
        marquerComplete(acteur, maintenant)
        rouvrir(acteur, maintenant)
        fermer(maintenant)
        annuler(motif, acteur, maintenant)
        terminer(maintenant)
        creer(...)$ Randonnee
    }
    class ChangementStatut {
        <<objet-valeur>>
        statut : StatutRandonnee
        survenuLe : LocalDateTime
        acteur : String
    }
    class StatutRandonnee {
        <<énumération>>
        OUVERTE
        COMPLETE
        FERMEE
        ANNULEE
        TERMINEE
    }
    class Difficulte {
        <<énumération · noyau partagé>>
        FACILE
        MODERE
        DIFFICILE
        TRES_DIFFICILE
    }
    class CritereRecherche {
        <<objet-valeur>>
        sentierIds : Set~SentierId~ [0..1]
        date : LocalDate [0..1]
        difficulte : Difficulte [0..1]
    }
    Randonnee "1" o-- "1..*" ChangementStatut : historique
    Randonnee --> "1" StatutRandonnee : statut
    Randonnee --> "1" Difficulte : difficulte
    ChangementStatut --> "1" StatutRandonnee
    CritereRecherche --> "0..1" Difficulte
```

| Élément | Classes |
|---|---|
| Agrégat | **Randonnee** (racine) + historique de `ChangementStatut` |
| Événements de domaine | `RandonneeCreee`, `RandonneeDevenueComplete`, `RandonneeRouverte`, `RandonneeFermee`, `RandonneeAnnulee`, `RandonneeTerminee` |
| Fabrique / dépôt | `RandonneeFactory` (attribue l'id), `RandonneeRepository` (`findById`, `findByStatutIn`, `save`) |
| Service de domaine | `PolitiquePlanification` (début et date limite dans le futur) |
| Façade | `RandonneesFacade` / `RandonneesFacadeImpl` |

### 4.3 Sous-domaine Inscriptions (cœur)

```mermaid
classDiagram
    direction LR
    class Inscription {
        <<entité racine>>
        id : InscriptionId
        randonneeId : RandonneeId
        randonneurId : RandonneurId
        horodatage : LocalDateTime
        statut : StatutInscription
        estActive : Boolean
        annuler(maintenant)
        promouvoir(maintenant)
        creer(...)$ Inscription
    }
    class StatutInscription {
        <<énumération>>
        CONFIRMEE
        EN_ATTENTE
        ANNULEE
    }
    class ResultatInscription {
        <<objet-valeur>>
        inscriptionId : InscriptionId
        statut : StatutInscription
        positionAttente : Int [0..1]
        randonneeComplete : Boolean
    }
    class ResultatAnnulation {
        <<objet-valeur>>
        randonneeId : RandonneeId
        placeLiberee : Boolean
        randonneurPromuId : RandonneurId [0..1]
    }
    class GestionnaireListeAttente {
        <<service de domaine>>
        statutPourNouvelle(inscriptions, capacite) StatutInscription
        listeAttente(inscriptions) List~Inscription~
        premierEnAttente(inscriptions) Inscription
    }
    class PolitiqueNiveau {
        <<service de domaine>>
        estAdmissible(niveau, difficulte) Boolean
    }
    Inscription --> "1" StatutInscription : statut
    ResultatInscription --> "1" StatutInscription
    GestionnaireListeAttente ..> "0..*" Inscription : ordonne (FIFO)
```

| Élément | Classes |
|---|---|
| Agrégat | **Inscription** (racine seule); la liste d'attente est dérivée des inscriptions EN_ATTENTE d'une randonnée, triées par horodatage |
| Événements de domaine | `InscriptionConfirmee`, `InscriptionMiseEnAttente(position)`, `InscriptionAnnulee`, `InscriptionPromue` |
| Fabrique / dépôt | `InscriptionFactory`, `InscriptionRepository` (`findById`, `findByRandonnee` dans l'ordre d'arrivée, `save`) |
| Services de domaine | `GestionnaireListeAttente`, `PolitiqueNiveau` |
| Façade | `InscriptionsFacade` / `InscriptionsFacadeImpl` |

### 4.4 Sous-domaine Randonneurs (support)

```mermaid
classDiagram
    direction LR
    class Randonneur {
        <<entité racine>>
        id : RandonneurId
        courriel : Courriel
        nom : String
        telephone : String
        dateNaissance : LocalDate
        niveau : NiveauHabilete
        estOrganisateur : Boolean
        peutDiriger(difficulte, date) Boolean
        mettreAJourProfil(nom, tel, adresse, niveau, maintenant)
        changerStatutAdhesion(statut, acteur, maintenant)
        certifierOrganisateur(cert, acteur, maintenant)
        creer(...)$ Randonneur
    }
    class Courriel {
        <<objet-valeur>>
        valeur : String
    }
    class Adresse {
        <<objet-valeur>>
        valeur : String
    }
    class ContactUrgence {
        <<objet-valeur>>
        nom : String
        telephone : String
    }
    class Adhesion {
        <<objet-valeur>>
        statut : StatutAdhesion
        depuis : LocalDate
        estActive : Boolean
    }
    class StatutAdhesion {
        <<énumération>>
        ACTIVE
        EXPIREE
        SUSPENDUE
    }
    class Decharge {
        <<objet-valeur>>
        accepteeLe : LocalDate
        tuteurLegal : String [0..1]
    }
    class CertificationChef {
        <<objet-valeur>>
        numero : String
        delivreeLe : LocalDate
        expireLe : LocalDate
        niveauOrganisateur : Difficulte
        estValideLe(date) Boolean
    }
    class NiveauHabilete {
        <<énumération · noyau partagé>>
        DEBUTANT
        INTERMEDIAIRE
        AVANCE
        EXPERT
    }
    class CodeInvitation {
        <<entité racine>>
        code : String
        utilisePar : RandonneurId [0..1]
        estUtilise : Boolean
        utiliser(randonneurId, maintenant)
    }
    Randonneur "1" o-- "1" Courriel : courriel
    Randonneur "1" o-- "1" Adresse : adresse
    Randonneur "1" o-- "1" ContactUrgence : contactUrgence
    Randonneur "1" o-- "1" Adhesion : adhesion
    Randonneur "1" o-- "1" Decharge : decharge
    Randonneur "1" o-- "0..1" CertificationChef : certification
    Randonneur --> "1" NiveauHabilete : niveau
    Adhesion --> "1" StatutAdhesion
```

| Élément | Classes |
|---|---|
| Agrégats | **Randonneur** (racine; un randonneur avec une `CertificationChef` est un organisateur) et **CodeInvitation** (racine; référence le randonneur qui l'a utilisé par id) |
| Événements de domaine | `RandonneurEnregistre`, `CodeInvitationUtilise`, `ProfilRandonneurModifie`, `StatutAdhesionModifie`, `OrganisateurCertifie` |
| Fabrique / dépôts | `RandonneurFactory`, `RandonneurRepository` (`findById`, `findByCourriel`, `existsByCourriel`, `save`), `CodeInvitationRepository` |
| Service de domaine | `PolitiqueDecharge` (décharge acceptée; tuteur légal si moins de 18 ans) |
| Façade | `RandonneursFacade` / `RandonneursFacadeImpl` (+ objet-valeur d'entrée `DemandeEnregistrement`) |

### 4.5 Sous-domaine Sentiers (support)

```mermaid
classDiagram
    direction LR
    class Sentier {
        <<entité racine>>
        id : SentierId (identifiant CCN)
        nom : String
        type : String
        surface : String
        difficulte : Difficulte
        secteur : String
        zone : String
        stationnement : Boolean
        randonneePermise : Boolean
    }
    class Saison {
        <<énumération>>
        TOUTE_ANNEE
        ETE
        HIVER
        couvre(date) Boolean
    }
    class Coordonnees {
        <<objet-valeur>>
        latitude : Double
        longitude : Double
    }
    class VerificateurPlanification {
        <<service de domaine>>
        verifier(sentier, date)
    }
    Sentier --> "1" Saison : saison
    Sentier "1" o-- "1" Coordonnees : pointDepart
    VerificateurPlanification ..> Sentier
```

| Élément | Classes |
|---|---|
| Agrégat | **Sentier** (racine, lecture seule : les données sont publiées par la CCN) |
| Événements / fabrique | aucun : le CAR-HMS ne crée ni ne modifie de sentier |
| Dépôt | `SentierRepository` (`findById`, `findByNomContenant`) — alimenté par les données de la CCN au livrable 3 |
| Service de domaine | `VerificateurPlanification` (randonnée permise et sentier ouvert à la date) |
| Façade | `SentiersFacade` / `SentiersFacadeImpl` |

### 4.6 Sous-domaine Communications (générique)

```mermaid
classDiagram
    direction LR
    class Notification {
        <<entité racine>>
        id : NotificationId
        destinataire : String
        type : TypeNotification
        sujet : String
        corps : String
        creeLe : LocalDateTime
        statut : StatutNotification
        signalerEchec(maintenant)
        creer(...)$ Notification
    }
    class TypeNotification {
        <<énumération>>
        CONFIRMATION_INSCRIPTION
        MISE_EN_ATTENTE
        PROMOTION
        ANNULATION_RANDONNEE
        RAPPEL
    }
    class StatutNotification {
        <<énumération>>
        PREPAREE
        ECHEC_ENVOI
    }
    class ContenuMessage {
        <<objet-valeur>>
        titreRandonnee : String
        debut : LocalDateTime
        nomSentier : String
        pointDepart : String [0..1]
        positionAttente : Int [0..1]
        motif : String [0..1]
        avertissementMeteo : String [0..1]
    }
    class RedacteurMessages {
        <<service de domaine>>
        rediger(type, contenu) (sujet, corps)
    }
    Notification --> "1" TypeNotification
    Notification --> "1" StatutNotification
    RedacteurMessages ..> ContenuMessage
```

| Élément | Classes |
|---|---|
| Agrégat | **Notification** (racine) |
| Événements de domaine | `NotificationPreparee`, `EnvoiNotificationEchoue` |
| Fabrique / dépôt | `NotificationFactory`, `NotificationRepository` |
| Service de domaine | `RedacteurMessages` |
| Façade | `CommunicationsFacade` / `CommunicationsFacadeImpl` |
| Service externe (application) | `ServiceCourriel` (envoi), utilisé par `Notificateur` |

### 4.7 Sous-domaine Authentification (générique)

```mermaid
classDiagram
    direction LR
    class Utilisateur {
        <<entité racine>>
        id : UtilisateurId
        courriel : String
        motDePasseHache : String
        aLeRole(role) Boolean
        creer(...)$ Utilisateur
    }
    class Role {
        <<énumération>>
        RANDONNEUR
        ADMINISTRATEUR
    }
    Utilisateur --> "1..*" Role : roles
```

| Élément | Classes |
|---|---|
| Agrégat | **Utilisateur** (racine) |
| Événement de domaine | `CompteUtilisateurCree` |
| Fabrique / dépôt | `UtilisateurFactory` (attribue l'id et hache le mot de passe), `UtilisateurRepository` |
| Façade | `AuthentificationFacade` (`compteExiste`, `creerCompte`, `estAdministrateur`) — les cas Se connecter / Se déconnecter seront réalisés avec Spring Security au livrable 3 |

### 4.8 Sous-domaine Rapports (support)

```mermaid
classDiagram
    direction LR
    class RapportUtilisationSentier {
        <<objet-valeur>>
        sentierId : SentierId
        nombreRandonnees : Int
        nombreParticipants : Int
        nombreAnnulees : Int
    }
    class Periode {
        <<objet-valeur>>
        debut : LocalDate
        fin : LocalDate
        contient(date) Boolean
    }
    class DonneesRandonnee {
        <<objet-valeur>>
        date : LocalDate
        annulee : Boolean
        participants : Int
    }
    class CalculateurRapport {
        <<service de domaine>>
        calculer(sentierId, periode, randonnees) RapportUtilisationSentier
    }
    RapportUtilisationSentier "1" o-- "1" Periode : periode
    CalculateurRapport ..> "0..*" DonneesRandonnee
    CalculateurRapport ..> RapportUtilisationSentier : produit
```

Le rapport est un objet-valeur calculé à la demande (aucune persistance, aucun événement). La façade
`RapportsFacade` expose `genererRapport`; la réalisation du cas Générer le rapport n'est pas demandée à ce livrable.

## 5. Réalisations de cas d'utilisation

### 5.0 Conventions

* **Niveau 1** : la classe d'application du cas d'utilisation (`application.usecases.implementation`) reçoit la
  commande et collabore avec les **façades** des sous-domaines et les services externes (`application.services`).
* **Niveau 2** : chaque appel de façade du niveau 1 est détaillé avec les éléments de son sous-domaine : racines
  d'agrégat, objets-valeurs, **fabriques** (création), **dépôts** (récupération et enregistrement), services de
  domaine et **émission des événements de domaine** (`EmetteurEvenements`) pour chaque changement d'état.
* Toute violation d'une précondition lève une `ExceptionDomaine` (`ViolationRegleMetier` ou `ElementIntrouvable`)
  **avant** le premier changement d'état; la réalisation retourne alors `false` (non répété dans chaque diagramme).
* `maintenant` est obtenu de l'horloge injectée (`Clock`). Les noms correspondent exactement au code.
* Les cas Se connecter, Se déconnecter et Générer le rapport d'utilisation des sentiers ne sont pas réalisés ici.

#### Opérations communes (niveau 2, réutilisées par plusieurs cas)

**N-1. Notifier un randonneur** — `Notificateur.notifier(destinataire, type, contenu, maintenant)` (couche
application) : la notification est rédigée et conservée par le sous-domaine Communications, puis envoyée par le
service externe de courriel. Un échec d'envoi est journalisé sans annuler la commande (H12).

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>Notificateur
    box rgb(253,240,230) Sous-domaine Communications
    participant CF as «façade»<br/>CommunicationsFacade
    participant RM as «service»<br/>RedacteurMessages
    participant NF as «fabrique»<br/>NotificationFactory
    participant N as «entité racine»<br/>n: Notification
    participant NR as «dépôt»<br/>NotificationRepository
    end
    participant E as «stub/infra»<br/>EmetteurEvenements
    participant SC as «service externe»<br/>ServiceCourriel

    App->>CF: preparerNotification(destinataire, type,<br/>contenu, maintenant)
    CF->>RM: rediger(type, contenu)
    RM-->>CF: (sujet, corps)
    CF->>NF: creerNotification(destinataire, type, sujet,<br/>corps, maintenant)
    NF->>N: «create» Notification.creer(id, destinataire,<br/>type, sujet, corps, maintenant)
    Note over N: statut = PREPAREE<br/>événement enregistré : NotificationPreparee
    NF-->>CF: n
    CF->>NR: save(n)
    CF->>N: retirerEvenements()
    N-->>CF: [NotificationPreparee]
    CF->>E: emettre(NotificationPreparee)
    CF-->>App: n
    App->>SC: envoyer(n.destinataire, n.sujet, n.corps)
    opt le service de courriel lève une exception
        App->>CF: signalerEchecEnvoi(n.id, maintenant)
        CF->>NR: findById(n.id)
        NR-->>CF: n
        CF->>N: signalerEchec(maintenant)
        Note over N: statut = ECHEC_ENVOI<br/>événement : EnvoiNotificationEchoue
        CF->>NR: save(n)
        CF->>E: emettre(EnvoiNotificationEchoue)
    end
```

**N-2. Vérifier un randonneur actif** — `RandonneursFacade.verifierAdhesionActive(courriel)`. Les opérations de
lecture `trouverParCourriel(courriel)` / `trouverParId(id)` se limitent à l'appel du dépôt (étapes 1–2) et
`SentiersFacade.trouverSentier(id)` à `SentierRepository.findById(id)`.

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»
    box rgb(232,240,254) Sous-domaine Randonneurs
    participant RF as «façade»<br/>RandonneursFacade
    participant RR as «dépôt»<br/>RandonneurRepository
    participant R as «entité racine»<br/>r: Randonneur
    participant A as «objet-valeur»<br/>adhesion: Adhesion
    end
    App->>RF: verifierAdhesionActive(courriel)
    RF->>RR: findByCourriel(courriel)
    RR-->>RF: r
    Note over RF: r absent → ElementIntrouvable
    RF->>R: adhesion
    R-->>RF: adhesion
    RF->>A: estActive
    A-->>RF: true
    Note over RF: false → ViolationRegleMetier
    RF-->>App: r
```

### 5.1 Créer une randonnée — `createHike(req: CreateHikeDto)`

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor O as Organisateur
    participant App as «application»<br/>CreerRandonneeImpl
    participant SF as «façade»<br/>SentiersFacade
    participant RF as «façade»<br/>RandonneursFacade
    participant HF as «façade»<br/>RandonneesFacade

    O->>App: createHike(req)
    App->>SF: verifierPlanifiable(req.trailId,<br/>req.date.toLocalDate())
    SF-->>App: sentier
    App->>RF: verifierPeutDiriger(req.org, sentier.difficulte,<br/>req.date.toLocalDate())
    RF-->>App: organisateurId
    App->>HF: creerRandonnee(req.titre, req.desc, sentier.id,<br/>organisateurId, req.org, req.date, duree,<br/>req.limite, req.capacite, sentier.difficulte,<br/>maintenant)
    Note right of HF: événement émis :<br/>RandonneeCreee
    HF-->>App: randonneeId
    App-->>O: true
```

**Niveau 2 — `SentiersFacade.verifierPlanifiable`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>CreerRandonneeImpl
    box rgb(232,246,233) Sous-domaine Sentiers
    participant SF as «façade»<br/>SentiersFacade
    participant SR as «dépôt»<br/>SentierRepository
    participant V as «service»<br/>VerificateurPlanification
    participant S as «entité racine»<br/>sentier: Sentier
    participant SA as «énumération»<br/>saison: Saison
    end
    App->>SF: verifierPlanifiable(sentierId, date)
    SF->>SR: findById(sentierId)
    SR-->>SF: sentier
    Note over SF: absent des données CCN → ElementIntrouvable
    SF->>V: verifier(sentier, date)
    V->>S: randonneePermise
    S-->>V: true
    V->>SA: couvre(date)
    SA-->>V: true
    Note over V: false → ViolationRegleMetier<br/>(non permise / hors saison)
    SF-->>App: sentier
```

**Niveau 2 — `RandonneursFacade.verifierPeutDiriger`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>CreerRandonneeImpl
    box rgb(232,240,254) Sous-domaine Randonneurs
    participant RF as «façade»<br/>RandonneursFacade
    participant R as «entité racine»<br/>r: Randonneur
    participant C as «objet-valeur»<br/>cert: CertificationChef
    end
    App->>RF: verifierPeutDiriger(courriel, difficulte, date)
    RF->>RF: verifierAdhesionActive(courriel) (voir N-2)
    RF->>R: peutDiriger(difficulte, date)
    R->>C: estValideLe(date)
    C-->>R: true
    R->>C: niveauOrganisateur
    C-->>R: niveau
    Note over R: niveau.rang ≥ difficulte.rang
    R-->>RF: true
    Note over RF: false (non organisateur, certificat expiré<br/>ou niveau insuffisant) → ViolationRegleMetier
    RF-->>App: r.id
```

**Niveau 2 — `RandonneesFacade.creerRandonnee`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>CreerRandonneeImpl
    box rgb(255,248,225) Sous-domaine Randonnées
    participant HF as «façade»<br/>RandonneesFacade
    participant PP as «service»<br/>PolitiquePlanification
    participant F as «fabrique»<br/>RandonneeFactory
    participant H as «entité racine»<br/>h: Randonnee
    participant CS as «objet-valeur»<br/>ChangementStatut
    participant HR as «dépôt»<br/>RandonneeRepository
    end
    participant E as «stub/infra»<br/>EmetteurEvenements

    App->>HF: creerRandonnee(titre, description, sentierId,<br/>organisateurId, creePar, debut, duree,<br/>dateLimite, capacite, difficulte, maintenant)
    HF->>PP: verifier(debut, dateLimite, maintenant)
    Note over PP: début et date limite futurs
    HF->>F: creerRandonnee(titre, ..., difficulte, creePar,<br/>maintenant)
    F->>F: nouvel identifiant
    F->>H: «create» Randonnee.creer(id, titre, description,<br/>sentierId, organisateurId, debut, duree,<br/>dateLimite, capacite, difficulte, creePar,<br/>maintenant)
    Note over H: invariants : titre non vide, capacité et durée > 0,<br/>debut - 14 j ≤ dateLimite #lt; debut
    H->>CS: «create» ChangementStatut(OUVERTE, maintenant,<br/>creePar)
    Note over H: statut = OUVERTE, historique = [CS]<br/>sentier et organisateur référencés par id<br/>événement enregistré : RandonneeCreee
    F-->>HF: h
    HF->>HR: save(h)
    HF->>H: retirerEvenements()
    H-->>HF: [RandonneeCreee]
    HF->>E: emettre(RandonneeCreee)
    HF-->>App: h.id
```

### 5.2 S'inscrire à une randonnée — `signUpForHike(req: SignUpForHikeDto)`

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor R as Randonneur
    participant App as «application»<br/>InscrireRandonneeImpl
    participant RF as «façade»<br/>RandonneursFacade
    participant HF as «façade»<br/>RandonneesFacade
    participant IF as «façade»<br/>InscriptionsFacade
    participant SF as «façade»<br/>SentiersFacade
    participant NO as «application»<br/>Notificateur

    R->>App: signUpForHike(req)
    App->>RF: verifierAdhesionActive(req.email)
    RF-->>App: randonneur
    App->>HF: verifierOuverteAuxInscriptions(req.hikeId,<br/>maintenant)
    HF-->>App: randonnee
    App->>IF: inscrire(randonnee.id, randonneur.id,<br/>randonneur.niveau, randonnee.difficulte,<br/>randonnee.capacite, maintenant)
    Note right of IF: événement émis :<br/>InscriptionConfirmee ou<br/>InscriptionMiseEnAttente
    IF-->>App: res: ResultatInscription
    opt res.randonneeComplete
        App->>HF: marquerComplete(randonnee.id, req.email, maintenant)
        Note right of HF: événement émis :<br/>RandonneeDevenueComplete
    end
    App->>SF: trouverSentier(randonnee.sentierId)
    SF-->>App: sentier
    alt res.statut = CONFIRMEE
        App->>NO: notifier(req.email, CONFIRMATION_INSCRIPTION,<br/>contenu, maintenant)
    else res.statut = EN_ATTENTE
        App->>NO: notifier(req.email, MISE_EN_ATTENTE,<br/>contenu(position), maintenant)
    end
    Note right of NO: voir N-1
    App-->>R: true
```

**Niveau 2 — `RandonneesFacade.verifierOuverteAuxInscriptions` et `marquerComplete`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>InscrireRandonneeImpl
    box rgb(255,248,225) Sous-domaine Randonnées
    participant HF as «façade»<br/>RandonneesFacade
    participant HR as «dépôt»<br/>RandonneeRepository
    participant H as «entité racine»<br/>h: Randonnee
    participant CS as «objet-valeur»<br/>ChangementStatut
    end
    participant E as «stub/infra»<br/>EmetteurEvenements

    App->>HF: verifierOuverteAuxInscriptions(randonneeId,<br/>maintenant)
    HF->>HR: findById(randonneeId)
    HR-->>HF: h
    HF->>H: accepteInscriptions(maintenant)
    Note over H: statut ∈ {OUVERTE, COMPLETE}<br/>et maintenant #lt; dateLimite
    H-->>HF: true
    HF-->>App: h

    App->>HF: marquerComplete(randonneeId, acteur, maintenant)
    HF->>HR: findById(randonneeId)
    HR-->>HF: h
    HF->>H: marquerComplete(acteur, maintenant)
    H->>CS: «create» ChangementStatut(COMPLETE, maintenant,<br/>acteur)
    Note over H: statut = COMPLETE, CS ajouté à l'historique<br/>événement : RandonneeDevenueComplete
    HF->>HR: save(h)
    HF->>H: retirerEvenements()
    H-->>HF: [RandonneeDevenueComplete]
    HF->>E: emettre(RandonneeDevenueComplete)
```

**Niveau 2 — `InscriptionsFacade.inscrire`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>InscrireRandonneeImpl
    box rgb(243,232,253) Sous-domaine Inscriptions
    participant IF as «façade»<br/>InscriptionsFacade
    participant PN as «service»<br/>PolitiqueNiveau
    participant IR as «dépôt»<br/>InscriptionRepository
    participant GA as «service»<br/>GestionnaireListeAttente
    participant F as «fabrique»<br/>InscriptionFactory
    participant I as «entité racine»<br/>i: Inscription
    end
    participant E as «stub/infra»<br/>EmetteurEvenements

    App->>IF: inscrire(randonneeId, randonneurId, niveau,<br/>difficulte, capacite, maintenant)
    IF->>PN: estAdmissible(niveau, difficulte)
    PN-->>IF: true
    Note over PN: difficulte.rang ≤ niveau.rang + 1
    IF->>IR: findByRandonnee(randonneeId)
    IR-->>IF: existantes
    Note over IF: aucune inscription active du randonneur
    IF->>GA: statutPourNouvelle(existantes, capacite)
    GA-->>IF: statut (CONFIRMEE si confirmées #lt; capacité,<br/>sinon EN_ATTENTE)
    opt statut = EN_ATTENTE
        IF->>GA: listeAttente(existantes)
        GA-->>IF: attente
        Note over IF: position = attente.size + 1
    end
    IF->>F: creerInscription(randonneeId, randonneurId,<br/>statut, position, maintenant)
    F->>I: «create» Inscription.creer(id, randonneeId,<br/>randonneurId, statut, position, maintenant)
    Note over I: horodatage = maintenant<br/>randonnée et randonneur référencés par id<br/>événement : InscriptionConfirmee ou InscriptionMiseEnAttente
    F-->>IF: i
    IF->>IR: save(i)
    IF->>I: retirerEvenements()
    I-->>IF: [événement]
    IF->>E: emettre(événement)
    IF-->>App: ResultatInscription(i.id, statut, position,<br/>complete = confirmées + 1 = capacité)
```

### 5.3 Annuler une inscription — `cancelSignUp(req: CancelSignUpDto)`

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor R as Randonneur
    participant App as «application»<br/>AnnulerInscriptionImpl
    participant RF as «façade»<br/>RandonneursFacade
    participant IF as «façade»<br/>InscriptionsFacade
    participant HF as «façade»<br/>RandonneesFacade
    participant SF as «façade»<br/>SentiersFacade
    participant NO as «application»<br/>Notificateur

    R->>App: cancelSignUp(req)
    App->>RF: trouverParCourriel(req.email)
    RF-->>App: randonneur
    App->>IF: trouver(req.insId)
    IF-->>App: inscription
    App->>HF: verifierOuverteAuxInscriptions(inscription.randonneeId,<br/>maintenant)
    HF-->>App: randonnee
    App->>IF: annulerInscription(req.insId, randonneur.id,<br/>maintenant)
    Note right of IF: événements émis :<br/>InscriptionAnnulee<br/>[InscriptionPromue]
    IF-->>App: res: ResultatAnnulation
    opt res.placeLiberee et aucun promu et randonnee.statut = COMPLETE
        App->>HF: rouvrir(randonnee.id, req.email, maintenant)
        Note right of HF: événement émis :<br/>RandonneeRouverte
    end
    opt res.randonneurPromuId ≠ null
        App->>RF: trouverParId(res.randonneurPromuId)
        RF-->>App: promu
        App->>SF: trouverSentier(randonnee.sentierId)
        SF-->>App: sentier
        App->>NO: notifier(promu.courriel, PROMOTION, contenu,<br/>maintenant)
    end
    App-->>R: true
```

**Niveau 2 — `InscriptionsFacade.annulerInscription`** (`trouver` = `InscriptionRepository.findById`)

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>AnnulerInscriptionImpl
    box rgb(243,232,253) Sous-domaine Inscriptions
    participant IF as «façade»<br/>InscriptionsFacade
    participant IR as «dépôt»<br/>InscriptionRepository
    participant I as «entité racine»<br/>i: Inscription
    participant GA as «service»<br/>GestionnaireListeAttente
    participant P as «entité racine»<br/>p: Inscription (1re en attente)
    end
    participant E as «stub/infra»<br/>EmetteurEvenements

    App->>IF: annulerInscription(inscriptionId, randonneurId,<br/>maintenant)
    IF->>IR: findById(inscriptionId)
    IR-->>IF: i
    Note over IF: i.randonneurId = randonneurId, sinon refus
    IF->>I: annuler(maintenant)
    Note over I: statut ≠ ANNULEE → statut = ANNULEE<br/>événement : InscriptionAnnulee
    IF->>IR: save(i)
    IF->>E: emettre(InscriptionAnnulee)
    opt i était CONFIRMEE (place libérée)
        IF->>IR: findByRandonnee(i.randonneeId)
        IR-->>IF: inscriptions
        IF->>GA: premierEnAttente(inscriptions)
        GA-->>IF: p (ordre de l'horodatage) ou aucun
        opt p existe
            IF->>P: promouvoir(maintenant)
            Note over P: EN_ATTENTE → CONFIRMEE<br/>événement : InscriptionPromue
            IF->>IR: save(p)
            IF->>E: emettre(InscriptionPromue)
        end
    end
    IF-->>App: ResultatAnnulation(i.randonneeId, placeLiberee,<br/>p?.randonneurId)
```

**Niveau 2 — `RandonneesFacade.rouvrir`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>AnnulerInscriptionImpl
    box rgb(255,248,225) Sous-domaine Randonnées
    participant HF as «façade»<br/>RandonneesFacade
    participant HR as «dépôt»<br/>RandonneeRepository
    participant H as «entité racine»<br/>h: Randonnee
    participant CS as «objet-valeur»<br/>ChangementStatut
    end
    participant E as «stub/infra»<br/>EmetteurEvenements
    App->>HF: rouvrir(randonneeId, acteur, maintenant)
    HF->>HR: findById(randonneeId)
    HR-->>HF: h
    HF->>H: rouvrir(acteur, maintenant)
    H->>CS: «create» ChangementStatut(OUVERTE, maintenant,<br/>acteur)
    Note over H: COMPLETE → OUVERTE<br/>événement : RandonneeRouverte
    HF->>HR: save(h)
    HF->>E: emettre(RandonneeRouverte)
```

### 5.4 Annuler une randonnée — `cancelHike(req: CancelHikeDto)`

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor A as Organisateur ou administrateur
    participant App as «application»<br/>AnnulerRandonneeImpl
    participant HF as «façade»<br/>RandonneesFacade
    participant RF as «façade»<br/>RandonneursFacade
    participant AF as «façade»<br/>AuthentificationFacade
    participant IF as «façade»<br/>InscriptionsFacade
    participant SF as «façade»<br/>SentiersFacade
    participant NO as «application»<br/>Notificateur

    A->>App: cancelHike(req)
    App->>HF: trouver(req.hikeId)
    HF-->>App: randonnee
    App->>RF: trouverParCourriel(req.acteur)
    RF-->>App: r (ou aucun)
    opt r.id ≠ randonnee.organisateurId
        App->>AF: estAdministrateur(req.acteur)
        AF-->>App: true
    end
    App->>HF: annuler(randonnee.id, req.motif, req.acteur,<br/>maintenant)
    Note right of HF: événement émis :<br/>RandonneeAnnulee
    App->>IF: annulerToutes(randonnee.id, maintenant)
    Note right of IF: événement émis pour chacune :<br/>InscriptionAnnulee
    IF-->>App: randonneurIds touchés
    App->>SF: trouverSentier(randonnee.sentierId)
    SF-->>App: sentier
    loop pour chaque randonneurId touché
        App->>RF: trouverParId(randonneurId)
        RF-->>App: randonneur
        App->>NO: notifier(randonneur.courriel,<br/>ANNULATION_RANDONNEE, contenu(motif),<br/>maintenant)
    end
    App-->>A: true
```

**Niveau 2 — `RandonneesFacade.annuler`, `AuthentificationFacade.estAdministrateur` et `InscriptionsFacade.annulerToutes`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>AnnulerRandonneeImpl
    box rgb(255,248,225) Sous-domaine Randonnées
    participant HF as «façade»<br/>RandonneesFacade
    participant HR as «dépôt»<br/>RandonneeRepository
    participant H as «entité racine»<br/>h: Randonnee
    end
    box rgb(240,240,240) Sous-domaine Authentification
    participant AF as «façade»<br/>AuthentificationFacade
    participant UR as «dépôt»<br/>UtilisateurRepository
    participant U as «entité racine»<br/>u: Utilisateur
    end
    box rgb(243,232,253) Sous-domaine Inscriptions
    participant IF as «façade»<br/>InscriptionsFacade
    participant IR as «dépôt»<br/>InscriptionRepository
    participant I as «entité racine»<br/>i: Inscription
    end
    participant E as «stub/infra»<br/>EmetteurEvenements

    App->>AF: estAdministrateur(courriel)
    AF->>UR: findByCourriel(courriel)
    UR-->>AF: u
    AF->>U: aLeRole(ADMINISTRATEUR)
    U-->>AF: true
    AF-->>App: true

    App->>HF: annuler(randonneeId, motif, acteur, maintenant)
    HF->>HR: findById(randonneeId)
    HR-->>HF: h
    HF->>H: annuler(motif, acteur, maintenant)
    Note over H: motif non vide, statut ∉ {ANNULEE, TERMINEE},<br/>maintenant #lt; debut<br/>statut = ANNULEE, motifAnnulation = motif,<br/>ChangementStatut(ANNULEE, maintenant, acteur)<br/>événement : RandonneeAnnulee
    HF->>HR: save(h)
    HF->>E: emettre(RandonneeAnnulee)

    App->>IF: annulerToutes(randonneeId, maintenant)
    IF->>IR: findByRandonnee(randonneeId)
    IR-->>IF: inscriptions
    loop pour chaque i active (CONFIRMEE ou EN_ATTENTE)
        IF->>I: annuler(maintenant)
        Note over I: statut = ANNULEE<br/>événement : InscriptionAnnulee
        IF->>IR: save(i)
        IF->>E: emettre(InscriptionAnnulee)
    end
    IF-->>App: ids des randonneurs touchés
```

### 5.5 Fermer une randonnée — `closeHike(req: CloseHikeDto)`

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor T as Système (minuterie)
    participant App as «application»<br/>FermerRandonneeImpl
    participant HF as «façade»<br/>RandonneesFacade
    T->>App: closeHike(req) à la date limite
    App->>HF: fermer(req.hikeId, maintenant)
    Note right of HF: événement émis :<br/>RandonneeFermee
    App-->>T: true
```

**Niveau 2 — `RandonneesFacade.fermer`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>FermerRandonneeImpl
    box rgb(255,248,225) Sous-domaine Randonnées
    participant HF as «façade»<br/>RandonneesFacade
    participant HR as «dépôt»<br/>RandonneeRepository
    participant H as «entité racine»<br/>h: Randonnee
    participant CS as «objet-valeur»<br/>ChangementStatut
    end
    participant E as «stub/infra»<br/>EmetteurEvenements
    App->>HF: fermer(randonneeId, maintenant)
    HF->>HR: findById(randonneeId)
    HR-->>HF: h
    HF->>H: fermer(maintenant)
    Note over H: statut ∈ {OUVERTE, COMPLETE}<br/>et maintenant ≥ dateLimite
    H->>CS: «create» ChangementStatut(FERMEE, maintenant,<br/>SYSTEME)
    Note over H: statut = FERMEE<br/>événement : RandonneeFermee
    HF->>HR: save(h)
    HF->>H: retirerEvenements()
    H-->>HF: [RandonneeFermee]
    HF->>E: emettre(RandonneeFermee)
```

### 5.6 Envoyer un rappel de randonnée — `sendHikeReminder(req: SendHikeReminderDto)`

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor T as Système (veille de la randonnée)
    participant App as «application»<br/>EnvoyerRappelImpl
    participant HF as «façade»<br/>RandonneesFacade
    participant SF as «façade»<br/>SentiersFacade
    participant SM as «service externe»<br/>ServiceMeteo
    participant IF as «façade»<br/>InscriptionsFacade
    participant RF as «façade»<br/>RandonneursFacade
    participant NO as «application»<br/>Notificateur

    T->>App: sendHikeReminder(req)
    App->>HF: obtenirPourRappel(req.hikeId, aujourdhui)
    HF-->>App: randonnee
    App->>SF: trouverSentier(randonnee.sentierId)
    SF-->>App: sentier
    App->>SM: previsions(sentier.pointDepart.latitude,<br/>longitude, randonnee.debut.toLocalDate())
    alt prévisions obtenues
        SM-->>App: prevision
        Note over App: pluie ou neige → avertissement = prevision.description
    else service indisponible (exception)
        Note over App: rappel envoyé sans avertissement
    end
    App->>IF: randonneursConfirmes(randonnee.id)
    IF-->>App: randonneurIds
    loop pour chaque randonneur confirmé
        App->>RF: trouverParId(randonneurId)
        RF-->>App: randonneur
        App->>NO: notifier(randonneur.courriel, RAPPEL,<br/>contenu(date, heure, sentier, point de départ,<br/>avertissement), maintenant)
        Note right of NO: voir N-1 :<br/>NotificationPreparee
    end
    App-->>T: true
```

**Niveau 2 — `RandonneesFacade.obtenirPourRappel` et `InscriptionsFacade.randonneursConfirmes`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>EnvoyerRappelImpl
    box rgb(255,248,225) Sous-domaine Randonnées
    participant HF as «façade»<br/>RandonneesFacade
    participant HR as «dépôt»<br/>RandonneeRepository
    participant H as «entité racine»<br/>h: Randonnee
    end
    box rgb(243,232,253) Sous-domaine Inscriptions
    participant IF as «façade»<br/>InscriptionsFacade
    participant IR as «dépôt»<br/>InscriptionRepository
    participant GA as «service»<br/>GestionnaireListeAttente
    end
    App->>HF: obtenirPourRappel(randonneeId, aujourdhui)
    HF->>HR: findById(randonneeId)
    HR-->>HF: h
    HF->>H: statut, debut
    Note over HF: statut ≠ ANNULEE et<br/>debut.date = aujourdhui + 1 jour
    HF-->>App: h
    App->>IF: randonneursConfirmes(randonneeId)
    IF->>IR: findByRandonnee(randonneeId)
    IR-->>IF: inscriptions
    IF->>GA: confirmees(inscriptions)
    GA-->>IF: inscriptions CONFIRMEE
    IF-->>App: randonneurIds
    Note over App,IF: requêtes seulement : aucun changement d'état
```

### 5.7 Enregistrer un randonneur — `registerHiker(req: RegisterHikerDto)`

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor V as Visiteur membre du club
    participant App as «application»<br/>EnregistrerRandonneurImpl
    participant AF as «façade»<br/>AuthentificationFacade
    participant RF as «façade»<br/>RandonneursFacade

    V->>App: registerHiker(req)
    App->>AF: compteExiste(req.email)
    AF-->>App: false
    Note over App: mot de passe ≥ 8 caractères,<br/>req.niv converti en NiveauHabilete
    App->>RF: enregistrerRandonneur(DemandeEnregistrement(req...),<br/>maintenant)
    Note right of RF: événements émis :<br/>RandonneurEnregistre,<br/>CodeInvitationUtilise
    RF-->>App: randonneurId
    App->>AF: creerCompte(req.email, req.motDePasse,<br/>RANDONNEUR, maintenant)
    Note right of AF: événement émis :<br/>CompteUtilisateurCree
    AF-->>App: utilisateurId
    App-->>V: true
```

**Niveau 2 — `RandonneursFacade.enregistrerRandonneur`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>EnregistrerRandonneurImpl
    box rgb(232,240,254) Sous-domaine Randonneurs
    participant RF as «façade»<br/>RandonneursFacade
    participant CR as «dépôt»<br/>CodeInvitationRepository
    participant CI as «entité racine»<br/>code: CodeInvitation
    participant RR as «dépôt»<br/>RandonneurRepository
    participant PD as «service»<br/>PolitiqueDecharge
    participant F as «fabrique»<br/>RandonneurFactory
    participant VO as «objets-valeurs»<br/>Courriel, Adresse,<br/>ContactUrgence, Decharge, Adhesion
    participant R as «entité racine»<br/>r: Randonneur
    end
    participant E as «stub/infra»<br/>EmetteurEvenements

    App->>RF: enregistrerRandonneur(demande, maintenant)
    RF->>CR: findByCode(demande.codeInvitation)
    CR-->>RF: code
    RF->>CI: estUtilise
    CI-->>RF: false
    RF->>RR: existsByCourriel(demande.courriel)
    RR-->>RF: false
    RF->>PD: verifier(dateNaissance, accordDecharge,<br/>tuteurLegal, aujourdhui)
    Note over PD: décharge acceptée,<br/>tuteur obligatoire si moins de 18 ans
    RF->>VO: «create» Courriel, Adresse, ContactUrgence,<br/>Decharge(aujourdhui, tuteur)
    RF->>F: creerRandonneur(courriel, nom, tel, adresse,<br/>naissance, contact, niveau, decharge,<br/>maintenant)
    F->>R: «create» Randonneur.creer(id, ...)
    R->>VO: «create» Adhesion(ACTIVE, aujourdhui)
    Note over R: événement enregistré : RandonneurEnregistre
    F-->>RF: r
    RF->>CI: utiliser(r.id, maintenant)
    Note over CI: utilisePar = r.id<br/>événement : CodeInvitationUtilise
    RF->>RR: save(r)
    RF->>CR: save(code)
    RF->>E: emettre(RandonneurEnregistre)
    RF->>E: emettre(CodeInvitationUtilise)
    RF-->>App: r.id
```

**Niveau 2 — `AuthentificationFacade.compteExiste` et `creerCompte`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>EnregistrerRandonneurImpl
    box rgb(240,240,240) Sous-domaine Authentification
    participant AF as «façade»<br/>AuthentificationFacade
    participant UR as «dépôt»<br/>UtilisateurRepository
    participant F as «fabrique»<br/>UtilisateurFactory
    participant U as «entité racine»<br/>u: Utilisateur
    end
    participant E as «stub/infra»<br/>EmetteurEvenements
    App->>AF: compteExiste(courriel)
    AF->>UR: existsByCourriel(courriel)
    UR-->>AF: false
    AF-->>App: false
    App->>AF: creerCompte(courriel, motDePasse, RANDONNEUR,<br/>maintenant)
    AF->>UR: existsByCourriel(courriel)
    UR-->>AF: false
    AF->>F: creerUtilisateur(courriel, motDePasse,<br/>{RANDONNEUR}, maintenant)
    Note over F: nouvel id + hachage du mot de passe
    F->>U: «create» Utilisateur.creer(id, courriel,<br/>motDePasseHache, {RANDONNEUR}, maintenant)
    Note over U: événement : CompteUtilisateurCree
    F-->>AF: u
    AF->>UR: save(u)
    AF->>E: emettre(CompteUtilisateurCree)
    AF-->>App: u.id
```

### 5.8 Mettre à jour un randonneur — `updateHiker(req: UpdateHikerDto)`

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor A as Randonneur ou administrateur
    participant App as «application»<br/>MettreAJourRandonneurImpl
    participant RF as «façade»<br/>RandonneursFacade
    participant AF as «façade»<br/>AuthentificationFacade

    A->>App: updateHiker(req)
    Note over App: au moins un champ fourni
    App->>RF: trouverParCourriel(req.email)
    RF-->>App: randonneur
    Note over App: profil (nom, tel, adr, niv) → req.acteur = req.email
    opt statut ou certification fournis
        App->>AF: estAdministrateur(req.acteur)
        AF-->>App: true
    end
    Note over App: conversions et «create» CertificationChef(certNum,<br/>certDeb, certFin, nivOrg)<br/>avant toute modification
    opt informations personnelles
        App->>RF: mettreAJourProfil(req.email, req.nom, req.tel,<br/>req.adr, niveau, maintenant)
        Note right of RF: ProfilRandonneurModifie
    end
    opt statut d'adhésion
        App->>RF: changerStatutAdhesion(req.email, statut,<br/>req.acteur, maintenant)
        Note right of RF: StatutAdhesionModifie
    end
    opt certification de chef
        App->>RF: certifierOrganisateur(req.email, cert,<br/>req.acteur, maintenant)
        Note right of RF: OrganisateurCertifie
    end
    App-->>A: true
```

**Niveau 2 — `RandonneursFacade.mettreAJourProfil`, `changerStatutAdhesion`, `certifierOrganisateur`**
(`AuthentificationFacade.estAdministrateur` : voir 5.4)

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>MettreAJourRandonneurImpl
    box rgb(232,240,254) Sous-domaine Randonneurs
    participant RF as «façade»<br/>RandonneursFacade
    participant RR as «dépôt»<br/>RandonneurRepository
    participant R as «entité racine»<br/>r: Randonneur
    participant VO as «objets-valeurs»<br/>Adresse, Adhesion
    end
    participant E as «stub/infra»<br/>EmetteurEvenements

    App->>RF: mettreAJourProfil(courriel, nom, tel, adresse,<br/>niveau, maintenant)
    RF->>RR: findByCourriel(courriel)
    RR-->>RF: r
    RF->>VO: «create» Adresse(adresse) si fournie
    RF->>R: mettreAJourProfil(nom, tel, adresse, niveau,<br/>maintenant)
    Note over R: attributs fournis modifiés<br/>événement : ProfilRandonneurModifie
    RF->>RR: save(r)
    RF->>E: emettre(ProfilRandonneurModifie)

    App->>RF: changerStatutAdhesion(courriel, statut, acteur,<br/>maintenant)
    RF->>RR: findByCourriel(courriel)
    RR-->>RF: r
    RF->>R: changerStatutAdhesion(statut, acteur, maintenant)
    R->>VO: «create» Adhesion(statut, aujourdhui)
    Note over R: événement : StatutAdhesionModifie
    RF->>RR: save(r)
    RF->>E: emettre(StatutAdhesionModifie)

    App->>RF: certifierOrganisateur(courriel, cert, acteur,<br/>maintenant)
    RF->>RR: findByCourriel(courriel)
    RR-->>RF: r
    RF->>R: certifierOrganisateur(cert, acteur, maintenant)
    Note over R: certification = cert (le randonneur devient organisateur)<br/>événement : OrganisateurCertifie
    RF->>RR: save(r)
    RF->>E: emettre(OrganisateurCertifie)
```

### 5.9 Parcourir les randonnées — `browseHikes(req: BrowseHikesDto)`

**Niveau 1** (requête : aucun changement d'état, aucun événement)

```mermaid
sequenceDiagram
    autonumber
    actor V as Visiteur ou utilisateur enregistré
    participant App as «application»<br/>ParcourirRandonneesImpl
    participant SF as «façade»<br/>SentiersFacade
    participant HF as «façade»<br/>RandonneesFacade
    participant RF as «façade»<br/>RandonneursFacade
    participant IF as «façade»<br/>InscriptionsFacade

    V->>App: browseHikes(req)
    opt req.nom fourni
        App->>SF: idsParNom(req.nom)
        SF-->>App: sentierIds
    end
    Note over App: «create» CritereRecherche(sentierIds, req.date,<br/>difficulte)
    opt req.courriel fourni (randonneur connecté)
        App->>RF: trouverParCourriel(req.courriel)
        RF-->>App: connecte
    end
    App->>HF: rechercherOuvertes(critere, maintenant)
    HF-->>App: randonnees triées par date
    loop pour chaque randonnée
        App->>SF: trouverSentier(r.sentierId)
        SF-->>App: sentier
        App->>RF: trouverParId(r.organisateurId)
        RF-->>App: organisateur
        App->>IF: nombreConfirmees(r.id)
        IF-->>App: n
        Note over App: HikeSummaryDto(placesRestantes = capacite − n,<br/>compatible = PolitiqueNiveau.estAdmissible(connecte.niveau,<br/>r.difficulte))
    end
    App-->>V: liste de HikeSummaryDto
```

**Niveau 2 — `SentiersFacade.idsParNom` et `RandonneesFacade.rechercherOuvertes`**

```mermaid
sequenceDiagram
    autonumber
    participant App as «application»<br/>ParcourirRandonneesImpl
    box rgb(232,246,233) Sous-domaine Sentiers
    participant SF as «façade»<br/>SentiersFacade
    participant SR as «dépôt»<br/>SentierRepository
    end
    box rgb(255,248,225) Sous-domaine Randonnées
    participant HF as «façade»<br/>RandonneesFacade
    participant HR as «dépôt»<br/>RandonneeRepository
    participant C as «objet-valeur»<br/>critere: CritereRecherche
    end
    App->>SF: idsParNom(nom)
    SF->>SR: findByNomContenant(nom)
    SR-->>SF: sentiers
    SF-->>App: ids
    App->>HF: rechercherOuvertes(critere, maintenant)
    HF->>HR: findByStatutIn({OUVERTE, COMPLETE})
    HR-->>HF: randonnees
    HF->>C: sentierIds, date, difficulte
    Note over HF: filtre : debut > maintenant, sentier, date,<br/>difficulté<br/>tri par debut
    HF-->>App: randonnees
```

`InscriptionsFacade.nombreConfirmees(id)` = `InscriptionRepository.findByRandonnee(id)` puis
`GestionnaireListeAttente.confirmees(...)` (même schéma que `randonneursConfirmes` en 5.6).

## 6. Code, contrats exécutables et intégration continue

### 6.1 Organisation du code (branche `domain`)

```
src/main/kotlin/seg3102/carhms/
├── domain/
│   ├── commun/            noyau partagé : RacineAgregat, EvenementDomaine, EmetteurEvenements, Difficulte, NiveauHabilete, exceptions
│   ├── randonnees/        entites · objetsvaleurs · evenements · fabriques · depots · services · facade
│   ├── inscriptions/      idem
│   ├── randonneurs/       idem
│   ├── sentiers/          entites · objetsvaleurs · depots · services · facade
│   ├── communications/    entites · objetsvaleurs · evenements · fabriques · depots · services · facade
│   ├── authentification/  entites · objetsvaleurs · evenements · fabriques · depots · facade
│   └── rapports/          objetsvaleurs · services · facade
└── application/
    ├── dtos/queries/      DTO des commandes du livrable 1 (+ HikeSummaryDto)
    ├── services/          ServiceCourriel, ServiceMeteo (services extérieurs au domaine)
    └── usecases/          9 interfaces de commande du livrable 1
        └── implementation/  9 réalisations (*Impl) + Notificateur
src/test/
├── kotlin/seg3102/carhms/contracts/
│   ├── ExecuterContratsTest.kt   exécuteur JUnit Platform + Cucumber
│   ├── Contexte.kt               monde partagé (picocontainer) : stubs, façades, réalisations
│   ├── EtapesDonnees.kt          « Étant donné » — état initial dans les dépôts stubs
│   ├── EtapesCommandes.kt        « Quand » — envoi des commandes
│   ├── EtapesVerifications.kt    « Alors » — postconditions, événements, courriels
│   └── stubs/                    dépôts en mémoire, fabriques, émetteur d'événements, ServiceCourriel, ServiceMeteo, horloge
└── resources/contracts/          9 contrats .feature (Gherkin en français)
```

Les fabriques et les dépôts sont des **interfaces** du domaine; leurs implémentations actuelles sont les stubs des
sources de test (les implémentations réelles viendront au livrable 3).

### 6.2 Contrats exécutables

| Contrat (`src/test/resources/contracts`) | Commande | Scénarios |
|---|---|---|
| `CreateHike.feature` | `createHike` | 14 |
| `SignUpForHike.feature` | `signUpForHike` | 13 |
| `CancelSignUp.feature` | `cancelSignUp` | 9 |
| `CancelHike.feature` | `cancelHike` | 7 |
| `CloseHike.feature` | `closeHike` | 7 |
| `SendHikeReminder.feature` | `sendHikeReminder` | 7 |
| `RegisterHiker.feature` | `registerHiker` | 11 |
| `UpdateHiker.feature` | `updateHiker` | 13 |
| `BrowseHikes.feature` | `browseHikes` | 8 |
| **Total** | | **89** |

Exécution locale (Java 21) :

```bash
./gradlew test
```

Rapport HTML : `build/reports/cucumber/contrats.html`. Résultat : **89 scénarios, 0 échec**. Les contrats ont aussi été
vérifiés par mutation : en assouplissant volontairement la règle de niveau (`+1` → `+2`) ou la règle des deux semaines,
4 scénarios échouent, ce qui confirme qu'ils vérifient réellement les préconditions.

### 6.3 Bonus — développement piloté par les tests avec intégration continue

Le workflow [`.github/workflows/contrats.yml`](../.github/workflows/contrats.yml) compile le projet et exécute les
contrats avec `./gradlew test`. Il est déclenché **manuellement** (`workflow_dispatch`, onglet *Actions* → *Contrats
Cucumber* → *Run workflow*) et ne s'exécute pas à chaque push. Il a un délai d'expiration de 15 minutes pour le
travail (10 minutes pour l'étape de test) et publie les rapports en artefact. Comme GitHub n'offre le déclenchement
manuel que pour un workflow présent sur la branche par défaut (`contracts`), le fichier y a été ajouté avant
d'exécuter le workflow sur la branche `domain`.

| Exécution | Commit | Résultat |
|---|---|---|
| [Première exécution — réalisations vides (TODO)](https://github.com/sie1otname/SEG3102-CAR-HMS/actions/runs/48442164280) | `ea5437d` : domaine, stubs, définitions d'étapes et workflow | ❌ 89 tests, **89 échecs** (`NotImplementedError`) |
| [Exécution après l'implémentation des réalisations](https://github.com/sie1otname/SEG3102-CAR-HMS/actions/runs/48442259476) | `443b1d1` : réalisations des 9 cas d'utilisation | ✅ 89 tests, **0 échec** |

Les exécutions en échec sont conservées dans l'onglet *Actions* du dépôt.

## 7. Déclaration d'utilisation de l'IA générative

Un assistant d'IA générative (**Claude**, Anthropic, utilisé dans Claude Code) a été utilisé pour ce livrable, sous
la direction de l'étudiant :

* **Utilisation** : proposition de la structure du modèle du domaine à partir des exigences CAR-Req-01 et du
  livrable 1, génération d'une première version du code Kotlin (domaine, réalisations, stubs, définitions d'étapes),
  des scénarios Cucumber, du workflow GitHub Actions, des diagrammes Mermaid et de la rédaction de ce document.
* **Vérification par l'étudiant** : relecture des hypothèses et décisions par rapport aux exigences, exécution des
  89 contrats localement et dans GitHub Actions, vérification que les diagrammes correspondent au code (mêmes noms de
  classes et d'opérations), test par mutation des règles métier.
* **Responsabilité** : l'étudiant assume l'entière responsabilité du contenu remis. Aucune donnée personnelle de
  tiers n'a été fournie à l'outil.

## 8. Références

1. K. Kalala, *CAR-Req-01 — Système de gestion des événements de randonnée du Cairn : document des exigences
   initiales*, SEG 3102/3502, Université d'Ottawa, automne 2026.
2. *Livrable 2 : Domaine*, énoncé du projet SEG 3502, automne 2026.
3. S. S. Traore, *CAR-HMS : domaine initial — Livrable 1*, branche `contracts` du dépôt
   [`sie1otname/SEG3102-CAR-HMS`](https://github.com/sie1otname/SEG3102-CAR-HMS/tree/contracts), octobre 2026.
4. SEG 3502, notes de cours *Domaine* (conception tactique : entités, objets-valeurs, agrégats, fabriques, dépôts,
   événements de domaine) et *Réalisations de cas d'utilisation* (devoir 2), automne 2026.
5. E. Evans, *Domain-Driven Design: Tackling Complexity in the Heart of Software*, Addison-Wesley, 2003.
6. V. Vernon, *Implementing Domain-Driven Design*, Addison-Wesley, 2013.
7. Cucumber, *Cucumber-JVM 7 documentation* (JUnit Platform Engine, picocontainer), https://cucumber.io/docs.
8. Mermaid, *Class diagrams* et *Sequence diagrams*, https://mermaid.js.org.
9. GitHub, *Manually running a workflow* (`workflow_dispatch`), https://docs.github.com/actions.
