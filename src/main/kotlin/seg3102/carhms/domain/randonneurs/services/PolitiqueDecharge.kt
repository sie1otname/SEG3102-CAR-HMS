package seg3102.carhms.domain.randonneurs.services

import seg3102.carhms.domain.commun.exiger
import java.time.LocalDate
import java.time.Period

/** Service de domaine : la décharge doit être acceptée, par un tuteur légal si le randonneur a moins de 18 ans. */
class PolitiqueDecharge {
    fun verifier(dateNaissance: LocalDate, accord: Boolean, tuteurLegal: String?, aujourdhui: LocalDate) {
        exiger(dateNaissance.isBefore(aujourdhui)) { "Date de naissance invalide" }
        exiger(accord) { "La décharge de responsabilité doit être acceptée" }
        if (estMineur(dateNaissance, aujourdhui)) {
            exiger(!tuteurLegal.isNullOrBlank()) { "Un randonneur mineur doit faire accepter la décharge par un tuteur légal" }
        }
    }

    fun estMineur(dateNaissance: LocalDate, aujourdhui: LocalDate) =
        Period.between(dateNaissance, aujourdhui).years < 18
}
