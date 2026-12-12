package seg3102.carhms.infrastructure.services.ccn

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.springframework.stereotype.Component
import seg3102.carhms.application.services.ServiceDonneesCcn
import seg3102.carhms.infrastructure.persistance.depots.SentierJpaRepository

/** Bonus : tracé des sentiers lu dans la réplication locale des données de la CCN. */
@Component
class ServiceDonneesCcnReplique(private val depot: SentierJpaRepository, private val json: ObjectMapper) : ServiceDonneesCcn {
    override fun traceDuSentier(sentierId: String): List<List<List<Double>>>? =
        depot.findById(sentierId).orElse(null)?.let { json.readValue(it.trace) }
}
