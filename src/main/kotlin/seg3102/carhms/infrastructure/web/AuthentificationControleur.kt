package seg3102.carhms.infrastructure.web

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.bind.annotation.*
import seg3102.carhms.application.usecases.ConsulterIdentite

data class Connexion(@field:NotBlank val courriel: String = "", @field:NotBlank val motDePasse: String = "")

data class UtilisateurConnecte(
    val courriel: String,
    val nom: String?,
    val roles: Set<String>,
    val administrateur: Boolean,
    val randonneur: Boolean,
    val organisateur: Boolean
)

/** Cas Se connecter / Se déconnecter (la déconnexion est POST /api/auth/deconnexion, voir ConfigurationSecurite). */
@RestController
@RequestMapping("/api/auth")
class AuthentificationControleur(
    private val authentification: AuthenticationManager,
    private val depotContexte: SecurityContextRepository,
    private val identite: ConsulterIdentite
) {
    @PostMapping("/connexion")
    fun connexion(@Valid @RequestBody c: Connexion, requete: HttpServletRequest, reponse: HttpServletResponse): ResponseEntity<Any> =
        try {
            val auth = authentification.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(c.courriel.trim(), c.motDePasse))
            requete.getSession(false)?.let { requete.changeSessionId() } // protection contre la fixation de session
            val contexte = SecurityContextHolder.createEmptyContext().apply { authentication = auth }
            SecurityContextHolder.setContext(contexte)
            depotContexte.saveContext(contexte, requete, reponse)
            ResponseEntity.ok(utilisateur(auth.name))
        } catch (e: AuthenticationException) {
            ResponseEntity.status(401).body(ReponseCommande(false, "Courriel ou mot de passe invalide"))
        }

    /** Utilisateur connecté (204 si aucun) : sert aussi à obtenir le jeton CSRF au démarrage de l'application. */
    @GetMapping("/moi")
    fun moi(auth: Authentication?): ResponseEntity<UtilisateurConnecte> =
        auth.courriel?.let { ResponseEntity.ok(utilisateur(it)) } ?: ResponseEntity.noContent().build()

    private fun utilisateur(courriel: String): UtilisateurConnecte {
        val id = identite.identity(courriel)!!
        return UtilisateurConnecte(id.email, id.name, id.roles, "ADMINISTRATEUR" in id.roles, id.hikerId != null, id.organizer)
    }
}
