package seg3102.carhms.infrastructure.web

import jakarta.validation.Valid
import jakarta.validation.constraints.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import seg3102.carhms.application.dtos.queries.HikerProfileQuery
import seg3102.carhms.application.dtos.queries.RegisterHikerDto
import seg3102.carhms.application.dtos.queries.UpdateHikerDto
import seg3102.carhms.application.dtos.resultats.HikerProfileDto
import seg3102.carhms.application.usecases.ConsulterRandonneurs
import seg3102.carhms.application.usecases.EnregistrerRandonneur
import seg3102.carhms.application.usecases.MettreAJourRandonneur
import java.time.LocalDate

data class Adhesion(
    @field:NotBlank val codeInvitation: String = "",
    @field:Email @field:NotBlank val courriel: String = "",
    @field:Size(min = 8, max = 100) val motDePasse: String = "",
    @field:NotBlank val nom: String = "",
    @field:NotBlank val telephone: String = "",
    @field:NotBlank val adresse: String = "",
    @field:NotNull @field:Past val dateNaissance: LocalDate? = null,
    @field:NotBlank val contactUrgenceNom: String = "",
    @field:NotBlank val contactUrgenceTelephone: String = "",
    @field:NotBlank val niveau: String = "",
    val accordDecharge: Boolean = false,
    val tuteurLegal: String? = null
)

data class ModificationProfil(
    val nom: String? = null,
    val telephone: String? = null,
    val adresse: String? = null,
    val niveau: String? = null
)

/** Cas Enregistrer un randonneur (public, avec code d'invitation) et Mettre à jour un randonneur (soi-même). */
@RestController
@RequestMapping("/api/randonneurs")
class RandonneursControleur(
    private val enregistrer: EnregistrerRandonneur,
    private val mettreAJour: MettreAJourRandonneur,
    private val consulter: ConsulterRandonneurs
) {
    @PostMapping
    fun enregistrer(@Valid @RequestBody a: Adhesion) = commande("Bienvenue au club! Vous pouvez maintenant vous connecter.", HttpStatus.CREATED) {
        enregistrer.registerHiker(RegisterHikerDto(a.codeInvitation.trim(), a.courriel.trim().lowercase(), a.motDePasse, a.nom.trim(),
            a.telephone.trim(), a.adresse.trim(), a.dateNaissance!!, a.contactUrgenceNom.trim(), a.contactUrgenceTelephone.trim(),
            a.niveau, a.accordDecharge, a.tuteurLegal?.trim()?.takeIf { it.isNotBlank() }))
    }

    @GetMapping("/moi")
    fun moi(auth: Authentication): ResponseEntity<HikerProfileDto> =
        consulter.hikerProfile(HikerProfileQuery(auth.name, auth.name))?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()

    @PutMapping("/moi")
    fun modifier(@RequestBody m: ModificationProfil, auth: Authentication) = commande("Profil mis à jour") {
        mettreAJour.updateHiker(UpdateHikerDto(auth.name, auth.name, m.nom.vide(), m.telephone.vide(), m.adresse.vide(), m.niveau.vide()))
    }
}

internal fun String?.vide() = this?.trim()?.takeIf { it.isNotEmpty() }
