package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.CancelHikeDto
import seg3102.carhms.application.usecases.AnnulerRandonnee
import seg3102.carhms.domain.authentification.facade.AuthentificationFacade
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.commun.ElementIntrouvable
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.communications.objetsvaleurs.ContenuMessage
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacade
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.time.LocalDateTime

class AnnulerRandonneeImpl(
    private val randonnees: RandonneesFacade,
    private val randonneurs: RandonneursFacade,
    private val authentification: AuthentificationFacade,
    private val inscriptions: InscriptionsFacade,
    private val sentiers: SentiersFacade,
    private val notificateur: Notificateur,
    private val horloge: Clock
) : AnnulerRandonnee {

    override fun cancelHike(req: CancelHikeDto): Boolean =
        TODO("Réalisation du cas d'utilisation non implémentée")
}
