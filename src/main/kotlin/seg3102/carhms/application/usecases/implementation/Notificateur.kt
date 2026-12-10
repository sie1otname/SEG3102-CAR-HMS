package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.services.ServiceCourriel
import seg3102.carhms.domain.communications.facade.CommunicationsFacade
import seg3102.carhms.domain.communications.objetsvaleurs.ContenuMessage
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import java.time.LocalDateTime

/**
 * Aide de la couche application : prépare la notification dans le sous-domaine Communications
 * puis l'envoie par le service de courriel. Un échec d'envoi est journalisé sans annuler la commande
 * (attribut de qualité : l'indisponibilité d'un service externe ne bloque pas le système).
 */
class Notificateur(
    private val communications: CommunicationsFacade,
    private val serviceCourriel: ServiceCourriel
) {
    fun notifier(destinataire: String, type: TypeNotification, contenu: ContenuMessage, maintenant: LocalDateTime) {
        val notification = communications.preparerNotification(destinataire, type, contenu, maintenant)
        try {
            serviceCourriel.envoyer(notification.destinataire, notification.sujet, notification.corps)
        } catch (e: Exception) {
            communications.signalerEchecEnvoi(notification.id, maintenant)
        }
    }
}
