package seg3102.carhms.application.dtos.queries

import java.time.LocalDateTime

/** org : courriel de l'organisateur; duree en minutes; limite : date limite d'inscription. */
data class CreateHikeDto(
    val org: String,
    val trailId: String,
    val titre: String,
    val desc: String,
    val date: LocalDateTime,
    val duree: Int,
    val limite: LocalDateTime,
    val capacite: Int,
    /** Bonus du livrable 3 : point de rencontre choisi sur la carte (facultatif). */
    val rencontreLat: Double? = null,
    val rencontreLon: Double? = null
)
