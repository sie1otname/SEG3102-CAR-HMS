package seg3102.carhms.contracts.stubs

import seg3102.carhms.application.services.PrevisionMeteo
import seg3102.carhms.application.services.ServiceCourriel
import seg3102.carhms.application.services.ServiceMeteo
import seg3102.carhms.domain.commun.EmetteurEvenements
import seg3102.carhms.domain.commun.EvenementDomaine
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** Stub de l'émetteur d'événements : conserve les événements émis pour vérifier les postconditions. */
class EmetteurEvenementsStub : EmetteurEvenements {
    val emis = mutableListOf<EvenementDomaine>()
    override fun emettre(evenement: EvenementDomaine) { emis += evenement }
}

data class CourrielEnvoye(val destinataire: String, val sujet: String, val corps: String)

class ServiceCourrielStub : ServiceCourriel {
    val envoyes = mutableListOf<CourrielEnvoye>()
    var enPanne = false
    override fun envoyer(destinataire: String, sujet: String, corps: String) {
        if (enPanne) throw IllegalStateException("Serveur de courriel indisponible")
        envoyes += CourrielEnvoye(destinataire, sujet, corps)
    }
}

class ServiceMeteoStub : ServiceMeteo {
    var prevision = PrevisionMeteo(pluie = false, neige = false, description = "Ensoleillé")
    var indisponible = false
    val demandes = mutableListOf<Triple<Double, Double, LocalDate>>()
    override fun previsions(latitude: Double, longitude: Double, date: LocalDate): PrevisionMeteo {
        demandes += Triple(latitude, longitude, date)
        if (indisponible) throw IllegalStateException("Service météo indisponible")
        return prevision
    }
}

/** Horloge réglable : chaque scénario fixe « maintenant ». */
class HorlogeReglable(private var instant: Instant = Instant.EPOCH, private val zone: ZoneId = ZoneId.of("America/Toronto")) : Clock() {
    override fun getZone(): ZoneId = zone
    override fun withZone(zone: ZoneId): Clock = HorlogeReglable(instant, zone)
    override fun instant(): Instant = instant
    fun regler(dateHeure: LocalDateTime) { instant = dateHeure.atZone(zone).toInstant() }
}
