# language: fr
Fonctionnalité: Créer une randonnée — contrat de la commande createHike(req: CreateHikeDto)
  Préconditions : l'organisateur a une adhésion active et une certification de chef valide à la date de la
  randonnée, avec un niveau d'organisateur au moins égal à la difficulté du sentier; le sentier existe dans les
  données de la CCN, permet la randonnée et est ouvert à cette date; la date limite d'inscription précède la
  randonnée d'au plus deux semaines; les dates sont futures; la capacité et la durée sont positives.
  Postconditions : une randonnée a été créée avec un nouvel identifiant (création d'instance), ses attributs ont
  été initialisés depuis req (modification d'attributs), elle référence son sentier et son organisateur par id
  (création d'association), son statut est OUVERTE et l'organisateur est consigné dans l'historique;
  l'événement RandonneeCreee a été émis.

  Contexte:
    Étant donné que nous sommes le "2026-12-01 10:00"
    Et que les sentiers suivants sont publiés par la CCN :
      | id   | nom                   | difficulte     | saison      | permise |
      | S-01 | Sentier des Loups     | MODERE         | TOUTE_ANNEE | oui     |
      | S-02 | Sentier King          | DIFFICILE      | TOUTE_ANNEE | oui     |
      | S-03 | Promenade du canal    | FACILE         | ETE         | oui     |
      | S-04 | Piste cyclable Ottawa | FACILE         | TOUTE_ANNEE | non     |
      | S-05 | Crête de la Gatineau  | TRES_DIFFICILE | TOUTE_ANNEE | oui     |
    Et que les randonneurs suivants sont enregistrés :
      | courriel     | nom        | niveau | adhesion  |
      | ava@cairn.ca | Ava Kami   | EXPERT | ACTIVE    |
      | rio@cairn.ca | Rio Valden | AVANCE | ACTIVE    |
      | lee@cairn.ca | Lee Moreau | EXPERT | SUSPENDUE |
    Et que "ava@cairn.ca" est organisateur certifié de niveau "DIFFICILE" valide du "2026-01-01" au "2027-12-31"
    Et que "lee@cairn.ca" est organisateur certifié de niveau "DIFFICILE" valide du "2026-01-01" au "2027-12-31"

  Scénario: Un organisateur certifié crée une randonnée valide
    Quand "ava@cairn.ca" crée la randonnée "Les Loups en hiver" sur le sentier "S-01" le "2026-12-20 09:00" pour 180 minutes, limite "2026-12-15 23:59", capacité 12
    Alors la commande est acceptée
    Et la randonnée "Les Loups en hiver" a le statut "OUVERTE"
    Et la randonnée "Les Loups en hiver" a les attributs suivants :
      | sentier | organisateur | debut            | limite           | capacite | difficulte | duree |
      | S-01    | ava@cairn.ca | 2026-12-20 09:00 | 2026-12-15 23:59 | 12       | MODERE     | 180   |
    Et l'historique de la randonnée "Les Loups en hiver" indique "OUVERTE" par "ava@cairn.ca"
    Et l'événement "RandonneeCreee" a été émis 1 fois

  Scénario: La date limite peut précéder la randonnée d'exactement deux semaines
    Quand "ava@cairn.ca" crée la randonnée "King en janvier" sur le sentier "S-02" le "2027-01-20 09:00" pour 240 minutes, limite "2027-01-06 09:00", capacité 8
    Alors la commande est acceptée
    Et la randonnée "King en janvier" a le statut "OUVERTE"

  Plan du scénario: Création refusée — <cas>
    Quand "<organisateur>" crée la randonnée "Refusée" sur le sentier "<sentier>" le "<date>" pour <duree> minutes, limite "<limite>", capacité <capacite>
    Alors la commande est refusée
    Et aucune randonnée intitulée "Refusée" n'existe
    Et aucun événement n'a été émis

    Exemples:
      | cas                                          | organisateur | sentier | date             | duree | limite           | capacite |
      | le randonneur n'est pas organisateur         | rio@cairn.ca | S-01    | 2026-12-20 09:00 | 120   | 2026-12-15 23:59 | 10       |
      | l'adhésion de l'organisateur est suspendue   | lee@cairn.ca | S-01    | 2026-12-20 09:00 | 120   | 2026-12-15 23:59 | 10       |
      | niveau d'organisateur inférieur au sentier   | ava@cairn.ca | S-05    | 2026-12-20 09:00 | 120   | 2026-12-15 23:59 | 10       |
      | certification expirée à la date              | ava@cairn.ca | S-01    | 2028-01-10 09:00 | 120   | 2028-01-05 23:59 | 10       |
      | sentier hors saison                          | ava@cairn.ca | S-03    | 2026-12-20 09:00 | 120   | 2026-12-15 23:59 | 10       |
      | randonnée non permise sur le sentier         | ava@cairn.ca | S-04    | 2026-12-20 09:00 | 120   | 2026-12-15 23:59 | 10       |
      | sentier absent des données de la CCN         | ava@cairn.ca | S-99    | 2026-12-20 09:00 | 120   | 2026-12-15 23:59 | 10       |
      | date limite plus de deux semaines avant      | ava@cairn.ca | S-01    | 2026-12-20 09:00 | 120   | 2026-12-05 23:59 | 10       |
      | date limite après le début                   | ava@cairn.ca | S-01    | 2026-12-20 09:00 | 120   | 2026-12-21 08:00 | 10       |
      | randonnée dans le passé                      | ava@cairn.ca | S-01    | 2026-11-28 09:00 | 120   | 2026-11-25 23:59 | 10       |
      | capacité nulle                               | ava@cairn.ca | S-01    | 2026-12-20 09:00 | 120   | 2026-12-15 23:59 | 0        |
      | durée nulle                                  | ava@cairn.ca | S-01    | 2026-12-20 09:00 | 0     | 2026-12-15 23:59 | 10       |

  # Fonctionnalité bonus du livrable 3 : point de rencontre choisi sur la carte.
  # Postcondition supplémentaire : le point de rencontre de la randonnée est celui choisi par l'organisateur ou,
  # à défaut, le point de départ du sentier publié par la CCN. Précondition : il est à moins de 15 km de ce départ.

  Scénario: Le point de rencontre choisi sur la carte est conservé
    Quand "ava@cairn.ca" crée la randonnée "Rendez-vous P8" sur le sentier "S-01" le "2026-12-20 09:00" pour 180 minutes, limite "2026-12-15 23:59", capacité 12, point de rencontre "45.52,-75.88"
    Alors la commande est acceptée
    Et le point de rencontre de la randonnée "Rendez-vous P8" est "45.52,-75.88"

  Scénario: Sans point choisi, le point de départ du sentier est retenu
    Quand "ava@cairn.ca" crée la randonnée "Départ du sentier" sur le sentier "S-01" le "2026-12-20 09:00" pour 180 minutes, limite "2026-12-15 23:59", capacité 12
    Alors la commande est acceptée
    Et le point de rencontre de la randonnée "Départ du sentier" est "45.5,-75.9"

  Plan du scénario: Point de rencontre refusé — <cas>
    Quand "ava@cairn.ca" crée la randonnée "Refusée" sur le sentier "S-01" le "2026-12-20 09:00" pour 180 minutes, limite "2026-12-15 23:59", capacité 12, point de rencontre "<point>"
    Alors la commande est refusée
    Et aucune randonnée intitulée "Refusée" n'existe
    Et aucun événement n'a été émis

    Exemples:
      | cas                                   | point        |
      | à plus de 15 km du départ du sentier  | 46.5,-75.9   |
      | coordonnées hors des limites          | 95.0,-75.9   |
