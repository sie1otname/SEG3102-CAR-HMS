package seg3102.carhms.infrastructure.services.ccn

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.core.annotation.Order
import org.springframework.core.io.Resource
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.infrastructure.persistance.depots.SentierJpaRepository
import seg3102.carhms.infrastructure.persistance.entites.SentierJpa

/**
 * Réplication locale des sentiers publiés par la CCN (couche ArcGIS « Paths and Trails », parc de la Gatineau).
 * Le fichier GeoJSON est produit par outils/repliquer_sentiers_ccn.py; il est chargé au démarrage si la table est vide,
 * de sorte que le système fonctionne même si le service de la CCN est indisponible.
 */
@Component
@Order(1)
class ReplicationSentiersCcn(
    private val depot: SentierJpaRepository,
    private val json: ObjectMapper,
    @Value("\${carhms.ccn.source}") private val source: Resource,
    @Value("\${carhms.ccn.charger-au-demarrage:true}") private val chargerAuDemarrage: Boolean
) : ApplicationRunner {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments) {
        if (chargerAuDemarrage && depot.count() == 0L) {
            log.info("{} sentiers de la CCN répliqués depuis {}", repliquer(), source.description)
        }
    }

    @Transactional
    fun repliquer(): Int {
        val racine = source.inputStream.use { json.readTree(it) }
        val sentiers = racine["features"].map { versSentier(it) }
        depot.saveAll(sentiers)
        return sentiers.size
    }

    private fun versSentier(f: JsonNode): SentierJpa {
        val p = f["properties"]
        val depart = p["depart"]
        return SentierJpa(
            id = p["id"].asText(), nom = p["nom"].asText(), numeros = p["numeros"].joinToString(", ") { it.asText() },
            type = p["type"].asText(), surface = p["surface"].asText(), difficulte = p["difficulte"].asText(),
            saison = p["saison"].asText(), secteur = p["secteur"].asText(), zone = p["zone"].asText(),
            stationnement = p["stationnement"].asBoolean(), randonneePermise = p["randonneePermise"].asBoolean(),
            departLongitude = depart[0].asDouble(), departLatitude = depart[1].asDouble(),
            trace = json.writeValueAsString(f["geometry"]["coordinates"])
        )
    }
}
