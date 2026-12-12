package seg3102.carhms.domain.sentiers.facade

import seg3102.carhms.domain.sentiers.entites.Sentier
import java.time.LocalDate

interface SentiersFacade {
    fun trouverSentier(sentierId: String): Sentier?
    /** Retourne le sentier s'il peut accueillir une randonnée à cette date, sinon lève une ViolationRegleMetier. */
    fun verifierPlanifiable(sentierId: String, date: LocalDate): Sentier
    fun idsParNom(nom: String): Set<String>
    fun tous(): List<Sentier>
}
