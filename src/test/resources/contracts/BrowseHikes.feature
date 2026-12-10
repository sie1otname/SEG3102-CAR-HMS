# language: fr
Fonctionnalité: Parcourir les randonnées — contrat de la requête browseHikes(req: BrowseHikesDto)
  Acteurs : visiteur ou utilisateur enregistré.
  Préconditions : aucune (la consultation des randonnées ouvertes ne requiert pas d'authentification).
  Postconditions : aucune modification de l'état du système (requête); les randonnées à venir OUVERTE ou COMPLETE
  qui respectent les filtres (nom de sentier, date, difficulté) sont retournées triées par date, avec le sentier,
  l'organisateur et le nombre de places restantes; pour un randonneur connecté, la compatibilité avec son niveau
  d'habileté est indiquée.

  Contexte:
    Étant donné que nous sommes le "2026-12-01 10:00"
    Et que les sentiers suivants sont publiés par la CCN :
      | id   | nom                  | difficulte     | saison      |
      | S-01 | Sentier des Loups    | MODERE         | TOUTE_ANNEE |
      | S-02 | Sentier King         | DIFFICILE      | TOUTE_ANNEE |
      | S-05 | Crête de la Gatineau | TRES_DIFFICILE | TOUTE_ANNEE |
    Et que les randonneurs suivants sont enregistrés :
      | courriel      | nom          | niveau        |
      | ava@cairn.ca  | Ava Kami     | EXPERT        |
      | ben@cairn.ca  | Ben Okafor   | DEBUTANT      |
      | cleo@cairn.ca | Cléo Martin  | INTERMEDIAIRE |
      | dan@cairn.ca  | Dan Tremblay | AVANCE        |
    Et que les randonnées suivantes existent :
      | id  | titre                      | sentier | organisateur | debut            | limite           | capacite | statut   |
      | H-1 | Les Loups au lever du jour | S-01    | ava@cairn.ca | 2026-12-20 09:00 | 2026-12-15 23:59 | 10       | OUVERTE  |
      | H-2 | King en raquettes          | S-02    | ava@cairn.ca | 2026-12-12 08:00 | 2026-12-05 23:59 | 2        | COMPLETE |
      | H-3 | Crête du solstice          | S-05    | ava@cairn.ca | 2026-12-27 07:00 | 2026-12-20 23:59 | 8        | OUVERTE  |
      | H-4 | Loups annulés              | S-01    | ava@cairn.ca | 2026-12-21 09:00 | 2026-12-15 23:59 | 10       | ANNULEE  |
      | H-5 | Loups fermés               | S-01    | ava@cairn.ca | 2026-12-03 09:00 | 2026-11-30 23:59 | 10       | FERMEE   |
    Et que les inscriptions suivantes existent :
      | id  | randonnee | randonneur    | horodatage       | statut     |
      | I-1 | H-1       | dan@cairn.ca  | 2026-11-20 08:00 | CONFIRMEE  |
      | I-2 | H-1       | cleo@cairn.ca | 2026-11-20 09:00 | CONFIRMEE  |
      | I-3 | H-1       | ben@cairn.ca  | 2026-11-20 10:00 | ANNULEE    |
      | I-4 | H-2       | dan@cairn.ca  | 2026-11-21 08:00 | CONFIRMEE  |
      | I-5 | H-2       | cleo@cairn.ca | 2026-11-21 09:00 | CONFIRMEE  |

  Scénario: Lister toutes les randonnées ouvertes triées par date
    Quand un visiteur parcourt les randonnées sans filtre
    Alors les randonnées suivantes sont affichées dans cet ordre :
      | titre                      | sentier              | organisateur | places restantes | statut   |
      | King en raquettes          | Sentier King         | Ava Kami     | 0                | COMPLETE |
      | Les Loups au lever du jour | Sentier des Loups    | Ava Kami     | 8                | OUVERTE  |
      | Crête du solstice          | Crête de la Gatineau | Ava Kami     | 8                | OUVERTE  |
    Et aucun événement n'a été émis

  Scénario: Rechercher par nom de sentier
    Quand un visiteur recherche les randonnées du sentier "loups"
    Alors les randonnées suivantes sont affichées dans cet ordre :
      | titre                      |
      | Les Loups au lever du jour |

  Scénario: Rechercher par date
    Quand un visiteur recherche les randonnées du "2026-12-27"
    Alors les randonnées suivantes sont affichées dans cet ordre :
      | titre             |
      | Crête du solstice |

  Scénario: Rechercher par difficulté
    Quand un visiteur recherche les randonnées de difficulté "DIFFICILE"
    Alors les randonnées suivantes sont affichées dans cet ordre :
      | titre             |
      | King en raquettes |

  Scénario: Un randonneur connecté voit les randonnées correspondant à son niveau
    Quand le randonneur connecté "cleo@cairn.ca" parcourt les randonnées
    Alors les randonnées suivantes sont affichées dans cet ordre :
      | titre                      | compatible |
      | King en raquettes          | oui        |
      | Les Loups au lever du jour | oui        |
      | Crête du solstice          | non        |

  Plan du scénario: Aucune randonnée ne correspond — <cas>
    Quand un visiteur recherche les randonnées <filtre>
    Alors aucune randonnée n'est affichée

    Exemples:
      | cas                    | filtre                       |
      | sentier inconnu        | du sentier "Inexistant"      |
      | date sans randonnée    | du "2026-12-25"              |
      | difficulté inconnue    | de difficulté "EXTREME"      |
