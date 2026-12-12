package seg3102.carhms.domain.randonnees.entites

import seg3102.carhms.domain.commun.ACTEUR_SYSTEME
import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.RacineAgregat
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.randonnees.evenements.*
import seg3102.carhms.domain.randonnees.objetsvaleurs.ChangementStatut
import seg3102.carhms.domain.randonnees.objetsvaleurs.PointRencontre
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee.*
import java.time.Duration
import java.time.LocalDateTime

/**
 * Racine de l'agrégat Randonnee. Le sentier et l'organisateur sont référencés par id (autres agrégats);
 * l'historique des changements de statut fait partie de l'agrégat.
 */
class Randonnee(
    val id: String,
    val titre: String,
    val description: String,
    val sentierId: String,
    val organisateurId: String,
    val debut: LocalDateTime,
    val duree: Duration,
    val dateLimite: LocalDateTime,
    val capacite: Int,
    val difficulte: Difficulte,
    statut: StatutRandonnee = OUVERTE,
    historique: List<ChangementStatut> = emptyList(),
    motifAnnulation: String? = null,
    /** Point de rencontre (bonus du livrable 3); null pour une randonnée créée avant cette fonctionnalité. */
    val pointRencontre: PointRencontre? = null
) : RacineAgregat() {

    var statut: StatutRandonnee = statut; private set
    var motifAnnulation: String? = motifAnnulation; private set
    private val _historique = historique.toMutableList()
    val historique: List<ChangementStatut> get() = _historique

    init {
        exiger(titre.isNotBlank()) { "Le titre est obligatoire" }
        exiger(capacite > 0) { "La capacité doit être positive" }
        exiger(!duree.isNegative && !duree.isZero) { "La durée prévue doit être positive" }
        exiger(dateLimite.isBefore(debut)) { "La date limite d'inscription doit précéder le début de la randonnée" }
        exiger(!dateLimite.isBefore(debut.minusWeeks(2))) {
            "La date limite d'inscription ne peut pas précéder de plus de 2 semaines la date de la randonnée"
        }
    }

    fun accepteInscriptions(maintenant: LocalDateTime) =
        statut in setOf(OUVERTE, COMPLETE) && maintenant.isBefore(dateLimite)

    fun marquerComplete(acteur: String, maintenant: LocalDateTime) {
        exiger(statut == OUVERTE) { "Seule une randonnée ouverte peut devenir complète" }
        changer(COMPLETE, acteur, maintenant)
        enregistrer(RandonneeDevenueComplete(id, acteur, maintenant))
    }

    fun rouvrir(acteur: String, maintenant: LocalDateTime) {
        exiger(statut == COMPLETE) { "Seule une randonnée complète peut redevenir ouverte" }
        changer(OUVERTE, acteur, maintenant)
        enregistrer(RandonneeRouverte(id, acteur, maintenant))
    }

    fun fermer(maintenant: LocalDateTime) {
        exiger(statut == OUVERTE || statut == COMPLETE) { "La randonnée $id ne peut pas être fermée (statut $statut)" }
        exiger(!maintenant.isBefore(dateLimite)) { "La date limite d'inscription de la randonnée $id n'est pas atteinte" }
        changer(FERMEE, ACTEUR_SYSTEME, maintenant)
        enregistrer(RandonneeFermee(id, ACTEUR_SYSTEME, maintenant))
    }

    fun annuler(motif: String, acteur: String, maintenant: LocalDateTime) {
        exiger(motif.isNotBlank()) { "Un motif d'annulation est obligatoire" }
        exiger(statut != ANNULEE && statut != TERMINEE) { "La randonnée $id est déjà $statut" }
        exiger(maintenant.isBefore(debut)) { "La randonnée $id a déjà commencé" }
        motifAnnulation = motif
        changer(ANNULEE, acteur, maintenant)
        enregistrer(RandonneeAnnulee(id, motif, acteur, maintenant))
    }

    fun terminer(maintenant: LocalDateTime) {
        exiger(statut != ANNULEE && statut != TERMINEE) { "La randonnée $id ne peut pas être terminée" }
        exiger(maintenant.isAfter(debut)) { "La randonnée $id n'est pas encore passée" }
        changer(TERMINEE, ACTEUR_SYSTEME, maintenant)
        enregistrer(RandonneeTerminee(id, maintenant))
    }

    private fun changer(nouveau: StatutRandonnee, acteur: String, maintenant: LocalDateTime) {
        statut = nouveau
        _historique += ChangementStatut(nouveau, maintenant, acteur)
    }

    companion object {
        /** Création : la randonnée est ouverte dès sa création et l'organisateur est consigné comme acteur. */
        fun creer(
            id: String, titre: String, description: String, sentierId: String, organisateurId: String,
            debut: LocalDateTime, duree: Duration, dateLimite: LocalDateTime, capacite: Int,
            difficulte: Difficulte, creePar: String, maintenant: LocalDateTime,
            pointRencontre: PointRencontre? = null
        ): Randonnee {
            val r = Randonnee(
                id, titre, description, sentierId, organisateurId, debut, duree, dateLimite, capacite, difficulte,
                OUVERTE, listOf(ChangementStatut(OUVERTE, maintenant, creePar)), pointRencontre = pointRencontre
            )
            r.enregistrer(RandonneeCreee(id, sentierId, organisateurId, maintenant))
            return r
        }
    }
}
