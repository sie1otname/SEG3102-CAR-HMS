package seg3102.carhms.domain.randonnees.fabriques

import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.randonnees.entites.Randonnee
import seg3102.carhms.domain.randonnees.objetsvaleurs.PointRencontre
import java.time.Duration
import java.time.LocalDateTime

/** La fabrique attribue un identifiant unique à la nouvelle randonnée. */
interface RandonneeFactory {
    fun creerRandonnee(
        titre: String, description: String, sentierId: String, organisateurId: String,
        debut: LocalDateTime, duree: Duration, dateLimite: LocalDateTime, capacite: Int,
        difficulte: Difficulte, creePar: String, maintenant: LocalDateTime,
        pointRencontre: PointRencontre? = null
    ): Randonnee
}
