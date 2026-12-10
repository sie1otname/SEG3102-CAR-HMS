package seg3102.carhms.domain.sentiers.objetsvaleurs

import java.time.LocalDate
import java.time.Month

/** Saison d'ouverture publiée par la CCN. Été : mai à octobre; hiver : novembre à avril (hypothèse H4). */
enum class Saison {
    TOUTE_ANNEE, ETE, HIVER;

    fun couvre(date: LocalDate): Boolean = when (this) {
        TOUTE_ANNEE -> true
        ETE -> date.month in Month.MAY..Month.OCTOBER
        HIVER -> date.month !in Month.MAY..Month.OCTOBER
    }
}

/** Point de départ d'un sentier (lieu de rassemblement), utilisé pour la météo. */
data class Coordonnees(val latitude: Double, val longitude: Double) {
    init {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0) { "Coordonnées invalides" }
    }
}
