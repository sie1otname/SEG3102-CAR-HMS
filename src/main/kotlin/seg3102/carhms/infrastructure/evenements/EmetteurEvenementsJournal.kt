package seg3102.carhms.infrastructure.evenements

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import seg3102.carhms.domain.commun.EmetteurEvenements
import seg3102.carhms.domain.commun.EvenementDomaine
import seg3102.carhms.infrastructure.persistance.depots.EvenementJournalJpaRepository
import seg3102.carhms.infrastructure.persistance.entites.EvenementJournalJpa

/**
 * Implémentation de l'émetteur d'événements de domaine : chaque événement est journalisé en base
 * (traçabilité de qui a effectué chaque étape) puis publié aux écouteurs Spring de l'infrastructure.
 */
@Component
class EmetteurEvenementsJournal(
    private val journal: EvenementJournalJpaRepository,
    private val publieur: ApplicationEventPublisher,
    private val json: ObjectMapper
) : EmetteurEvenements {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun emettre(evenement: EvenementDomaine) {
        val contenu = json.writeValueAsString(evenement)
        journal.save(EvenementJournalJpa(type = evenement.javaClass.simpleName, survenuLe = evenement.survenuLe, contenu = contenu.take(4000)))
        log.info("Événement {} : {}", evenement.javaClass.simpleName, contenu)
        publieur.publishEvent(evenement)
    }
}
