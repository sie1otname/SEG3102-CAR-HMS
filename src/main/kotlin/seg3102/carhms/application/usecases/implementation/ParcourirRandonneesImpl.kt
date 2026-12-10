package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.BrowseHikesDto
import seg3102.carhms.application.dtos.queries.HikeSummaryDto
import seg3102.carhms.application.usecases.ParcourirRandonnees
import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacade
import seg3102.carhms.domain.inscriptions.services.PolitiqueNiveau
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonnees.objetsvaleurs.CritereRecherche
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.time.LocalDateTime

/** Requête (aucun changement d'état) : liste les randonnées ouvertes ou complètes, triées par date. */
class ParcourirRandonneesImpl(
    private val randonnees: RandonneesFacade,
    private val sentiers: SentiersFacade,
    private val inscriptions: InscriptionsFacade,
    private val randonneurs: RandonneursFacade,
    private val horloge: Clock,
    private val politiqueNiveau: PolitiqueNiveau = PolitiqueNiveau()
) : ParcourirRandonnees {

    override fun browseHikes(req: BrowseHikesDto): List<HikeSummaryDto> =
        TODO("Réalisation du cas d'utilisation non implémentée")
}
