package seg3102.carhms.infrastructure.web

import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import seg3102.carhms.application.dtos.queries.CancelSignUpDto
import seg3102.carhms.application.usecases.AnnulerInscription
import seg3102.carhms.application.usecases.ConsulterMesInscriptions

@RestController
@RequestMapping("/api/inscriptions")
class InscriptionsControleur(
    private val mesInscriptions: ConsulterMesInscriptions,
    private val annuler: AnnulerInscription
) {
    @GetMapping("/miennes")
    fun miennes(auth: Authentication) = mesInscriptions.myRegistrations(auth.name)

    /** Cas Annuler une inscription : seul le randonneur inscrit peut annuler (vérifié par le domaine). */
    @DeleteMapping("/{id}")
    fun annuler(@PathVariable id: String, auth: Authentication) =
        commande("Inscription annulée") { annuler.cancelSignUp(CancelSignUpDto(id, auth.name)) }
}
