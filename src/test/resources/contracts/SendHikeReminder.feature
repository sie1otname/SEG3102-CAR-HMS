# language: fr
Fonctionnalité: Envoyer un rappel de randonnée — contrat de la commande sendHikeReminder(req: SendHikeReminderDto)
  Acteurs : le système (la veille de la randonnée) et le service météorologique.
  Préconditions : la randonnée existe, n'est pas annulée et a lieu le lendemain.
  Postconditions : chaque randonneur ayant une inscription CONFIRMEE a reçu un courriel rappelant la date, l'heure
  de début, le sentier et le point de départ; si de la pluie ou de la neige est prévue au point de départ, le
  courriel comprend un avertissement météorologique; si les prévisions sont indisponibles, le rappel est envoyé
  sans avertissement; une notification RAPPEL a été préparée pour chacun (événement NotificationPreparee).

  Contexte:
    Étant donné que nous sommes le "2026-12-19 08:00"
    Et que les sentiers suivants sont publiés par la CCN :
      | id   | nom               | difficulte | saison      | latitude | longitude |
      | S-01 | Sentier des Loups | MODERE     | TOUTE_ANNEE | 45.5938  | -75.8817  |
    Et que les randonneurs suivants sont enregistrés :
      | courriel      | nom          | niveau        |
      | ava@cairn.ca  | Ava Kami     | EXPERT        |
      | ben@cairn.ca  | Ben Okafor   | DEBUTANT      |
      | cleo@cairn.ca | Cléo Martin  | INTERMEDIAIRE |
      | dan@cairn.ca  | Dan Tremblay | AVANCE        |
      | fay@cairn.ca  | Fay Nguyen   | INTERMEDIAIRE |
    Et que les randonnées suivantes existent :
      | id  | titre            | sentier | organisateur | debut            | limite           | capacite | statut   |
      | H-1 | Les Loups        | S-01    | ava@cairn.ca | 2026-12-20 09:00 | 2026-12-15 23:59 | 2        | FERMEE   |
      | H-2 | Loups dans 3 j   | S-01    | ava@cairn.ca | 2026-12-22 09:00 | 2026-12-18 23:59 | 10       | FERMEE   |
      | H-3 | Loups annulés    | S-01    | ava@cairn.ca | 2026-12-20 13:00 | 2026-12-15 23:59 | 10       | ANNULEE  |
    Et que les inscriptions suivantes existent :
      | id  | randonnee | randonneur    | horodatage       | statut     |
      | I-1 | H-1       | dan@cairn.ca  | 2026-11-20 08:00 | CONFIRMEE  |
      | I-2 | H-1       | cleo@cairn.ca | 2026-11-20 09:00 | CONFIRMEE  |
      | I-3 | H-1       | fay@cairn.ca  | 2026-11-21 08:00 | EN_ATTENTE |
      | I-4 | H-1       | ben@cairn.ca  | 2026-11-19 08:00 | ANNULEE    |

  Scénario: Rappel sans avertissement lorsque aucune précipitation n'est prévue
    Étant donné que le service météo prévoit "Ensoleillé, -5 °C" sans précipitations
    Quand le système envoie le rappel de la randonnée "H-1"
    Alors la commande est acceptée
    Et 2 courriels ont été envoyés
    Et un courriel "RAPPEL" a été envoyé à "dan@cairn.ca"
    Et un courriel "RAPPEL" a été envoyé à "cleo@cairn.ca"
    Et le courriel envoyé à "dan@cairn.ca" contient "2026-12-20 à 09:00"
    Et le courriel envoyé à "dan@cairn.ca" contient "Sentier des Loups"
    Et le courriel envoyé à "dan@cairn.ca" contient "45.5938, -75.8817"
    Et le courriel envoyé à "dan@cairn.ca" ne contient pas "AVERTISSEMENT"
    Et aucun courriel n'a été envoyé à "fay@cairn.ca"
    Et aucun courriel n'a été envoyé à "ben@cairn.ca"
    Et l'événement "NotificationPreparee" a été émis 2 fois

  Plan du scénario: Rappel avec avertissement lorsque <precipitation> est prévue
    Étant donné que le service météo prévoit de la <precipitation> : "<description>"
    Quand le système envoie le rappel de la randonnée "H-1"
    Alors la commande est acceptée
    Et le courriel envoyé à "cleo@cairn.ca" contient "AVERTISSEMENT MÉTÉO"
    Et le courriel envoyé à "cleo@cairn.ca" contient "<description>"

    Exemples:
      | precipitation | description                 |
      | pluie         | Pluie verglaçante, 15 mm    |
      | neige         | Neige abondante, 20 cm      |

  Scénario: Rappel envoyé sans avertissement si le service météo est indisponible
    Étant donné que le service météo est indisponible
    Quand le système envoie le rappel de la randonnée "H-1"
    Alors la commande est acceptée
    Et 2 courriels ont été envoyés
    Et le courriel envoyé à "dan@cairn.ca" ne contient pas "AVERTISSEMENT"

  Plan du scénario: Rappel refusé — <cas>
    Quand le système envoie le rappel de la randonnée "<randonnee>"
    Alors la commande est refusée
    Et aucun courriel n'a été envoyé
    Et aucun événement n'a été émis

    Exemples:
      | cas                                 | randonnee |
      | la randonnée n'a pas lieu demain    | H-2       |
      | la randonnée est annulée            | H-3       |
      | la randonnée n'existe pas           | H-99      |
