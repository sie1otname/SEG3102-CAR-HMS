# language: fr
Fonctionnalité: Enregistrer un randonneur — contrat de la commande registerHiker(req: RegisterHikerDto)
  Acteur : visiteur membre du club.
  Préconditions : le code d'invitation existe et n'a pas été utilisé; aucun randonneur ni compte n'utilise le
  courriel; le courriel, le niveau et les informations obligatoires sont valides; la décharge de responsabilité est
  acceptée, par un tuteur légal (nom consigné) si le randonneur a moins de 18 ans.
  Postconditions : un randonneur a été créé avec un nouvel identifiant (création d'instance), ses informations
  initialisées depuis req, une adhésion ACTIVE et sa décharge (création d'associations); le code d'invitation est
  marqué comme utilisé par ce randonneur; un compte utilisateur avec le rôle RANDONNEUR et un mot de passe haché a
  été créé; les événements RandonneurEnregistre, CodeInvitationUtilise et CompteUtilisateurCree ont été émis.

  Contexte:
    Étant donné que nous sommes le "2026-12-01 10:00"
    Et que les randonneurs suivants sont enregistrés :
      | courriel     | nom      | niveau |
      | ava@cairn.ca | Ava Kami | EXPERT |
    Et que les codes d'invitation suivants existent :
      | code       | utilise par |
      | CAIRN-001  |             |
      | CAIRN-002  |             |
      | CAIRN-USED | RD-1        |

  Scénario: Un membre adulte s'enregistre comme randonneur
    Quand "zoe@cairn.ca" s'enregistre avec le code "CAIRN-001", le mot de passe "Sentier2026!", né le "1995-04-12", niveau "INTERMEDIAIRE", décharge "acceptée" et tuteur ""
    Alors la commande est acceptée
    Et le randonneur "zoe@cairn.ca" existe avec une adhésion "ACTIVE" et le niveau "INTERMEDIAIRE"
    Et le code d'invitation "CAIRN-001" est utilisé par "zoe@cairn.ca"
    Et un compte utilisateur "zoe@cairn.ca" avec le rôle "RANDONNEUR" existe et son mot de passe "Sentier2026!" est haché
    Et l'événement "RandonneurEnregistre" a été émis 1 fois
    Et l'événement "CodeInvitationUtilise" a été émis 1 fois
    Et l'événement "CompteUtilisateurCree" a été émis 1 fois

  Scénario: Un membre mineur s'enregistre avec la décharge acceptée par son tuteur légal
    Quand "leo@cairn.ca" s'enregistre avec le code "CAIRN-002", le mot de passe "Raquette2026", né le "2012-05-01", niveau "DEBUTANT", décharge "acceptée" et tuteur "Marie Tremblay"
    Alors la commande est acceptée
    Et le randonneur "leo@cairn.ca" existe avec une adhésion "ACTIVE" et le niveau "DEBUTANT"
    Et la décharge de "leo@cairn.ca" a été acceptée par le tuteur "Marie Tremblay"

  Plan du scénario: Enregistrement refusé — <cas>
    Quand "<courriel>" s'enregistre avec le code "<code>", le mot de passe "<mdp>", né le "<naissance>", niveau "<niveau>", décharge "<decharge>" et tuteur "<tuteur>"
    Alors la commande est refusée
    Et aucun nouveau randonneur n'a été enregistré
    Et aucun compte utilisateur n'a été créé
    Et aucun événement n'a été émis

    Exemples:
      | cas                                | courriel        | code       | mdp          | naissance  | niveau        | decharge  | tuteur |
      | code d'invitation inconnu          | zoe@cairn.ca    | FAUX-123   | Sentier2026! | 1995-04-12 | INTERMEDIAIRE | acceptée  |        |
      | code d'invitation déjà utilisé     | zoe@cairn.ca    | CAIRN-USED | Sentier2026! | 1995-04-12 | INTERMEDIAIRE | acceptée  |        |
      | courriel déjà utilisé              | ava@cairn.ca    | CAIRN-001  | Sentier2026! | 1995-04-12 | INTERMEDIAIRE | acceptée  |        |
      | décharge refusée                   | zoe@cairn.ca    | CAIRN-001  | Sentier2026! | 1995-04-12 | INTERMEDIAIRE | refusée   |        |
      | mineur sans tuteur légal           | leo@cairn.ca    | CAIRN-001  | Sentier2026! | 2012-05-01 | DEBUTANT      | acceptée  |        |
      | courriel invalide                  | pas-un-courriel | CAIRN-001  | Sentier2026! | 1995-04-12 | INTERMEDIAIRE | acceptée  |        |
      | mot de passe trop court            | zoe@cairn.ca    | CAIRN-001  | court        | 1995-04-12 | INTERMEDIAIRE | acceptée  |        |
      | niveau d'habileté inconnu          | zoe@cairn.ca    | CAIRN-001  | Sentier2026! | 1995-04-12 | LEGENDAIRE    | acceptée  |        |
      | date de naissance future           | zoe@cairn.ca    | CAIRN-001  | Sentier2026! | 2027-01-01 | INTERMEDIAIRE | acceptée  |        |
