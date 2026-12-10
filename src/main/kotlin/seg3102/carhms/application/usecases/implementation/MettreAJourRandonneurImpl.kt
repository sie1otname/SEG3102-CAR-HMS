package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.UpdateHikerDto
import seg3102.carhms.application.usecases.MettreAJourRandonneur
import seg3102.carhms.domain.authentification.facade.AuthentificationFacade
import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.commun.ViolationRegleMetier
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.randonneurs.objetsvaleurs.CertificationChef
import seg3102.carhms.domain.randonneurs.objetsvaleurs.StatutAdhesion
import java.time.Clock
import java.time.LocalDateTime

class MettreAJourRandonneurImpl(
    private val randonneurs: RandonneursFacade,
    private val authentification: AuthentificationFacade,
    private val horloge: Clock
) : MettreAJourRandonneur {

    override fun updateHiker(req: UpdateHikerDto): Boolean =
        TODO("Réalisation du cas d'utilisation non implémentée")
}
