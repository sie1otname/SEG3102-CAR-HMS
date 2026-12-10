package seg3102.carhms.domain.communications.depots

import seg3102.carhms.domain.communications.entites.Notification

interface NotificationRepository {
    fun findById(id: String): Notification?
    fun save(notification: Notification)
}
