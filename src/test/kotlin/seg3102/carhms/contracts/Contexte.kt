package seg3102.carhms.contracts

import seg3102.carhms.application.dtos.queries.HikeSummaryDto
import seg3102.carhms.application.usecases.implementation.*
import seg3102.carhms.contracts.stubs.*
import seg3102.carhms.domain.authentification.facade.AuthentificationFacadeImpl
import seg3102.carhms.domain.communications.facade.CommunicationsFacadeImpl
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacadeImpl
import seg3102.carhms.domain.randonnees.entites.Randonnee
import seg3102.carhms.domain.randonnees.facade.RandonneesFacadeImpl
import seg3102.carhms.domain.randonneurs.entites.Randonneur
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacadeImpl
import seg3102.carhms.domain.sentiers.facade.SentiersFacadeImpl
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Monde partagé d'un scénario (injecté par picocontainer dans toutes les classes d'étapes) :
 * stubs des dépôts, fabriques et services, façades réelles du domaine et réalisations des cas d'utilisation.
 */
class Contexte {
    val horloge = HorlogeReglable()
    val ids = GenerateurIds()
    val emetteur = EmetteurEvenementsStub()
    val serviceCourriel = ServiceCourrielStub()
    val serviceMeteo = ServiceMeteoStub()

    val sentierRepository = SentierRepositoryStub()
    val randonneurRepository = RandonneurRepositoryStub()
    val codeInvitationRepository = CodeInvitationRepositoryStub()
    val utilisateurRepository = UtilisateurRepositoryStub()
    val randonneeRepository = RandonneeRepositoryStub()
    val inscriptionRepository = InscriptionRepositoryStub()
    val notificationRepository = NotificationRepositoryStub()

    val sentiers = SentiersFacadeImpl(sentierRepository)
    val randonneurs = RandonneursFacadeImpl(randonneurRepository, codeInvitationRepository, RandonneurFactoryStub(ids), emetteur)
    val authentification = AuthentificationFacadeImpl(utilisateurRepository, UtilisateurFactoryStub(ids), emetteur)
    val randonnees = RandonneesFacadeImpl(randonneeRepository, RandonneeFactoryStub(ids), emetteur)
    val inscriptions = InscriptionsFacadeImpl(inscriptionRepository, InscriptionFactoryStub(ids), emetteur)
    val communications = CommunicationsFacadeImpl(notificationRepository, NotificationFactoryStub(ids), emetteur)
    val notificateur = Notificateur(communications, serviceCourriel)

    val creerRandonnee = CreerRandonneeImpl(randonneurs, sentiers, randonnees, horloge)
    val inscrireRandonnee = InscrireRandonneeImpl(randonneurs, randonnees, inscriptions, sentiers, notificateur, horloge)
    val annulerInscription = AnnulerInscriptionImpl(randonneurs, randonnees, inscriptions, sentiers, notificateur, horloge)
    val enregistrerRandonneur = EnregistrerRandonneurImpl(randonneurs, authentification, horloge)
    val mettreAJourRandonneur = MettreAJourRandonneurImpl(randonneurs, authentification, horloge)
    val fermerRandonnee = FermerRandonneeImpl(randonnees, horloge)
    val envoyerRappel = EnvoyerRappelImpl(randonnees, sentiers, inscriptions, randonneurs, notificateur, serviceMeteo, horloge)
    val annulerRandonnee = AnnulerRandonneeImpl(randonnees, randonneurs, authentification, inscriptions, sentiers, notificateur, horloge)
    val parcourirRandonnees = ParcourirRandonneesImpl(randonnees, sentiers, inscriptions, randonneurs, horloge)

    var maintenant: LocalDateTime = LocalDateTime.of(2026, 12, 1, 10, 0)
        set(value) { field = value; horloge.regler(value) }

    var resultat: Boolean? = null
    var resultatRecherche: List<HikeSummaryDto>? = null
    var nombreRandonneursInitial = 0
    var nombreUtilisateursInitial = 0

    init { horloge.regler(maintenant) }

    fun randonneur(courriel: String): Randonneur =
        randonneurRepository.findByCourriel(courriel) ?: error("Randonneur $courriel absent du jeu de données")

    fun randonneeParIdOuTitre(cle: String): Randonnee? =
        randonneeRepository.findById(cle) ?: randonneeRepository.randonnees.values.firstOrNull { it.titre == cle }

    /** Exécute une commande; une méthode non implémentée (TODO) fait échouer le contrat. */
    fun executer(commande: () -> Boolean) {
        nombreRandonneursInitial = randonneurRepository.randonneurs.size
        nombreUtilisateursInitial = utilisateurRepository.utilisateurs.size
        resultat = commande()
    }

    companion object {
        private val FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        fun dateHeure(texte: String): LocalDateTime = LocalDateTime.parse(texte.trim(), FORMAT)
    }
}
