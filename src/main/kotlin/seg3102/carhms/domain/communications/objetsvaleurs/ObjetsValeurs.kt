package seg3102.carhms.domain.communications.objetsvaleurs

import java.time.LocalDateTime

enum class TypeNotification { CONFIRMATION_INSCRIPTION, MISE_EN_ATTENTE, PROMOTION, ANNULATION_RANDONNEE, RAPPEL }

enum class StatutNotification { PREPAREE, ECHEC_ENVOI }

/** Données à insérer dans un message (seules celles utiles au type de notification sont renseignées). */
data class ContenuMessage(
    val titreRandonnee: String,
    val debut: LocalDateTime,
    val nomSentier: String,
    val pointDepart: String? = null,
    val positionAttente: Int? = null,
    val motif: String? = null,
    val avertissementMeteo: String? = null
)
