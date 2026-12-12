package seg3102.carhms.infrastructure.web

import jakarta.validation.Valid
import jakarta.validation.constraints.*
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import seg3102.carhms.application.dtos.queries.*
import seg3102.carhms.application.dtos.resultats.HikeDetailsDto
import seg3102.carhms.application.dtos.resultats.ManagedHikeDto
import seg3102.carhms.application.usecases.*
import java.time.LocalDate
import java.time.LocalDateTime

data class NouvelleRandonnee(
    @field:NotBlank val sentierId: String = "",
    @field:NotBlank @field:Size(max = 120) val titre: String = "",
    @field:Size(max = 4000) val description: String = "",
    @field:NotNull val debut: LocalDateTime? = null,
    @field:Min(15) @field:Max(1440) val dureeMinutes: Int = 0,
    @field:NotNull val dateLimite: LocalDateTime? = null,
    @field:Min(1) @field:Max(200) val capacite: Int = 0,
    /** Bonus : point de rencontre choisi sur la carte. */
    val rencontreLatitude: Double? = null,
    val rencontreLongitude: Double? = null
)

data class Annulation(@field:NotBlank @field:Size(max = 1000) val motif: String = "")

/**
 * Adaptateur web des randonnées. Le contrôleur ne fait que traduire HTTP <-> commandes d'application;
 * il n'accède jamais aux dépôts ni au domaine.
 */
@RestController
@RequestMapping("/api/randonnees")
class RandonneesControleur(
    private val parcourir: ParcourirRandonnees,
    private val consulter: ConsulterRandonnee,
    private val gerees: ConsulterRandonneesGerees,
    private val creer: CreerRandonnee,
    private val inscrire: InscrireRandonnee,
    private val annuler: AnnulerRandonnee
) {
    /** Cas Parcourir les randonnées (public). */
    @GetMapping
    fun parcourir(
        @RequestParam(required = false) nom: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate?,
        @RequestParam(required = false) difficulte: String?,
        auth: Authentication?
    ) = parcourir.browseHikes(BrowseHikesDto(nom, date, difficulte?.takeIf { it.isNotBlank() }, auth.courriel))

    @GetMapping("/gerees")
    fun gerees(auth: Authentication): List<ManagedHikeDto> = gerees.managedHikes(auth.name)

    @GetMapping("/{id}")
    fun detail(@PathVariable id: String, auth: Authentication?): ResponseEntity<HikeDetailsDto> =
        consulter.hikeDetails(HikeDetailsQuery(id, auth.courriel))?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.notFound().build()

    /** Cas Créer une randonnée (organisateur certifié; vérifié par le domaine). */
    @PostMapping
    fun creer(@Valid @RequestBody r: NouvelleRandonnee, auth: Authentication) =
        commande("Randonnée créée", HttpStatus.CREATED) {
            creer.createHike(CreateHikeDto(auth.name, r.sentierId, r.titre.trim(), r.description.trim(), r.debut!!,
                r.dureeMinutes, r.dateLimite!!, r.capacite, r.rencontreLatitude, r.rencontreLongitude))
        }

    /** Cas S'inscrire à une randonnée. */
    @PostMapping("/{id}/inscriptions")
    fun inscrire(@PathVariable id: String, auth: Authentication) =
        commande("Inscription enregistrée : consultez votre courriel") { inscrire.signUpForHike(SignUpForHikeDto(id, auth.name)) }

    /** Cas Annuler une randonnée (organisateur de la randonnée ou administrateur; vérifié par l'application). */
    @PostMapping("/{id}/annulation")
    fun annuler(@PathVariable id: String, @Valid @RequestBody a: Annulation, auth: Authentication) =
        commande("Randonnée annulée; les participants ont été avisés") { annuler.cancelHike(CancelHikeDto(id, auth.name, a.motif.trim())) }
}
