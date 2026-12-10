package seg3102.carhms.domain.communications.facade

import seg3102.carhms.domain.communications.entites.Notification
import seg3102.carhms.domain.communications.objetsvaleurs.ContenuMessage
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import java.time.LocalDateTime

interface CommunicationsFacade {
    /** Rédige et conserve la notification; l'envoi est fait par la couche application (ServiceCourriel). */
    fun preparerNotification(destinataire: String, type: TypeNotification, contenu: ContenuMessage, maintenant: LocalDateTime): Notification
    fun signalerEchecEnvoi(notificationId: String, maintenant: LocalDateTime)
}
