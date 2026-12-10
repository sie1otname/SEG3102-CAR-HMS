package seg3102.carhms.domain.randonnees.services

import seg3102.carhms.domain.commun.exiger
import java.time.LocalDateTime

/** Service de domaine : une nouvelle randonnée et sa date limite doivent être dans le futur (hypothèse H8 du livrable 1). */
class PolitiquePlanification {
    fun verifier(debut: LocalDateTime, dateLimite: LocalDateTime, maintenant: LocalDateTime) {
        exiger(debut.isAfter(maintenant)) { "La date de la randonnée doit être dans le futur" }
        exiger(dateLimite.isAfter(maintenant)) { "La date limite d'inscription doit être dans le futur" }
    }
}
