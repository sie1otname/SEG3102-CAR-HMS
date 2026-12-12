package seg3102.carhms.application.dtos.queries

import java.time.LocalDate

/** Requêtes ajoutées au livrable 3 (consultations nécessaires à l'interface utilisateur). */
data class HikeDetailsQuery(val hikeId: String, val viewer: String? = null)
data class HikerProfileQuery(val viewer: String, val email: String)
data class TrailReportQuery(val acteur: String, val trailId: String? = null, val debut: LocalDate, val fin: LocalDate)
