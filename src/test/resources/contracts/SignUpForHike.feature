# language: fr
Fonctionnalité: S'inscrire à une randonnée — contrat de la commande signUpForHike(req: SignUpForHikeDto)
  Préconditions : le randonneur existe et son adhésion est active; la randonnée existe, est OUVERTE ou COMPLETE et
  sa date limite n'est pas passée; sa difficulté est au plus d'un niveau supérieure au niveau d'habileté du
  randonneur; le randonneur n'y est pas déjà inscrit.
  Postconditions : une inscription a été créée (création d'instance) avec l'heure de l'inscription, associée à la
  randonnée et au randonneur par id (création d'association); son statut est CONFIRMEE s'il restait une place,
  sinon EN_ATTENTE (liste d'attente FIFO); si la dernière place a été prise, la randonnée est devenue COMPLETE et
  le randonneur est consigné dans l'historique; les événements InscriptionConfirmee ou InscriptionMiseEnAttente
  (et RandonneeDevenueComplete) ont été émis; un courriel de confirmation ou de position en liste d'attente a été envoyé.

  Contexte:
    Étant donné que nous sommes le "2026-12-01 10:00"
    Et que les sentiers suivants sont publiés par la CCN :
      | id   | nom                  | difficulte     | saison      |
      | S-01 | Sentier des Loups    | MODERE         | TOUTE_ANNEE |
      | S-02 | Sentier King         | DIFFICILE      | TOUTE_ANNEE |
      | S-05 | Crête de la Gatineau | TRES_DIFFICILE | TOUTE_ANNEE |
    Et que les randonneurs suivants sont enregistrés :
      | courriel      | nom          | niveau        | adhesion  |
      | ava@cairn.ca  | Ava Kami     | EXPERT        | ACTIVE    |
      | ben@cairn.ca  | Ben Okafor   | DEBUTANT      | ACTIVE    |
      | cleo@cairn.ca | Cléo Martin  | INTERMEDIAIRE | ACTIVE    |
      | dan@cairn.ca  | Dan Tremblay | AVANCE        | ACTIVE    |
      | eve@cairn.ca  | Ève Roy      | AVANCE        | SUSPENDUE |
      | fay@cairn.ca  | Fay Nguyen   | INTERMEDIAIRE | ACTIVE    |
    Et que les randonnées suivantes existent :
      | id  | titre              | sentier | organisateur | debut            | limite           | capacite | statut   |
      | H-1 | Les Loups          | S-01    | ava@cairn.ca | 2026-12-20 09:00 | 2026-12-15 23:59 | 2        | OUVERTE  |
      | H-2 | King en raquettes  | S-02    | ava@cairn.ca | 2026-12-21 09:00 | 2026-12-15 23:59 | 10       | OUVERTE  |
      | H-3 | Crête fermée       | S-01    | ava@cairn.ca | 2026-12-05 09:00 | 2026-11-30 23:59 | 10       | FERMEE   |
      | H-4 | Sortie annulée     | S-01    | ava@cairn.ca | 2026-12-22 09:00 | 2026-12-18 23:59 | 10       | ANNULEE  |
      | H-5 | Grande crête       | S-05    | ava@cairn.ca | 2026-12-23 09:00 | 2026-12-18 23:59 | 10       | OUVERTE  |
      | H-6 | Loups complets     | S-01    | ava@cairn.ca | 2026-12-27 09:00 | 2026-12-20 23:59 | 2        | COMPLETE |
    Et que les inscriptions suivantes existent :
      | id  | randonnee | randonneur    | horodatage       | statut     |
      | I-1 | H-6       | dan@cairn.ca  | 2026-11-20 08:00 | CONFIRMEE  |
      | I-2 | H-6       | fay@cairn.ca  | 2026-11-21 08:00 | CONFIRMEE  |
      | I-3 | H-6       | ben@cairn.ca  | 2026-11-22 08:00 | EN_ATTENTE |

  Scénario: Inscription confirmée lorsqu'il reste des places
    Quand "cleo@cairn.ca" s'inscrit à la randonnée "H-1"
    Alors la commande est acceptée
    Et l'inscription de "cleo@cairn.ca" à la randonnée "H-1" a le statut "CONFIRMEE"
    Et la randonnée "H-1" a le statut "OUVERTE"
    Et l'événement "InscriptionConfirmee" a été émis
    Et l'événement "RandonneeDevenueComplete" n'a pas été émis
    Et un courriel "CONFIRMATION_INSCRIPTION" a été envoyé à "cleo@cairn.ca"

  Scénario: La dernière place rend la randonnée complète
    Étant donné que "dan@cairn.ca" s'inscrit à la randonnée "H-1"
    Quand "cleo@cairn.ca" s'inscrit à la randonnée "H-1"
    Alors la commande est acceptée
    Et l'inscription de "cleo@cairn.ca" à la randonnée "H-1" a le statut "CONFIRMEE"
    Et la randonnée "H-1" a le statut "COMPLETE"
    Et l'historique de la randonnée "H-1" indique "COMPLETE" par "cleo@cairn.ca"
    Et l'événement "RandonneeDevenueComplete" a été émis 1 fois

  Scénario: Une randonnée complète place l'inscription en liste d'attente selon l'ordre d'arrivée
    Quand "cleo@cairn.ca" s'inscrit à la randonnée "H-6"
    Alors la commande est acceptée
    Et l'inscription de "cleo@cairn.ca" à la randonnée "H-6" a le statut "EN_ATTENTE"
    Et la randonnée "H-6" a le statut "COMPLETE"
    Et l'événement "InscriptionMiseEnAttente" a été émis
    Et un courriel "MISE_EN_ATTENTE" a été envoyé à "cleo@cairn.ca"
    Et le courriel envoyé à "cleo@cairn.ca" contient "position 2"

  Scénario: Un randonneur peut s'inscrire à une difficulté d'un niveau au-dessus du sien
    Quand "cleo@cairn.ca" s'inscrit à la randonnée "H-2"
    Alors la commande est acceptée
    Et l'inscription de "cleo@cairn.ca" à la randonnée "H-2" a le statut "CONFIRMEE"

  Scénario: L'indisponibilité du service de courriel ne bloque pas l'inscription
    Étant donné que le service de courriel est indisponible
    Quand "cleo@cairn.ca" s'inscrit à la randonnée "H-1"
    Alors la commande est acceptée
    Et l'inscription de "cleo@cairn.ca" à la randonnée "H-1" a le statut "CONFIRMEE"
    Et l'événement "EnvoiNotificationEchoue" a été émis
    Et aucun courriel n'a été envoyé

  Plan du scénario: Inscription refusée — <cas>
    Quand "<randonneur>" s'inscrit à la randonnée "<randonnee>"
    Alors la commande est refusée
    Et aucune inscription de "<randonneur>" à la randonnée "<randonnee>" n'existe
    Et aucun événement n'a été émis
    Et aucun courriel n'a été envoyé

    Exemples:
      | cas                                        | randonneur        | randonnee |
      | difficulté de deux niveaux au-dessus        | ben@cairn.ca      | H-2       |
      | difficulté trop élevée pour intermédiaire   | cleo@cairn.ca     | H-5       |
      | adhésion suspendue                          | eve@cairn.ca      | H-1       |
      | randonnée fermée                            | cleo@cairn.ca     | H-3       |
      | randonnée annulée                           | cleo@cairn.ca     | H-4       |
      | randonneur déjà inscrit                     | dan@cairn.ca      | H-6       |
      | randonneur inconnu                          | inconnu@cairn.ca  | H-1       |
      | randonnée inexistante                       | cleo@cairn.ca     | H-99      |
