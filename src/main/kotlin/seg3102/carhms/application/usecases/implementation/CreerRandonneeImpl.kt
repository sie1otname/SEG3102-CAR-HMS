package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.CreateHikeDto
import seg3102.carhms.application.usecases.CreerRandonnee
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime

class CreerRandonneeImpl(
    private val randonneurs: RandonneursFacade,
    private val sentiers: SentiersFacade,
    private val randonnees: RandonneesFacade,
    private val horloge: Clock
) : CreerRandonnee {

    override fun createHike(req: CreateHikeDto): Boolean =
        TODO("Réalisation du cas d'utilisation non implémentée")
}
