package seg3102.carhms.domain.randonnees.objetsvaleurs

import seg3102.carhms.domain.commun.Difficulte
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
