package seg3102.carhms.domain.rapports.objetsvaleurs

import seg3102.carhms.domain.commun.exiger
import java.time.LocalDate

data class Periode(val debut: LocalDate, val fin: LocalDate) {
    init {
        exiger(!fin.isBefore(debut)) { "La fin de la période doit suivre son début" }
    }
    fun contient(date: LocalDate) = !date.isBefore(debut) && !date.isAfter(fin)
}

/** Donnée d'entrée du calcul : une randonnée du sentier, fournie par les autres sous-domaines. */
data class DonneesRandonnee(val date: LocalDate, val annulee: Boolean, val participants: Int)

/** Rapport d'utilisation d'un sentier (objet-valeur calculé, non persisté). */
data class RapportUtilisationSentier(
    val sentierId: String,
    val periode: Periode,
    val nombreRandonnees: Int,
    val nombreParticipants: Int,
    val nombreAnnulees: Int
)
