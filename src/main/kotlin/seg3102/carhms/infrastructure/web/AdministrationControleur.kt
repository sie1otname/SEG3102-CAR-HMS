package seg3102.carhms.infrastructure.web

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import seg3102.carhms.application.dtos.queries.CloseHikeDto
import seg3102.carhms.application.dtos.queries.SendHikeReminderDto
import seg3102.carhms.application.dtos.queries.TrailReportQuery
import seg3102.carhms.application.dtos.queries.UpdateHikerDto
import seg3102.carhms.application.dtos.resultats.TrailReportDto
import seg3102.carhms.application.usecases.*
import seg3102.carhms.infrastructure.planification.PlanificateurRandonnees
import java.time.LocalDate

data class ModificationAdministrative(
    val statutAdhesion: String? = null,
    val certificationNumero: String? = null,
    val certificationDebut: LocalDate? = null,
    val certificationFin: LocalDate? = null,
    val niveauOrganisateur: String? = null
)

data class DemandeRapport(val sentierId: String? = null, @field:NotNull val debut: LocalDate? = null, @field:NotNull val fin: LocalDate? = null)

/** Fonctions réservées aux administrateurs (règle « /api/admin/ » de ConfigurationSecurite). */
@RestController
@RequestMapping("/api/admin")
class AdministrationControleur(
    private val randonneurs: ConsulterRandonneurs,
    private val mettreAJour: MettreAJourRandonneur,
    private val rapport: GenererRapportUtilisation,
    private val fermer: FermerRandonnee,
    private val rappel: EnvoyerRappel,
    private val planificateur: PlanificateurRandonnees
) {
    @GetMapping("/randonneurs")
    fun randonneurs(auth: Authentication) = randonneurs.listHikers(auth.name)

    /** Cas Mettre à jour un randonneur : statut d'adhésion et certification de chef de randonnée. */
    @PutMapping("/randonneurs/{courriel}")
    fun modifier(@PathVariable courriel: String, @RequestBody m: ModificationAdministrative, auth: Authentication) =
        commande("Randonneur mis à jour") {
            mettreAJour.updateHiker(UpdateHikerDto(auth.name, courriel, statut = m.statutAdhesion.vide(),
                certNum = m.certificationNumero.vide(), certDeb = m.certificationDebut, certFin = m.certificationFin,
                nivOrg = m.niveauOrganisateur.vide()))
        }

    /** Cas Générer le rapport d'utilisation des sentiers. */
    @PostMapping("/rapports/utilisation")
    fun rapport(@Valid @RequestBody d: DemandeRapport, auth: Authentication): ResponseEntity<Any> =
        rapport.trailUsageReport(TrailReportQuery(auth.name, d.sentierId.vide(), d.debut!!, d.fin!!))
            ?.let { ResponseEntity.ok<Any>(it) }
            ?: ResponseEntity.unprocessableEntity().body(ReponseCommande(false, MotifRefus.consommer() ?: "Rapport impossible"))

    /** Déclenchement manuel du planificateur (tests et démonstration, sans attendre l'échéance réelle). */
    @PostMapping("/taches/fermetures")
    fun fermetures() = planificateur.fermerRandonneesEchues()

    @PostMapping("/taches/rappels")
    fun rappels() = planificateur.envoyerRappels()

    @PostMapping("/randonnees/{id}/fermeture")
    fun fermer(@PathVariable id: String) = commande("Randonnée fermée") { fermer.closeHike(CloseHikeDto(id)) }

    @PostMapping("/randonnees/{id}/rappel")
    fun rappel(@PathVariable id: String) = commande("Rappels envoyés aux participants confirmés") {
        rappel.sendHikeReminder(SendHikeReminderDto(id))
    }
}
