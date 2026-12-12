package seg3102.carhms.infrastructure.services.meteo

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import seg3102.carhms.application.services.PrevisionMeteo
import seg3102.carhms.application.services.ServiceMeteo
import java.time.LocalDate

/**
 * Adaptateur du service météorologique (Open-Meteo, gratuit et sans clé).
 * Délais d'attente courts : si le service est injoignable, une exception est levée et la réalisation
 * Envoyer un rappel envoie le rappel sans avertissement météo (attribut de qualité).
 */
@Component
class ServiceMeteoOpenMeteo(
    @Value("\${carhms.meteo.url}") url: String,
    @Value("\${carhms.meteo.delai-secondes:5}") delaiSecondes: Int,
    @Value("\${carhms.fuseau-horaire}") private val fuseau: String
) : ServiceMeteo {

    private val client = RestClient.builder()
        .baseUrl(url)
        .requestFactory(SimpleClientHttpRequestFactory().apply {
            setConnectTimeout(delaiSecondes * 1000)
            setReadTimeout(delaiSecondes * 1000)
        })
        .build()

    override fun previsions(latitude: Double, longitude: Double, date: LocalDate): PrevisionMeteo {
        val reponse = client.get()
            .uri { b ->
                b.path("/v1/forecast")
                    .queryParam("latitude", latitude).queryParam("longitude", longitude)
                    .queryParam("daily", "weather_code,rain_sum,showers_sum,snowfall_sum,precipitation_probability_max")
                    .queryParam("timezone", fuseau)
                    .queryParam("start_date", date).queryParam("end_date", date)
                    .build()
            }
            .retrieve()
            .body(JsonNode::class.java) ?: error("Réponse vide du service météo")
        val jour = reponse["daily"] ?: error("Prévisions absentes")
        val code = jour["weather_code"][0].asInt()
        val pluieMm = jour["rain_sum"][0].asDouble() + jour["showers_sum"][0].asDouble()
        val neigeCm = jour["snowfall_sum"][0].asDouble()
        val probabilite = jour["precipitation_probability_max"]?.get(0)?.asInt() ?: 0
        val pluie = pluieMm >= 1.0 || code in 51..67 || code in 80..82 || code in 95..99
        val neige = neigeCm > 0.0 || code in 71..77 || code in 85..86
        val description = buildString {
            append(DESCRIPTIONS[code] ?: "conditions variables")
            if (pluie) append(", pluie prévue : %.1f mm".format(pluieMm))
            if (neige) append(", neige prévue : %.1f cm".format(neigeCm))
            append(" (probabilité de précipitations : $probabilite %)")
        }
        return PrevisionMeteo(pluie, neige, description.replaceFirstChar { it.uppercase() })
    }

    companion object {
        /** Codes météo de l'OMM utilisés par Open-Meteo. */
        private val DESCRIPTIONS = mapOf(
            0 to "ciel dégagé", 1 to "généralement dégagé", 2 to "partiellement nuageux", 3 to "couvert",
            45 to "brouillard", 48 to "brouillard givrant", 51 to "bruine légère", 53 to "bruine", 55 to "bruine forte",
            56 to "bruine verglaçante", 57 to "bruine verglaçante forte", 61 to "pluie faible", 63 to "pluie modérée",
            65 to "pluie forte", 66 to "pluie verglaçante", 67 to "pluie verglaçante forte", 71 to "neige faible",
            73 to "neige modérée", 75 to "neige forte", 77 to "grains de neige", 80 to "averses de pluie",
            81 to "averses de pluie modérées", 82 to "averses de pluie violentes", 85 to "averses de neige",
            86 to "averses de neige fortes", 95 to "orages", 96 to "orages avec grêle", 99 to "orages avec forte grêle"
        )
    }
}
