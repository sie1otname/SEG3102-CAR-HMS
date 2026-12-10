package seg3102.carhms.application.usecases.implementation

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

    override fun sendHikeReminder(req: SendHikeReminderDto): Boolean =
        TODO("Réalisation du cas d'utilisation non implémentée")
}
