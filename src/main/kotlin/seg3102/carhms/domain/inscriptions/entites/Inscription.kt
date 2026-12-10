package seg3102.carhms.domain.inscriptions.entites

import seg3102.carhms.domain.commun.RacineAgregat
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.inscriptions.evenements.InscriptionAnnulee
import seg3102.carhms.domain.inscriptions.evenements.InscriptionConfirmee
import seg3102.carhms.domain.inscriptions.evenements.InscriptionMiseEnAttente
import seg3102.carhms.domain.inscriptions.evenements.InscriptionPromue
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription.*
import java.time.LocalDateTime

/** Racine de l'agrégat Inscription : référence la randonnée et le randonneur par id. */
class Inscription(
    val id: String,
    val randonneeId: String,
    val randonneurId: String,
    val horodatage: LocalDateTime,
    statut: StatutInscription
) : RacineAgregat() {

    var statut: StatutInscription = statut; private set
    val estActive get() = statut != ANNULEE

    fun annuler(maintenant: LocalDateTime) {
        exiger(statut != ANNULEE) { "L'inscription $id est déjà annulée" }
        statut = ANNULEE
        enregistrer(InscriptionAnnulee(id, randonneeId, randonneurId, maintenant))
    }

    fun promouvoir(maintenant: LocalDateTime) {
        exiger(statut == EN_ATTENTE) { "Seule une inscription en liste d'attente peut être promue" }
        statut = CONFIRMEE
        enregistrer(InscriptionPromue(id, randonneeId, randonneurId, maintenant))
    }

    companion object {
        fun creer(id: String, randonneeId: String, randonneurId: String, statut: StatutInscription, positionAttente: Int?, maintenant: LocalDateTime): Inscription {
            exiger(statut != ANNULEE) { "Une nouvelle inscription ne peut pas être annulée" }
            val i = Inscription(id, randonneeId, randonneurId, maintenant, statut)
            i.enregistrer(
                if (statut == CONFIRMEE) InscriptionConfirmee(id, randonneeId, randonneurId, maintenant)
                else InscriptionMiseEnAttente(id, randonneeId, randonneurId, positionAttente ?: 1, maintenant)
            )
            return i
        }
    }
}
