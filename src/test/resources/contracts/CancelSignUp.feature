# language: fr
Fonctionnalité: Annuler une inscription — contrat de la commande cancelSignUp(req: CancelSignUpDto)
  Préconditions : le randonneur existe; l'inscription existe, lui appartient et est CONFIRMEE ou EN_ATTENTE;
  la randonnée accepte encore les annulations (statut OUVERTE ou COMPLETE et date limite non atteinte).
  Postconditions : le statut de l'inscription est ANNULEE (modification d'attribut); si une place confirmée s'est
  libérée, la première inscription EN_ATTENTE (ordre d'arrivée) est devenue CONFIRMEE et ce randonneur a été avisé
  par courriel; sinon, une randonnée COMPLETE est redevenue OUVERTE et l'annulation est consignée dans l'historique;
  les événements InscriptionAnnulee, InscriptionPromue ou RandonneeRouverte ont été émis.

  Contexte:
    Étant donné que nous sommes le "2026-12-01 10:00"
    Et que les sentiers suivants sont publiés par la CCN :
      | id   | nom               | difficulte | saison      |
      | S-01 | Sentier des Loups | MODERE     | TOUTE_ANNEE |
    Et que les randonneurs suivants sont enregistrés :
      | courriel      | nom          | niveau        |
      | ava@cairn.ca  | Ava Kami     | EXPERT        |
      | ben@cairn.ca  | Ben Okafor   | DEBUTANT      |
      | cleo@cairn.ca | Cléo Martin  | INTERMEDIAIRE |
      | dan@cairn.ca  | Dan Tremblay | AVANCE        |
      | fay@cairn.ca  | Fay Nguyen   | INTERMEDIAIRE |
    Et que les randonnées suivantes existent :
      | id  | titre            | sentier | organisateur | debut            | limite           | capacite | statut   |
      | H-1 | Les Loups        | S-01    | ava@cairn.ca | 2026-12-20 09:00 | 2026-12-15 23:59 | 2        | COMPLETE |
      | H-2 | Loups du matin   | S-01    | ava@cairn.ca | 2026-12-21 09:00 | 2026-12-15 23:59 | 1        | COMPLETE |
      | H-3 | Loups du soir    | S-01    | ava@cairn.ca | 2026-12-22 09:00 | 2026-12-15 23:59 | 5        | OUVERTE  |
      | H-4 | Loups fermés     | S-01    | ava@cairn.ca | 2026-12-05 09:00 | 2026-11-30 23:59 | 5        | FERMEE   |
    Et que les inscriptions suivantes existent :
      | id  | randonnee | randonneur    | horodatage       | statut     |
      | I-1 | H-1       | dan@cairn.ca  | 2026-11-20 08:00 | CONFIRMEE  |
      | I-2 | H-1       | fay@cairn.ca  | 2026-11-20 09:00 | CONFIRMEE  |
      | I-3 | H-1       | cleo@cairn.ca | 2026-11-21 08:00 | EN_ATTENTE |
      | I-4 | H-1       | ben@cairn.ca  | 2026-11-22 08:00 | EN_ATTENTE |
      | I-5 | H-2       | dan@cairn.ca  | 2026-11-20 08:00 | CONFIRMEE  |
      | I-6 | H-3       | cleo@cairn.ca | 2026-11-20 08:00 | CONFIRMEE  |
      | I-7 | H-4       | dan@cairn.ca  | 2026-11-20 08:00 | CONFIRMEE  |
      | I-8 | H-3       | dan@cairn.ca  | 2026-11-20 08:00 | ANNULEE    |

  Scénario: Une place confirmée libérée profite au premier randonneur en liste d'attente
    Quand "dan@cairn.ca" annule l'inscription "I-1"
    Alors la commande est acceptée
    Et l'inscription "I-1" a le statut "ANNULEE"
    Et l'inscription "I-3" a le statut "CONFIRMEE"
    Et l'inscription "I-4" a le statut "EN_ATTENTE"
    Et la randonnée "H-1" a le statut "COMPLETE"
    Et l'événement "InscriptionAnnulee" a été émis
    Et l'événement "InscriptionPromue" a été émis 1 fois
    Et un courriel "PROMOTION" a été envoyé à "cleo@cairn.ca"
    Et aucun courriel n'a été envoyé à "ben@cairn.ca"

  Scénario: L'annulation d'une inscription en liste d'attente ne libère aucune place
    Quand "ben@cairn.ca" annule l'inscription "I-4"
    Alors la commande est acceptée
    Et l'inscription "I-4" a le statut "ANNULEE"
    Et l'inscription "I-3" a le statut "EN_ATTENTE"
    Et la randonnée "H-1" a le statut "COMPLETE"
    Et l'événement "InscriptionPromue" n'a pas été émis
    Et aucun courriel n'a été envoyé

  Scénario: Une randonnée complète sans liste d'attente redevient ouverte
    Quand "dan@cairn.ca" annule l'inscription "I-5"
    Alors la commande est acceptée
    Et l'inscription "I-5" a le statut "ANNULEE"
    Et la randonnée "H-2" a le statut "OUVERTE"
    Et l'historique de la randonnée "H-2" indique "OUVERTE" par "dan@cairn.ca"
    Et l'événement "RandonneeRouverte" a été émis

  Scénario: Une randonnée ouverte reste ouverte
    Quand "cleo@cairn.ca" annule l'inscription "I-6"
    Alors la commande est acceptée
    Et l'inscription "I-6" a le statut "ANNULEE"
    Et la randonnée "H-3" a le statut "OUVERTE"
    Et l'événement "RandonneeRouverte" n'a pas été émis

  Plan du scénario: Annulation refusée — <cas>
    Quand "<randonneur>" annule l'inscription "<inscription>"
    Alors la commande est refusée
    Et aucun événement n'a été émis
    Et aucun courriel n'a été envoyé

    Exemples:
      | cas                                         | randonneur       | inscription |
      | l'inscription appartient à un autre         | fay@cairn.ca     | I-1         |
      | la date limite est passée (randonnée fermée) | dan@cairn.ca     | I-7         |
      | l'inscription est déjà annulée              | dan@cairn.ca     | I-8         |
      | l'inscription n'existe pas                  | dan@cairn.ca     | I-99        |
      | le randonneur est inconnu                   | inconnu@cairn.ca | I-1         |
