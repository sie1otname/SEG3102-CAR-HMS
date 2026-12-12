package seg3102.carhms.domain.sentiers.facade

import seg3102.carhms.domain.commun.ElementIntrouvable
import seg3102.carhms.domain.sentiers.depots.SentierRepository
import seg3102.carhms.domain.sentiers.entites.Sentier
import seg3102.carhms.domain.sentiers.services.VerificateurPlanification
import java.time.LocalDate

class SentiersFacadeImpl(
    private val sentierRepository: SentierRepository,
    private val verificateur: VerificateurPlanification = VerificateurPlanification()
) : SentiersFacade {

    override fun trouverSentier(sentierId: String): Sentier? = sentierRepository.findById(sentierId)

    override fun verifierPlanifiable(sentierId: String, date: LocalDate): Sentier {
        val sentier = sentierRepository.findById(sentierId)
            ?: throw ElementIntrouvable("Sentier CCN $sentierId introuvable")
        verificateur.verifier(sentier, date)
        return sentier
    }

    override fun idsParNom(nom: String): Set<String> =
        sentierRepository.findByNomContenant(nom).map { it.id }.toSet()

    override fun tous() = sentierRepository.findAll().sortedBy { it.nom }
}
