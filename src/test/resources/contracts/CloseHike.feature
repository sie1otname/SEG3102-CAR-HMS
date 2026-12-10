# language: fr
Fonctionnalité: Fermer une randonnée — contrat de la commande closeHike(req: CloseHikeDto)
  Acteur : le système (déclencheur temporel à la date limite d'inscription).
  Préconditions : la randonnée existe, est OUVERTE ou COMPLETE et sa date limite d'inscription est atteinte.
  Postconditions : le statut de la randonnée est FERMEE et le système est consigné comme acteur dans l'historique;
  l'événement RandonneeFermee a été émis; aucune inscription ni annulation d'inscription n'est ensuite acceptée.

  Contexte:
    Étant donné que nous sommes le "2026-12-16 00:00"
    Et que les sentiers suivants sont publiés par la CCN :
      | id   | nom               | difficulte | saison      |
      | S-01 | Sentier des Loups | MODERE     | TOUTE_ANNEE |
    Et que les randonneurs suivants sont enregistrés :
      | courriel      | nom          | niveau        |
      | ava@cairn.ca  | Ava Kami     | EXPERT        |
      | cleo@cairn.ca | Cléo Martin  | INTERMEDIAIRE |
      | dan@cairn.ca  | Dan Tremblay | AVANCE        |
    Et que les randonnées suivantes existent :
      | id  | titre           | sentier | organisateur | debut            | limite           | capacite | statut   |
      | H-1 | Loups ouverts   | S-01    | ava@cairn.ca | 2026-12-20 09:00 | 2026-12-15 23:59 | 10       | OUVERTE  |
      | H-2 | Loups complets  | S-01    | ava@cairn.ca | 2026-12-20 09:00 | 2026-12-15 23:59 | 1        | COMPLETE |
      | H-3 | Loups plus tard | S-01    | ava@cairn.ca | 2026-12-28 09:00 | 2026-12-18 23:59 | 10       | OUVERTE  |
      | H-4 | Loups annulés   | S-01    | ava@cairn.ca | 2026-12-20 09:00 | 2026-12-10 23:59 | 10       | ANNULEE  |
      | H-5 | Loups fermés    | S-01    | ava@cairn.ca | 2026-12-20 09:00 | 2026-12-10 23:59 | 10       | FERMEE   |
    Et que les inscriptions suivantes existent :
      | id  | randonnee | randonneur   | horodatage       | statut    |
      | I-1 | H-1       | dan@cairn.ca | 2026-11-20 08:00 | CONFIRMEE |

  Plan du scénario: Le système ferme une randonnée <statut> dont la date limite est atteinte
    Quand le système ferme la randonnée "<randonnee>"
    Alors la commande est acceptée
    Et la randonnée "<randonnee>" a le statut "FERMEE"
    Et l'historique de la randonnée "<randonnee>" indique "FERMEE" par "SYSTEME"
    Et l'événement "RandonneeFermee" a été émis 1 fois

    Exemples:
      | statut   | randonnee |
      | ouverte  | H-1       |
      | complète | H-2       |

  Scénario: Aucune inscription ni annulation n'est acceptée après la fermeture
    Étant donné que le système ferme la randonnée "H-1"
    Quand "cleo@cairn.ca" s'inscrit à la randonnée "H-1"
    Alors la commande est refusée
    Quand "dan@cairn.ca" annule l'inscription "I-1"
    Alors la commande est refusée
    Et l'inscription "I-1" a le statut "CONFIRMEE"

  Plan du scénario: Fermeture refusée — <cas>
    Quand le système ferme la randonnée "<randonnee>"
    Alors la commande est refusée
    Et la randonnée "<randonnee>" a le statut "<statut>"
    Et aucun événement n'a été émis

    Exemples:
      | cas                                  | randonnee | statut  |
      | la date limite n'est pas atteinte    | H-3       | OUVERTE |
      | la randonnée est annulée             | H-4       | ANNULEE |
      | la randonnée est déjà fermée         | H-5       | FERMEE  |

  Scénario: Fermeture refusée — la randonnée n'existe pas
    Quand le système ferme la randonnée "H-99"
    Alors la commande est refusée
    Et aucun événement n'a été émis
