package seg3102.carhms.domain.communications.evenements

import seg3102.carhms.domain.commun.EvenementDomaine
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import java.time.LocalDateTime

data class NotificationPreparee(val notificationId: String, val destinataire: String, val type: TypeNotification, override val survenuLe: LocalDateTime) : EvenementDomaine
data class EnvoiNotificationEchoue(val notificationId: String, val destinataire: String, override val survenuLe: LocalDateTime) : EvenementDomaine
