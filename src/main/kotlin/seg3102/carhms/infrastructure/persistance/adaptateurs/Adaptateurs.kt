package seg3102.carhms.infrastructure.persistance.adaptateurs

import org.springframework.stereotype.Repository
import seg3102.carhms.domain.authentification.depots.UtilisateurRepository
import seg3102.carhms.domain.authentification.entites.Utilisateur
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.communications.depots.NotificationRepository
import seg3102.carhms.domain.communications.entites.Notification
import seg3102.carhms.domain.communications.objetsvaleurs.StatutNotification
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.inscriptions.depots.InscriptionRepository
import seg3102.carhms.domain.inscriptions.entites.Inscription
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import seg3102.carhms.domain.randonnees.depots.RandonneeRepository
import seg3102.carhms.domain.randonnees.entites.Randonnee
import seg3102.carhms.domain.randonnees.objetsvaleurs.ChangementStatut
import seg3102.carhms.domain.randonnees.objetsvaleurs.PointRencontre
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee
import seg3102.carhms.domain.randonneurs.depots.CodeInvitationRepository
import seg3102.carhms.domain.randonneurs.depots.RandonneurRepository
import seg3102.carhms.domain.randonneurs.entites.CodeInvitation
import seg3102.carhms.domain.randonneurs.entites.Randonneur
import seg3102.carhms.domain.randonneurs.objetsvaleurs.*
import seg3102.carhms.domain.sentiers.depots.SentierRepository
import seg3102.carhms.domain.sentiers.entites.Sentier
import seg3102.carhms.domain.sentiers.objetsvaleurs.Coordonnees
import seg3102.carhms.domain.sentiers.objetsvaleurs.Saison
import seg3102.carhms.infrastructure.persistance.depots.*
import seg3102.carhms.infrastructure.persistance.entites.*
import java.time.Duration

/*
 * Adaptateurs de persistance : implémentations des interfaces de dépôts du domaine avec JPA.
 * Chaque adaptateur convertit entre l'agrégat du domaine (reconstitué par son constructeur, sans événement)
 * et sa représentation en table. Le domaine ne dépend d'aucune de ces classes (inversion des dépendances).
 */

@Repository
class DepotSentiersJpa(private val jpa: SentierJpaRepository) : SentierRepository {
    override fun findById(id: String) = jpa.findById(id).orElse(null)?.versDomaine()
    override fun findByNomContenant(nom: String) = jpa.findByNomContainingIgnoreCase(nom).map { it.versDomaine() }
    override fun findAll() = jpa.findAll().map { it.versDomaine() }

    private fun SentierJpa.versDomaine() = Sentier(
        id, nom, type, surface, Difficulte.valueOf(difficulte), Saison.valueOf(saison), secteur, zone,
        stationnement, randonneePermise, Coordonnees(departLatitude, departLongitude)
    )
}

@Repository
class DepotRandonneursJpa(private val jpa: RandonneurJpaRepository) : RandonneurRepository {
    override fun findById(id: String) = jpa.findById(id).orElse(null)?.versDomaine()
    override fun findByCourriel(courriel: String) = jpa.findByCourrielIgnoreCase(courriel)?.versDomaine()
    override fun existsByCourriel(courriel: String) = jpa.existsByCourrielIgnoreCase(courriel)
    override fun findAll() = jpa.findAll().map { it.versDomaine() }
    override fun save(randonneur: Randonneur) { jpa.save(randonneur.versJpa()) }

    companion object {
        fun RandonneurJpa.versDomaine(): Randonneur {
            val certification = certificationNumero?.let {
                CertificationChef(it, certificationDelivreeLe!!, certificationExpireLe!!, Difficulte.valueOf(certificationNiveau!!))
            }
            return Randonneur(
                id, Courriel(courriel), nom, telephone, Adresse(adresse), dateNaissance,
                ContactUrgence(contactUrgenceNom, contactUrgenceTelephone), NiveauHabilete.valueOf(niveau),
                Adhesion(StatutAdhesion.valueOf(adhesionStatut), adhesionDepuis), Decharge(dechargeAccepteeLe, tuteurLegal),
                certification
            )
        }

        fun Randonneur.versJpa() = RandonneurJpa(
            id, courriel.valeur.lowercase(), nom, telephone, adresse.valeur, dateNaissance,
            contactUrgence.nom, contactUrgence.telephone, niveau.name, adhesion.statut.name, adhesion.depuis,
            decharge.accepteeLe, decharge.tuteurLegal,
            certification?.numero, certification?.delivreeLe, certification?.expireLe, certification?.niveauOrganisateur?.name
        )
    }
}

