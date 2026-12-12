package seg3102.carhms.infrastructure.planification

import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import seg3102.carhms.application.dtos.queries.CloseHikeDto
import seg3102.carhms.application.dtos.queries.SendHikeReminderDto
import seg3102.carhms.application.usecases.ConsulterEcheances
import seg3102.carhms.application.usecases.EnvoyerRappel
import seg3102.carhms.application.usecases.FermerRandonnee

data class ResultatTache(val traitees: List<String>, val refusees: List<String>)

/**
 * Planificateur de l'infrastructure : déclenche les cas Fermer une randonnée (date limite atteinte)
 * et Envoyer un rappel (veille de la randonnée). Les administrateurs peuvent aussi le déclencher
 * immédiatement (POST /api/admin/taches/...), ce qui évite d'attendre une échéance réelle.
 */
@Component
class PlanificateurRandonnees(
    private val echeances: ConsulterEcheances,
    private val fermer: FermerRandonnee,
    private val rappel: EnvoyerRappel
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "\${carhms.planification.fermeture}")
    fun planifierFermetures() { fermerRandonneesEchues() }

    @Scheduled(cron = "\${carhms.planification.rappels}")
    fun planifierRappels() { envoyerRappels() }

    @Synchronized
    fun fermerRandonneesEchues(): ResultatTache {
        val (ok, refus) = echeances.dueForClosing().partition { fermer.closeHike(CloseHikeDto(it)) }
        if (ok.isNotEmpty()) log.info("Randonnées fermées : {}", ok)
        return ResultatTache(ok, refus)
    }

    @Synchronized
    fun envoyerRappels(): ResultatTache {
        val (ok, refus) = echeances.dueForReminder().partition { rappel.sendHikeReminder(SendHikeReminderDto(it)) }
        if (ok.isNotEmpty()) log.info("Rappels envoyés pour : {}", ok)
        return ResultatTache(ok, refus)
    }
}

@Configuration
@EnableScheduling
@ConditionalOnProperty("carhms.planification.actif", havingValue = "true", matchIfMissing = true)
class ActivationPlanification
