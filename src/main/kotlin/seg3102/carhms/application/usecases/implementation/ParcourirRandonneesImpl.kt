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

    override fun browseHikes(req: BrowseHikesDto): List<HikeSummaryDto> {
        val maintenant = LocalDateTime.now(horloge)
        val critere = CritereRecherche(
            sentierIds = req.nom?.takeIf { it.isNotBlank() }?.let { sentiers.idsParNom(it) },
            date = req.date,
            difficulte = req.diff?.let { d -> enumOuNull<Difficulte>(d) ?: return emptyList() }
        )
        val connecte = req.courriel?.let { randonneurs.trouverParCourriel(it) }
        return randonnees.rechercherOuvertes(critere, maintenant).map { r ->
            val sentier = sentiers.trouverSentier(r.sentierId)
            HikeSummaryDto(
                hikeId = r.id,
                titre = r.titre,
                sentier = sentier?.nom ?: r.sentierId,
                difficulte = r.difficulte.name,
                debut = r.debut,
                organisateur = randonneurs.trouverParId(r.organisateurId)?.nom ?: r.organisateurId,
                placesRestantes = r.capacite - inscriptions.nombreConfirmees(r.id),
                statut = r.statut.name,
                compatibleAvecMonNiveau = connecte?.let { politiqueNiveau.estAdmissible(it.niveau, r.difficulte) },
                sentierId = r.sentierId,
                rencontreLatitude = r.pointRencontre?.latitude ?: sentier?.pointDepart?.latitude,
                rencontreLongitude = r.pointRencontre?.longitude ?: sentier?.pointDepart?.longitude
            )
        }
    }
}
