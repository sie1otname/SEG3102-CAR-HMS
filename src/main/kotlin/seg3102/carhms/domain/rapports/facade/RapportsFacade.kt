package seg3102.carhms.domain.rapports.facade

import seg3102.carhms.domain.rapports.objetsvaleurs.DonneesRandonnee
import seg3102.carhms.domain.rapports.objetsvaleurs.Periode
import seg3102.carhms.domain.rapports.objetsvaleurs.RapportUtilisationSentier
import seg3102.carhms.domain.rapports.services.CalculateurRapport

/** Façade du sous-domaine Rapports (le cas Générer le rapport sera réalisé dans un livrable ultérieur). */
interface RapportsFacade {
    fun genererRapport(sentierId: String, periode: Periode, randonnees: List<DonneesRandonnee>): RapportUtilisationSentier
}

class RapportsFacadeImpl(private val calculateur: CalculateurRapport = CalculateurRapport()) : RapportsFacade {
    override fun genererRapport(sentierId: String, periode: Periode, randonnees: List<DonneesRandonnee>) =
        calculateur.calculer(sentierId, periode, randonnees)
}
