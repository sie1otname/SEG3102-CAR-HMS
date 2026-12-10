package seg3102.carhms.domain.communications.fabriques

import seg3102.carhms.domain.communications.entites.Notification
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import java.time.LocalDateTime

interface NotificationFactory {
    fun creerNotification(destinataire: String, type: TypeNotification, sujet: String, corps: String, maintenant: LocalDateTime): Notification
}
