package seg3102.carhms.application.services

import java.time.LocalDate

data class PrevisionMeteo(val pluie: Boolean, val neige: Boolean, val description: String)

/** Service météorologique externe; il peut être indisponible (exception) sans bloquer le rappel. */
interface ServiceMeteo {
    fun previsions(latitude: Double, longitude: Double, date: LocalDate): PrevisionMeteo
}
