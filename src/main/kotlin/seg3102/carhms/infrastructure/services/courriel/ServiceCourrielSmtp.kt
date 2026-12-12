package seg3102.carhms.infrastructure.services.courriel

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Component
import seg3102.carhms.application.services.ServiceCourriel

/**
 * Adaptateur du service de courriel (SMTP). En démonstration, les messages sont reçus par Mailpit
 * (http://localhost:8025). Une erreur d'envoi est propagée : le Notificateur la consigne (ECHEC_ENVOI)
 * sans annuler la commande.
 */
@Component
class ServiceCourrielSmtp(
    private val expediteur: JavaMailSender,
    @Value("\${carhms.courriel.expediteur}") private val de: String
) : ServiceCourriel {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun envoyer(destinataire: String, sujet: String, corps: String) {
        try {
            expediteur.send(SimpleMailMessage().apply {
                from = de
                setTo(destinataire)
                subject = sujet
                text = corps
            })
            log.info("Courriel « {} » envoyé à {}", sujet, destinataire)
        } catch (e: Exception) {
            log.warn("Envoi du courriel à {} impossible : {}", destinataire, e.message)
            throw e
        }
    }
}
