package seg3102.carhms.domain.rapports.services

import seg3102.carhms.domain.rapports.objetsvaleurs.DonneesRandonnee
import seg3102.carhms.domain.rapports.objetsvaleurs.Periode
import seg3102.carhms.domain.rapports.objetsvaleurs.RapportUtilisationSentier

class CalculateurRapport {
    fun calculer(sentierId: String, periode: Periode, randonnees: List<DonneesRandonnee>): RapportUtilisationSentier {
        val retenues = randonnees.filter { periode.contient(it.date) }
        return RapportUtilisationSentier(
            sentierId, periode,
            nombreRandonnees = retenues.size,
            nombreParticipants = retenues.filterNot { it.annulee }.sumOf { it.participants },
            nombreAnnulees = retenues.count { it.annulee }
        )
    }
}