@Repository
class DepotCodesInvitationJpa(private val jpa: CodeInvitationJpaRepository) : CodeInvitationRepository {
    override fun findByCode(code: String) = jpa.findById(code.trim()).orElse(null)?.let { CodeInvitation(it.code, it.utilisePar) }
    override fun save(code: CodeInvitation) { jpa.save(CodeInvitationJpa(code.code, code.utilisePar)) }
}

@Repository
class DepotUtilisateursJpa(private val jpa: UtilisateurJpaRepository) : UtilisateurRepository {
    override fun findByCourriel(courriel: String) = jpa.findByCourrielIgnoreCase(courriel)?.let {
        Utilisateur(it.id, it.courriel, it.motDePasseHache, it.roles.split(",").filter(String::isNotBlank).map(Role::valueOf).toSet())
    }
    override fun existsByCourriel(courriel: String) = jpa.existsByCourrielIgnoreCase(courriel)
    override fun save(utilisateur: Utilisateur) {
        jpa.save(UtilisateurJpa(utilisateur.id, utilisateur.courriel.lowercase(), utilisateur.motDePasseHache,
            utilisateur.roles.joinToString(",") { it.name }))
    }
}

@Repository
class DepotRandonneesJpa(private val jpa: RandonneeJpaRepository) : RandonneeRepository {
    override fun findById(id: String) = jpa.findById(id).orElse(null)?.versDomaine()
    override fun findByStatutIn(statuts: Set<StatutRandonnee>) = jpa.findByStatutIn(statuts.map { it.name }).map { it.versDomaine() }
    override fun findAll() = jpa.findAll().map { it.versDomaine() }
    override fun findBySentier(sentierId: String) = jpa.findBySentierId(sentierId).map { it.versDomaine() }
    override fun findByOrganisateur(organisateurId: String) = jpa.findByOrganisateurId(organisateurId).map { it.versDomaine() }
    override fun save(randonnee: Randonnee) { jpa.save(randonnee.versJpa()) }

    companion object {
        fun RandonneeJpa.versDomaine() = Randonnee(
            id, titre, description, sentierId, organisateurId, debut, Duration.ofMinutes(dureeMinutes), dateLimite,
            capacite, Difficulte.valueOf(difficulte), StatutRandonnee.valueOf(statut),
            historique.map { ChangementStatut(StatutRandonnee.valueOf(it.statut), it.survenuLe, it.acteur) },
            motifAnnulation,
            rencontreLatitude?.let { PointRencontre(it, rencontreLongitude!!) }
        )

        fun Randonnee.versJpa() = RandonneeJpa(
            id, titre, description, sentierId, organisateurId, debut, duree.toMinutes(), dateLimite, capacite,
            difficulte.name, statut.name, motifAnnulation, pointRencontre?.latitude, pointRencontre?.longitude,
            historique.map { ChangementStatutJpa(it.statut.name, it.survenuLe, it.acteur) }.toMutableList()
        )
    }
}

@Repository
class DepotInscriptionsJpa(private val jpa: InscriptionJpaRepository) : InscriptionRepository {
    override fun findById(id: String) = jpa.findById(id).orElse(null)?.versDomaine()
    override fun findByRandonnee(randonneeId: String) =
        jpa.findByRandonneeIdOrderByHorodatageAscIdAsc(randonneeId).map { it.versDomaine() }
    override fun findByRandonneur(randonneurId: String) = jpa.findByRandonneurId(randonneurId).map { it.versDomaine() }
    override fun save(inscription: Inscription) {
        jpa.save(InscriptionJpa(inscription.id, inscription.randonneeId, inscription.randonneurId,
            inscription.horodatage, inscription.statut.name))
    }

    companion object {
        fun InscriptionJpa.versDomaine() = Inscription(id, randonneeId, randonneurId, horodatage, StatutInscription.valueOf(statut))
    }
}

@Repository
class DepotNotificationsJpa(private val jpa: NotificationJpaRepository) : NotificationRepository {
    override fun findById(id: String) = jpa.findById(id).orElse(null)?.let {
        Notification(it.id, it.destinataire, TypeNotification.valueOf(it.type), it.sujet, it.corps, it.creeLe,
            StatutNotification.valueOf(it.statut))
    }
    override fun save(notification: Notification) {
        jpa.save(NotificationJpa(notification.id, notification.destinataire, notification.type.name, notification.sujet,
            notification.corps, notification.creeLe, notification.statut.name))
    }
}
