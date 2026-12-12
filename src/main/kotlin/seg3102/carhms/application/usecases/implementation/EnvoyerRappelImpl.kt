package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.usecases.MotifRefus
import seg3102.carhms.application.dtos.queries.SendHikeReminderDto
import seg3102.carhms.application.services.ServiceMeteo
import seg3102.carhms.application.usecases.EnvoyerRappel
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.communications.objetsvaleurs.ContenuMessage
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacade
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.time.LocalDateTime

/** Déclenché par le système la veille de la randonnée. */
class EnvoyerRappelImpl(
    private val randonnees: RandonneesFacade,
    private val sentiers: SentiersFacade,
    private val inscriptions: InscriptionsFacade,
    private val randonneurs: RandonneursFacade,
    private val notificateur: Notificateur,
    private val serviceMeteo: ServiceMeteo,
    private val horloge: Clock
) : EnvoyerRappel {

    override fun sendHikeReminder(req: SendHikeReminderDto): Boolean {
        val maintenant = LocalDateTime.now(horloge)
        val randonnee = try {
            randonnees.obtenirPourRappel(req.hikeId, maintenant.toLocalDate())
        } catch (e: ExceptionDomaine) {
            MotifRefus.consigner(e)
            return false
        }
        val sentier = sentiers.trouverSentier(randonnee.sentierId)
        val avertissement = sentier?.let {
            try {
                val p = serviceMeteo.previsions(it.pointDepart.latitude, it.pointDepart.longitude, randonnee.debut.toLocalDate())
                if (p.pluie || p.neige) p.description else null
            } catch (e: Exception) {
                null // prévisions indisponibles : rappel envoyé sans avertissement
            }
        }
        val contenu = ContenuMessage(
            randonnee.titre, randonnee.debut, sentier?.nom ?: randonnee.sentierId,
            // Bonus : le point de rencontre choisi par l'organisateur remplace le départ du sentier
            pointDepart = randonnee.pointRencontre?.let { "${it.latitude}, ${it.longitude}" }
                ?: sentier?.let { "${it.pointDepart.latitude}, ${it.pointDepart.longitude}" },
            avertissementMeteo = avertissement
        )
        inscriptions.randonneursConfirmes(randonnee.id).forEach { id ->
            randonneurs.trouverParId(id)?.let { r ->
                notificateur.notifier(r.courriel.valeur, TypeNotification.RAPPEL, contenu, maintenant)
            }
        }
        return true
    }
}
