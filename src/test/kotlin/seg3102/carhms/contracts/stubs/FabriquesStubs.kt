package seg3102.carhms.contracts.stubs

import seg3102.carhms.domain.randonnees.objetsvaleurs.PointRencontre
import seg3102.carhms.domain.authentification.entites.Utilisateur
import seg3102.carhms.domain.authentification.fabriques.UtilisateurFactory
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.communications.entites.Notification
import seg3102.carhms.domain.communications.fabriques.NotificationFactory
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.inscriptions.entites.Inscription
import seg3102.carhms.domain.inscriptions.fabriques.InscriptionFactory
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import seg3102.carhms.domain.randonnees.entites.Randonnee
import seg3102.carhms.domain.randonnees.fabriques.RandonneeFactory
import seg3102.carhms.domain.randonneurs.entites.Randonneur
import seg3102.carhms.domain.randonneurs.fabriques.RandonneurFactory
import seg3102.carhms.domain.randonneurs.objetsvaleurs.Adresse
import seg3102.carhms.domain.randonneurs.objetsvaleurs.ContactUrgence
import seg3102.carhms.domain.randonneurs.objetsvaleurs.Courriel
import seg3102.carhms.domain.randonneurs.objetsvaleurs.Decharge
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.atomic.AtomicInteger

/** Stubs des fabriques : ils attribuent des identifiants séquentiels lisibles dans les rapports de test. */
class GenerateurIds {
    private val compteur = AtomicInteger()
    fun prochain(prefixe: String) = "$prefixe-NEW-${compteur.incrementAndGet()}"
}

class RandonneurFactoryStub(private val ids: GenerateurIds) : RandonneurFactory {
    override fun creerRandonneur(
        courriel: Courriel, nom: String, telephone: String, adresse: Adresse, dateNaissance: LocalDate,
        contactUrgence: ContactUrgence, niveau: NiveauHabilete, decharge: Decharge, maintenant: LocalDateTime
    ) = Randonneur.creer(ids.prochain("RD"), courriel, nom, telephone, adresse, dateNaissance, contactUrgence, niveau, decharge, maintenant)
}

class UtilisateurFactoryStub(private val ids: GenerateurIds) : UtilisateurFactory {
    override fun creerUtilisateur(courriel: String, motDePasse: String, roles: Set<Role>, maintenant: LocalDateTime) =
        Utilisateur.creer(ids.prochain("U"), courriel, hacher(motDePasse), roles, maintenant)

    companion object {
        fun hacher(motDePasse: String) = "{stub}" + motDePasse.reversed().hashCode().toString(16)
    }
}

class RandonneeFactoryStub(private val ids: GenerateurIds) : RandonneeFactory {
    override fun creerRandonnee(
        titre: String, description: String, sentierId: String, organisateurId: String, debut: LocalDateTime,
        duree: Duration, dateLimite: LocalDateTime, capacite: Int, difficulte: Difficulte, creePar: String,
        maintenant: LocalDateTime, pointRencontre: PointRencontre?
    ) = Randonnee.creer(ids.prochain("H"), titre, description, sentierId, organisateurId, debut, duree, dateLimite, capacite, difficulte, creePar, maintenant, pointRencontre)
}

class InscriptionFactoryStub(private val ids: GenerateurIds) : InscriptionFactory {
    override fun creerInscription(randonneeId: String, randonneurId: String, statut: StatutInscription, positionAttente: Int?, maintenant: LocalDateTime) =
        Inscription.creer(ids.prochain("I"), randonneeId, randonneurId, statut, positionAttente, maintenant)
}

class NotificationFactoryStub(private val ids: GenerateurIds) : NotificationFactory {
    override fun creerNotification(destinataire: String, type: TypeNotification, sujet: String, corps: String, maintenant: LocalDateTime) =
        Notification.creer(ids.prochain("N"), destinataire, type, sujet, corps, maintenant)
}
