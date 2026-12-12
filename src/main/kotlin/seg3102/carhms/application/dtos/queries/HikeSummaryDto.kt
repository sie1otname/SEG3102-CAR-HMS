package seg3102.carhms.application.dtos.queries

import java.time.LocalDateTime

/** Résultat de Parcourir les randonnées : randonnée, organisateur et places restantes. */
data class HikeSummaryDto(
    val hikeId: String,
    val titre: String,
    val sentier: String,
    val difficulte: String,
    val debut: LocalDateTime,
    val organisateur: String,
    val placesRestantes: Int,
    val statut: String,
    val compatibleAvecMonNiveau: Boolean?,
    /** Bonus : sentier et point de rencontre affichés sur la carte. */
    val sentierId: String? = null,
    val rencontreLatitude: Double? = null,
    val rencontreLongitude: Double? = null
)
