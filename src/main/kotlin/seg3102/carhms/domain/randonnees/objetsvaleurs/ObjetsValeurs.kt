package seg3102.carhms.domain.randonnees.objetsvaleurs

import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.exiger
import kotlin.math.*
import java.time.LocalDate
import java.time.LocalDateTime

/** Cycle de vie d'une randonnée (TERMINEE ajouté au livrable 1, ambiguïté B2). */
enum class StatutRandonnee { OUVERTE, COMPLETE, FERMEE, ANNULEE, TERMINEE }

/** Étape du cycle de vie : quel statut, quand et par qui (exigence « enregistrer qui a effectué chaque étape »). */
data class ChangementStatut(val statut: StatutRandonnee, val survenuLe: LocalDateTime, val acteur: String)

/** Critères de recherche du cas Parcourir les randonnées. */
data class CritereRecherche(
    val sentierIds: Set<String>? = null,
    val date: LocalDate? = null,
    val difficulte: Difficulte? = null
)

/**
 * Point de rencontre choisi par l'organisateur sur la carte (fonctionnalité bonus du livrable 3).
 * Objet-valeur propre au sous-domaine Randonnées : il ne dépend ni du fournisseur de cartes ni du sous-domaine Sentiers.
 */
data class PointRencontre(val latitude: Double, val longitude: Double) {
    init {
        exiger(latitude in -90.0..90.0 && longitude in -180.0..180.0) { "Coordonnées du point de rencontre invalides" }
    }

    /** Distance orthodromique (formule de haversine), en kilomètres. */
    fun distanceKm(autre: PointRencontre): Double {
        val dLat = Math.toRadians(autre.latitude - latitude)
        val dLon = Math.toRadians(autre.longitude - longitude)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(latitude)) * cos(Math.toRadians(autre.latitude)) * sin(dLon / 2).pow(2)
        return 6371.0 * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    companion object {
        /** Le point de rencontre doit être à proximité du sentier (hypothèse du livrable 3). */
        const val DISTANCE_MAXIMALE_KM = 15.0
    }
}
