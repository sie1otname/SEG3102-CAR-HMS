package seg3102.carhms.domain.communications.services

import seg3102.carhms.domain.communications.objetsvaleurs.ContenuMessage
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification.*
import java.time.format.DateTimeFormatter

/** Service de domaine : rédige le sujet et le corps d'un courriel selon son type. */
class RedacteurMessages {
    private val format = DateTimeFormatter.ofPattern("yyyy-MM-dd 'à' HH:mm")

    fun rediger(type: TypeNotification, c: ContenuMessage): Pair<String, String> {
        val quand = c.debut.format(format)
        return when (type) {
            CONFIRMATION_INSCRIPTION -> "Inscription confirmée : ${c.titreRandonnee}" to
                "Votre inscription à « ${c.titreRandonnee} » ($quand, sentier ${c.nomSentier}) est confirmée."
            MISE_EN_ATTENTE -> "Liste d'attente : ${c.titreRandonnee}" to
                "La randonnée « ${c.titreRandonnee} » est complète. Vous êtes en position ${c.positionAttente} sur la liste d'attente."
            PROMOTION -> "Place confirmée : ${c.titreRandonnee}" to
                "Une place s'est libérée : votre inscription à « ${c.titreRandonnee} » ($quand) est maintenant confirmée."
            ANNULATION_RANDONNEE -> "Randonnée annulée : ${c.titreRandonnee}" to
                "La randonnée « ${c.titreRandonnee} » prévue le $quand est annulée. Motif : ${c.motif}"
            RAPPEL -> "Rappel : ${c.titreRandonnee} demain" to buildString {
                append("Rappel : « ${c.titreRandonnee} » le $quand, sentier ${c.nomSentier}, point de départ ${c.pointDepart}.")
                c.avertissementMeteo?.let { append("\nAVERTISSEMENT MÉTÉO : ").append(it) }
            }
        }
    }
}
