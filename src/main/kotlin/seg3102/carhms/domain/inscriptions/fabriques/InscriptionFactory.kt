package seg3102.carhms.domain.inscriptions.fabriques

import seg3102.carhms.domain.inscriptions.entites.Inscription
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import java.time.LocalDateTime

interface InscriptionFactory {
    fun creerInscription(randonneeId: String, randonneurId: String, statut: StatutInscription, positionAttente: Int?, maintenant: LocalDateTime): Inscription
}
