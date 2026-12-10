package seg3102.carhms.domain.inscriptions.facade

import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.inscriptions.entites.Inscription
import seg3102.carhms.domain.inscriptions.objetsvaleurs.ResultatAnnulation
import seg3102.carhms.domain.inscriptions.objetsvaleurs.ResultatInscription
import java.time.LocalDateTime

interface InscriptionsFacade {
    fun inscrire(
        randonneeId: String, randonneurId: String, niveau: NiveauHabilete, difficulte: Difficulte,
        capacite: Int, maintenant: LocalDateTime
    ): ResultatInscription
    fun trouver(inscriptionId: String): Inscription?
    fun annulerInscription(inscriptionId: String, randonneurId: String, maintenant: LocalDateTime): ResultatAnnulation
    /** Annule toutes les inscriptions actives de la randonnée et retourne les ids des randonneurs touchés. */
    fun annulerToutes(randonneeId: String, maintenant: LocalDateTime): List<String>
    fun randonneursConfirmes(randonneeId: String): List<String>
    fun nombreConfirmees(randonneeId: String): Int
}
