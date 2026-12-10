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
    val capacite: Int
)
