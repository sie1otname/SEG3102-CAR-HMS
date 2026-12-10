package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.RegisterHikerDto
import seg3102.carhms.application.usecases.EnregistrerRandonneur
import seg3102.carhms.domain.authentification.facade.AuthentificationFacade
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.randonneurs.facade.DemandeEnregistrement
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import java.time.Clock
import java.time.LocalDateTime

class EnregistrerRandonneurImpl(
    private val randonneurs: RandonneursFacade,
    private val authentification: AuthentificationFacade,
    private val horloge: Clock
) : EnregistrerRandonneur {

    override fun registerHiker(req: RegisterHikerDto): Boolean =
        TODO("Réalisation du cas d'utilisation non implémentée")
}
