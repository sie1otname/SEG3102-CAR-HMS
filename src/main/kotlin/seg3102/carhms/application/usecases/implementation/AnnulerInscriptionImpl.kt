package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.CancelSignUpDto
import seg3102.carhms.application.usecases.AnnulerInscription
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.communications.objetsvaleurs.ContenuMessage
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacade
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.time.LocalDateTime

class AnnulerInscriptionImpl(
    private val randonneurs: RandonneursFacade,
    private val randonnees: RandonneesFacade,
    private val inscriptions: InscriptionsFacade,
    private val sentiers: SentiersFacade,
    private val notificateur: Notificateur,
    private val horloge: Clock
) : AnnulerInscription {

    override fun cancelSignUp(req: CancelSignUpDto): Boolean =
        TODO("Réalisation du cas d'utilisation non implémentée")
}
