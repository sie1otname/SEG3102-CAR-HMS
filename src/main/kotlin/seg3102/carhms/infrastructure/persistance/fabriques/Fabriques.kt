package seg3102.carhms.infrastructure.persistance.fabriques

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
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
import seg3102.carhms.domain.randonnees.objetsvaleurs.PointRencontre
import seg3102.carhms.domain.randonneurs.entites.Randonneur
import seg3102.carhms.domain.randonneurs.fabriques.RandonneurFactory
import seg3102.carhms.domain.randonneurs.objetsvaleurs.Adresse
import seg3102.carhms.domain.randonneurs.objetsvaleurs.ContactUrgence
import seg3102.carhms.domain.randonneurs.objetsvaleurs.Courriel
import seg3102.carhms.domain.randonneurs.objetsvaleurs.Decharge
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

/*
 * Fabriques de l'infrastructure : elles attribuent des identifiants uniques (UUID, compatibles avec la base)
 * et délèguent la création à la méthode creer() de l'agrégat, qui vérifie les invariants et enregistre l'événement.
 */

private fun nouvelId(prefixe: String) = "$prefixe-${UUID.randomUUID()}"

@Component
class FabriqueRandonnees : RandonneeFactory {
    override fun creerRandonnee(
        titre: String, description: String, sentierId: String, organisateurId: String, debut: LocalDateTime,
        duree: Duration, dateLimite: LocalDateTime, capacite: Int, difficulte: Difficulte, creePar: String,
        maintenant: LocalDateTime, pointRencontre: PointRencontre?
    ) = Randonnee.creer(nouvelId("RD"), titre, description, sentierId, organisateurId, debut, duree, dateLimite,
        capacite, difficulte, creePar, maintenant, pointRencontre)
}

@Component
class FabriqueInscriptions : InscriptionFactory {
    override fun creerInscription(randonneeId: String, randonneurId: String, statut: StatutInscription,
                                  positionAttente: Int?, maintenant: LocalDateTime) =
        Inscription.creer(nouvelId("IN"), randonneeId, randonneurId, statut, positionAttente, maintenant)
}

@Component
class FabriqueRandonneurs : RandonneurFactory {
    override fun creerRandonneur(courriel: Courriel, nom: String, telephone: String, adresse: Adresse,
                                 dateNaissance: LocalDate, contactUrgence: ContactUrgence, niveau: NiveauHabilete,
                                 decharge: Decharge, maintenant: LocalDateTime) =
        Randonneur.creer(nouvelId("RN"), Courriel(courriel.valeur.lowercase()), nom, telephone, adresse, dateNaissance,
            contactUrgence, niveau, decharge, maintenant)
}

/** Les mots de passe ne sont jamais conservés en clair : hachage BCrypt (PasswordEncoder injecté). */
@Component
class FabriqueUtilisateurs(private val encodeur: PasswordEncoder) : UtilisateurFactory {
    override fun creerUtilisateur(courriel: String, motDePasse: String, roles: Set<Role>, maintenant: LocalDateTime): Utilisateur =
        Utilisateur.creer(nouvelId("UT"), courriel.lowercase(), encodeur.encode(motDePasse), roles, maintenant)
}

@Component
class FabriqueNotifications : NotificationFactory {
    override fun creerNotification(destinataire: String, type: TypeNotification, sujet: String, corps: String,
                                   maintenant: LocalDateTime) =
        Notification.creer(nouvelId("NT"), destinataire, type, sujet, corps, maintenant)
}
