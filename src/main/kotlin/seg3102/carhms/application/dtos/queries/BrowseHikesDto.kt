package seg3102.carhms.application.dtos.queries

import java.time.LocalDate

/** Filtres facultatifs; courriel renseigné lorsqu'un randonneur est connecté (compatibilité de niveau). */
data class BrowseHikesDto(
    val nom: String? = null,
    val date: LocalDate? = null,
    val diff: String? = null,
    val courriel: String? = null
)
