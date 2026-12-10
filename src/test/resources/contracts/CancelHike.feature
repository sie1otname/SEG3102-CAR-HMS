# language: fr
Fonctionnalité: Annuler une randonnée — contrat de la commande cancelHike(req: CancelHikeDto)
  Préconditions : la randonnée existe, n'est ni ANNULEE ni TERMINEE et n'a pas commencé; l'acteur est
  l'organisateur de la randonnée ou un administrateur; un motif est fourni.
  Postconditions : le statut de la randonnée est ANNULEE, le motif est enregistré et l'acteur est consigné dans
  l'historique; toutes les inscriptions CONFIRMEE et EN_ATTENTE sont ANNULEE; chaque randonneur touché a reçu un
  courriel indiquant le motif; les événements RandonneeAnnulee et InscriptionAnnulee ont été émis.

  Contexte:
    Étant donné que nous sommes le "2026-12-01 10:00"
    Et que les sentiers suivants sont publiés par la CCN :
      | id   | nom               | difficulte | saison      |
      | S-01 | Sentier des Loups | MODERE     | TOUTE_ANNEE |
    Et que les randonneurs suivants sont enregistrés :
      | courriel      | nom          | niveau        |
      | ava@cairn.ca  | Ava Kami     | EXPERT        |
      | rio@cairn.ca  | Rio Valden   | EXPERT        |
      | cleo@cairn.ca | Cléo Martin  | INTERMEDIAIRE |
      | dan@cairn.ca  | Dan Tremblay | AVANCE        |
      | fay@cairn.ca  | Fay Nguyen   | INTERMEDIAIRE |
    Et que "admin@cairn.ca" est un administrateur
    Et que les randonnées suivantes existent :
      | id  | titre             | sentier | organisateur | debut            | limite           | capacite | statut  |
      | H-1 | Les Loups         | S-01    | ava@cairn.ca | 2026-12-20 09:00 | 2026-12-15 23:59 | 1        | COMPLETE|
      | H-2 | Loups ce matin    | S-01    | ava@cairn.ca | 2026-12-01 08:00 | 2026-11-30 23:59 | 5        | FERMEE  |
      | H-3 | Loups déjà annulés| S-01    | ava@cairn.ca | 2026-12-22 09:00 | 2026-12-15 23:59 | 5        | ANNULEE |
    Et que les inscriptions suivantes existent :
      | id  | randonnee | randonneur    | horodatage       | statut     |
      | I-1 | H-1       | dan@cairn.ca  | 2026-11-20 08:00 | CONFIRMEE  |
      | I-2 | H-1       | cleo@cairn.ca | 2026-11-21 08:00 | EN_ATTENTE |
      | I-3 | H-1       | fay@cairn.ca  | 2026-11-19 08:00 | ANNULEE    |

  Scénario: L'organisateur annule sa randonnée
    Quand "ava@cairn.ca" annule la randonnée "H-1" pour le motif "Avertissement de tempête"
    Alors la commande est acceptée
    Et la randonnée "H-1" a le statut "ANNULEE"
    Et le motif d'annulation de la randonnée "H-1" est "Avertissement de tempête"
    Et l'historique de la randonnée "H-1" indique "ANNULEE" par "ava@cairn.ca"
    Et l'inscription "I-1" a le statut "ANNULEE"
    Et l'inscription "I-2" a le statut "ANNULEE"
    Et l'événement "RandonneeAnnulee" a été émis 1 fois
    Et l'événement "InscriptionAnnulee" a été émis 2 fois
    Et un courriel "ANNULATION_RANDONNEE" a été envoyé à "dan@cairn.ca"
    Et un courriel "ANNULATION_RANDONNEE" a été envoyé à "cleo@cairn.ca"
    Et le courriel envoyé à "dan@cairn.ca" contient "Avertissement de tempête"
    Et aucun courriel n'a été envoyé à "fay@cairn.ca"

  Scénario: Un administrateur annule une randonnée
    Quand "admin@cairn.ca" annule la randonnée "H-1" pour le motif "Sentier fermé par la CCN"
    Alors la commande est acceptée
    Et la randonnée "H-1" a le statut "ANNULEE"
    Et l'historique de la randonnée "H-1" indique "ANNULEE" par "admin@cairn.ca"

  Plan du scénario: Annulation refusée — <cas>
    Quand "<acteur>" annule la randonnée "<randonnee>" pour le motif "<motif>"
    Alors la commande est refusée
    Et aucun événement n'a été émis
    Et aucun courriel n'a été envoyé

    Exemples:
      | cas                                      | acteur        | randonnee | motif   |
      | l'acteur n'est ni organisateur ni admin  | rio@cairn.ca  | H-1       | Météo   |
      | la randonnée a déjà commencé             | ava@cairn.ca  | H-2       | Météo   |
      | la randonnée est déjà annulée            | ava@cairn.ca  | H-3       | Météo   |
      | aucun motif n'est fourni                 | ava@cairn.ca  | H-1       |         |
      | la randonnée n'existe pas                | ava@cairn.ca  | H-99      | Météo   |
