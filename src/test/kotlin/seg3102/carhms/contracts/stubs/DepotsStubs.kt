package seg3102.carhms.contracts.stubs

import seg3102.carhms.domain.authentification.depots.UtilisateurRepository
import seg3102.carhms.domain.authentification.entites.Utilisateur
import seg3102.carhms.domain.communications.depots.NotificationRepository
import seg3102.carhms.domain.communications.entites.Notification
import seg3102.carhms.domain.inscriptions.depots.InscriptionRepository
import seg3102.carhms.domain.inscriptions.entites.Inscription
import seg3102.carhms.domain.randonnees.depots.RandonneeRepository
import seg3102.carhms.domain.randonnees.entites.Randonnee
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee
import seg3102.carhms.domain.randonneurs.depots.CodeInvitationRepository
import seg3102.carhms.domain.randonneurs.depots.RandonneurRepository
import seg3102.carhms.domain.randonneurs.entites.CodeInvitation
import seg3102.carhms.domain.randonneurs.entites.Randonneur
import seg3102.carhms.domain.sentiers.depots.SentierRepository
import seg3102.carhms.domain.sentiers.entites.Sentier

/** Dépôts en mémoire (stubs) : l'ordre d'insertion est conservé (LinkedHashMap). */
class SentierRepositoryStub : SentierRepository {
    val sentiers = linkedMapOf<String, Sentier>()
    override fun findById(id: String) = sentiers[id]
    override fun findByNomContenant(nom: String) = sentiers.values.filter { it.nom.contains(nom, ignoreCase = true) }
    override fun findAll() = sentiers.values.toList()
}

class RandonneurRepositoryStub : RandonneurRepository {
    val randonneurs = linkedMapOf<String, Randonneur>()
    override fun findById(id: String) = randonneurs[id]
    override fun findByCourriel(courriel: String) = randonneurs.values.firstOrNull { it.courriel.valeur == courriel }
    override fun existsByCourriel(courriel: String) = findByCourriel(courriel) != null
    override fun findAll() = randonneurs.values.toList()
    override fun save(randonneur: Randonneur) { randonneurs[randonneur.id] = randonneur }
}

class CodeInvitationRepositoryStub : CodeInvitationRepository {
    val codes = linkedMapOf<String, CodeInvitation>()
    override fun findByCode(code: String) = codes[code]
    override fun save(code: CodeInvitation) { codes[code.code] = code }
}

class UtilisateurRepositoryStub : UtilisateurRepository {
    val utilisateurs = linkedMapOf<String, Utilisateur>()
    override fun findByCourriel(courriel: String) = utilisateurs[courriel]
    override fun existsByCourriel(courriel: String) = courriel in utilisateurs
    override fun save(utilisateur: Utilisateur) { utilisateurs[utilisateur.courriel] = utilisateur }
}

class RandonneeRepositoryStub : RandonneeRepository {
    val randonnees = linkedMapOf<String, Randonnee>()
    override fun findById(id: String) = randonnees[id]
    override fun findByStatutIn(statuts: Set<StatutRandonnee>) = randonnees.values.filter { it.statut in statuts }
    override fun findAll() = randonnees.values.toList()
    override fun findBySentier(sentierId: String) = randonnees.values.filter { it.sentierId == sentierId }
    override fun findByOrganisateur(organisateurId: String) = randonnees.values.filter { it.organisateurId == organisateurId }
    override fun save(randonnee: Randonnee) { randonnees[randonnee.id] = randonnee }
}

class InscriptionRepositoryStub : InscriptionRepository {
    val inscriptions = linkedMapOf<String, Inscription>()
    override fun findById(id: String) = inscriptions[id]
    override fun findByRandonnee(randonneeId: String) = inscriptions.values.filter { it.randonneeId == randonneeId }
    override fun findByRandonneur(randonneurId: String) = inscriptions.values.filter { it.randonneurId == randonneurId }
    override fun save(inscription: Inscription) { inscriptions[inscription.id] = inscription }
}

class NotificationRepositoryStub : NotificationRepository {
    val notifications = linkedMapOf<String, Notification>()
    override fun findById(id: String) = notifications[id]
    override fun save(notification: Notification) { notifications[notification.id] = notification }
}
