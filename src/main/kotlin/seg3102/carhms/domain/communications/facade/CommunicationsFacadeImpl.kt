package seg3102.carhms.domain.communications.facade

import seg3102.carhms.domain.commun.ElementIntrouvable
import seg3102.carhms.domain.commun.EmetteurEvenements
import seg3102.carhms.domain.communications.depots.NotificationRepository
import seg3102.carhms.domain.communications.entites.Notification
import seg3102.carhms.domain.communications.fabriques.NotificationFactory
import seg3102.carhms.domain.communications.objetsvaleurs.ContenuMessage
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.communications.services.RedacteurMessages
import java.time.LocalDateTime

class CommunicationsFacadeImpl(
    private val notificationRepository: NotificationRepository,
    private val notificationFactory: NotificationFactory,
    private val emetteur: EmetteurEvenements,
    private val redacteur: RedacteurMessages = RedacteurMessages()
) : CommunicationsFacade {

    override fun preparerNotification(destinataire: String, type: TypeNotification, contenu: ContenuMessage, maintenant: LocalDateTime): Notification {
        val (sujet, corps) = redacteur.rediger(type, contenu)
        val notification = notificationFactory.creerNotification(destinataire, type, sujet, corps, maintenant)
        enregistrer(notification)
        return notification
    }

    override fun signalerEchecEnvoi(notificationId: String, maintenant: LocalDateTime) {
        val n = notificationRepository.findById(notificationId)
            ?: throw ElementIntrouvable("Notification $notificationId introuvable")
        n.signalerEchec(maintenant)
        enregistrer(n)
    }

    private fun enregistrer(n: Notification) {
        notificationRepository.save(n)
        n.retirerEvenements().forEach(emetteur::emettre)
    }
}
