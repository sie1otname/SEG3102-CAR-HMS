package seg3102.carhms.domain.communications.entites

import seg3102.carhms.domain.commun.RacineAgregat
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.communications.evenements.EnvoiNotificationEchoue
import seg3102.carhms.domain.communications.evenements.NotificationPreparee
import seg3102.carhms.domain.communications.objetsvaleurs.StatutNotification
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import java.time.LocalDateTime

/** Racine de l'agrégat Notification : message courriel conservé pour journaliser et retenter les envois échoués. */
class Notification(
    val id: String,
    val destinataire: String,
    val type: TypeNotification,
    val sujet: String,
    val corps: String,
    val creeLe: LocalDateTime,
    statut: StatutNotification = StatutNotification.PREPAREE
) : RacineAgregat() {
    var statut: StatutNotification = statut; private set

    init {
        exiger(destinataire.isNotBlank() && sujet.isNotBlank()) { "Notification incomplète" }
    }

    fun signalerEchec(maintenant: LocalDateTime) {
        statut = StatutNotification.ECHEC_ENVOI
        enregistrer(EnvoiNotificationEchoue(id, destinataire, maintenant))
    }

    companion object {
        fun creer(id: String, destinataire: String, type: TypeNotification, sujet: String, corps: String, maintenant: LocalDateTime): Notification {
            val n = Notification(id, destinataire, type, sujet, corps, maintenant)
            n.enregistrer(NotificationPreparee(id, destinataire, type, maintenant))
            return n
        }
    }
}
