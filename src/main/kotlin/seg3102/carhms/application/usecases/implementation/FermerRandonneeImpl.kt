package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.usecases.MotifRefus
import seg3102.carhms.application.dtos.queries.CloseHikeDto
import seg3102.carhms.application.usecases.FermerRandonnee
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import java.time.Clock
import java.time.LocalDateTime

/** Déclenché par le système (minuterie) lorsque la date limite d'inscription est atteinte. */
class FermerRandonneeImpl(
    private val randonnees: RandonneesFacade,
    private val horloge: Clock
) : FermerRandonnee {

    override fun closeHike(req: CloseHikeDto): Boolean = try {
        randonnees.fermer(req.hikeId, LocalDateTime.now(horloge))
        true
    } catch (e: ExceptionDomaine) {
        MotifRefus.consigner(e)
        false
    }
}
