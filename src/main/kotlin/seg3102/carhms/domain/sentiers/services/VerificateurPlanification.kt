package seg3102.carhms.domain.sentiers.services

import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.sentiers.entites.Sentier
import java.time.LocalDate

/** Service de domaine : un sentier accepte une randonnée s'il est permis à la randonnée et ouvert à la date. */
class VerificateurPlanification {
    fun verifier(sentier: Sentier, date: LocalDate) {
        exiger(sentier.randonneePermise) { "La randonnée n'est pas permise sur le sentier ${sentier.nom}" }
        exiger(sentier.saison.couvre(date)) { "Le sentier ${sentier.nom} est fermé à cette date (saison ${sentier.saison})" }
    }
}
