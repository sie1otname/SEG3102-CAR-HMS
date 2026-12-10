# language: fr
Fonctionnalité: Mettre à jour un randonneur — contrat de la commande updateHiker(req: UpdateHikerDto)
  Acteurs : le randonneur (ses propres informations) ou un administrateur (adhésion, certification).
  Préconditions : le randonneur existe; au moins une information est fournie; les informations personnelles
  (nom, téléphone, adresse, niveau d'habileté) ne sont modifiées que par le randonneur lui-même; le statut
  d'adhésion et la certification de chef ne sont modifiés que par un administrateur; les valeurs sont valides
  (niveau connu, certification avec une expiration postérieure à la délivrance).
  Postconditions : les attributs fournis ont été modifiés; une certification enregistrée fait du randonneur un
  organisateur de randonnée (création d'association); les événements ProfilRandonneurModifie,
  StatutAdhesionModifie ou OrganisateurCertifie ont été émis.

  Contexte:
    Étant donné que nous sommes le "2026-12-01 10:00"
    Et que les randonneurs suivants sont enregistrés :
      | courriel      | nom          | niveau        | telephone    |
      | cleo@cairn.ca | Cléo Martin  | INTERMEDIAIRE | 613-555-0101 |
      | dan@cairn.ca  | Dan Tremblay | AVANCE        | 613-555-0102 |
    Et que "admin@cairn.ca" est un administrateur

  Scénario: Le randonneur met à jour ses informations personnelles
    Quand "cleo@cairn.ca" modifie le téléphone "613-555-0199" et le niveau "AVANCE" de "cleo@cairn.ca"
    Alors la commande est acceptée
    Et le téléphone de "cleo@cairn.ca" est "613-555-0199" et son niveau est "AVANCE"
    Et l'événement "ProfilRandonneurModifie" a été émis 1 fois

  Scénario: Un administrateur suspend l'adhésion d'un randonneur
    Quand "admin@cairn.ca" modifie le champ "statut" de "cleo@cairn.ca" avec "SUSPENDUE"
    Alors la commande est acceptée
    Et l'adhésion de "cleo@cairn.ca" est "SUSPENDUE"
    Et l'événement "StatutAdhesionModifie" a été émis 1 fois

  Scénario: Un administrateur enregistre une certification de chef, ce qui fait du randonneur un organisateur
    Quand "admin@cairn.ca" certifie "dan@cairn.ca" organisateur de niveau "DIFFICILE" avec le certificat "CERT-2026-07" valide du "2026-12-01" au "2028-11-30"
    Alors la commande est acceptée
    Et "dan@cairn.ca" est organisateur avec le certificat "CERT-2026-07" de niveau "DIFFICILE" expirant le "2028-11-30"
    Et l'événement "OrganisateurCertifie" a été émis 1 fois

  Plan du scénario: Mise à jour refusée — <cas>
    Quand "<acteur>" modifie le champ "<champ>" de "<courriel>" avec "<valeur>"
    Alors la commande est refusée
    Et aucun événement n'a été émis

    Exemples:
      | cas                                                 | acteur         | champ     | courriel         | valeur       |
      | un randonneur modifie le profil d'un autre          | cleo@cairn.ca  | telephone | dan@cairn.ca     | 613-555-0000 |
      | un randonneur modifie son propre statut d'adhésion  | cleo@cairn.ca  | statut    | cleo@cairn.ca    | ACTIVE       |
      | un administrateur modifie des données personnelles  | admin@cairn.ca | telephone | cleo@cairn.ca    | 613-555-0000 |
      | niveau d'habileté inconnu                           | cleo@cairn.ca  | niveau    | cleo@cairn.ca    | LEGENDAIRE   |
      | statut d'adhésion inconnu                           | admin@cairn.ca | statut    | cleo@cairn.ca    | GELEE        |
      | nom vide                                            | cleo@cairn.ca  | nom       | cleo@cairn.ca    |              |
      | randonneur inexistant                               | admin@cairn.ca | statut    | inconnu@cairn.ca | SUSPENDUE    |

  Scénario: Un randonneur ne peut pas se certifier lui-même
    Quand "dan@cairn.ca" certifie "dan@cairn.ca" organisateur de niveau "DIFFICILE" avec le certificat "CERT-X" valide du "2026-12-01" au "2028-11-30"
    Alors la commande est refusée
    Et "dan@cairn.ca" n'est pas organisateur
    Et aucun événement n'a été émis

  Scénario: Une certification qui expire avant sa délivrance est refusée
    Quand "admin@cairn.ca" certifie "dan@cairn.ca" organisateur de niveau "DIFFICILE" avec le certificat "CERT-Y" valide du "2026-12-01" au "2026-06-30"
    Alors la commande est refusée
    Et "dan@cairn.ca" n'est pas organisateur
    Et aucun événement n'a été émis

  Scénario: Une mise à jour sans aucune information est refusée
    Quand "cleo@cairn.ca" soumet une mise à jour vide pour "cleo@cairn.ca"
    Alors la commande est refusée
    Et aucun événement n'a été émis
