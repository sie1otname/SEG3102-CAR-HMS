package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.SignUpForHikeDto
import seg3102.carhms.application.usecases.InscrireRandonnee
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.communications.objetsvaleurs.ContenuMessage
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacade
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.time.LocalDateTime

class InscrireRandonneeImpl(
    private val randonneurs: RandonneursFacade,
    private val randonnees: RandonneesFacade,
    private val inscriptions: InscriptionsFacade,
    private val sentiers: SentiersFacade,
    private val notificateur: Notificateur,
    private val horloge: Clock
) : InscrireRandonnee {

    override fun signUpForHike(req: SignUpForHikeDto): Boolean =
        TODO("Réalisation du cas d'utilisation non implémentée")
}
