package seg3102.carhms.infrastructure

import org.hamcrest.Matchers.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpSession
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import seg3102.carhms.application.services.PrevisionMeteo
import seg3102.carhms.application.services.ServiceMeteo
import java.time.LocalDate

/**
 * Tests de bout en bout de l'API (contrôleur -> commande -> domaine -> base H2) avec les données de démonstration :
 * autorisations par rôle, connexion, déconnexion et cas principaux.
 */
@SpringBootTest(properties = [
    "spring.datasource.url=jdbc:h2:mem:api;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
    "carhms.planification.actif=false",
    "spring.mail.port=1",                         // SMTP injoignable : l'envoi échoue sans bloquer les commandes
    "carhms.meteo.url=http://meteo-invalide.local" // service météo injoignable
])
@AutoConfigureMockMvc
@DirtiesContext
class ApiWebTest {
    @Autowired lateinit var mvc: MockMvc
    @Autowired lateinit var meteo: ServiceMeteo

    private fun connexion(courriel: String, motDePasse: String): MockHttpSession {
        val session = MockHttpSession()
        mvc.perform(post("/api/auth/connexion").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content("""{"courriel":"$courriel","motDePasse":"$motDePasse"}"""))
            .andExpect(status().isOk)
        return session
    }

    @Test
    fun `seule la consultation des randonnees ouvertes est publique`() {
        mvc.perform(get("/api/randonnees")).andExpect(status().isOk).andExpect(jsonPath("$", hasSize<Any>(greaterThanOrEqualTo(4))))
        mvc.perform(get("/api/inscriptions/miennes")).andExpect(status().isUnauthorized)
        mvc.perform(get("/api/sentiers")).andExpect(status().isUnauthorized)
        mvc.perform(post("/api/randonnees").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `le trace d'un sentier et le point de rencontre sont publics (bonus carte)`() {
        mvc.perform(get("/api/sentiers/CCN-WOLF/trace")).andExpect(status().isOk)
            .andExpect(jsonPath("$.lignes[0][0]", hasSize<Any>(2)))
        mvc.perform(get("/api/sentiers/INCONNU/trace")).andExpect(status().isNotFound)
        mvc.perform(get("/api/randonnees")).andExpect(jsonPath("$[0].rencontreLatitude").isNumber)
    }

    @Test
    fun `connexion refusee avec un mauvais mot de passe`() {
        mvc.perform(post("/api/auth/connexion").with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content("""{"courriel":"alex.roy@cairn.ca","motDePasse":"mauvais"}""")).andExpect(status().isUnauthorized)
    }

    @Test
    fun `une requete sans jeton CSRF est refusee`() {
        mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
            .content("""{"courriel":"alex.roy@cairn.ca","motDePasse":"Randonneur2026!"}""")).andExpect(status().isForbidden)
    }

    @Test
    fun `un randonneur n'a pas acces aux fonctions d'administration ni aux profils des autres`() {
        val s = connexion("alex.roy@cairn.ca", "Randonneur2026!")
        mvc.perform(get("/api/auth/moi").session(s)).andExpect(jsonPath("$.administrateur").value(false))
        mvc.perform(get("/api/admin/randonneurs").session(s)).andExpect(status().isForbidden)
        mvc.perform(get("/api/inscriptions/miennes").session(s)).andExpect(jsonPath("$", hasSize<Any>(2)))
    }

    @Test
    fun `un randonneur ne peut pas creer de randonnee mais l'organisatrice le peut`() {
        val corps = """{"sentierId":"CCN-HURON","titre":"Test","description":"","debut":"${LocalDate.now().plusDays(7)}T10:00",
            "dureeMinutes":120,"dateLimite":"${LocalDate.now().plusDays(6)}T10:00","capacite":5}"""
        mvc.perform(post("/api/randonnees").session(connexion("alex.roy@cairn.ca", "Randonneur2026!")).with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(corps))
            .andExpect(status().isUnprocessableEntity).andExpect(jsonPath("$.message", containsString("organisateur")))
        mvc.perform(post("/api/randonnees").session(connexion("marie.tremblay@cairn.ca", "Organisateur2026!")).with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(corps)).andExpect(status().isCreated)
    }

    @Test
    fun `un administrateur genere le rapport d'utilisation et voit les randonneurs`() {
        val s = connexion("admin@cairn.ca", "Admin2026!")
        mvc.perform(get("/api/admin/randonneurs").session(s)).andExpect(jsonPath("$", hasSize<Any>(5)))
        mvc.perform(post("/api/admin/rapports/utilisation").session(s).with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content("""{"debut":"${LocalDate.now()}","fin":"${LocalDate.now().plusDays(30)}"}"""))
            .andExpect(status().isOk).andExpect(jsonPath("$.lignes", hasSize<Any>(greaterThanOrEqualTo(4))))
    }

    @Test
    fun `le rappel est envoye meme si le service meteo est injoignable`() {
        runCatching { meteo.previsions(45.5, -75.8, LocalDate.now()) }.also { kotlin.test.assertTrue(it.isFailure) }
        val s = connexion("admin@cairn.ca", "Admin2026!")
        mvc.perform(post("/api/admin/taches/rappels").session(s).with(csrf()))
            .andExpect(status().isOk).andExpect(jsonPath("$.traitees", hasSize<Any>(1)))
    }

    @Test
    fun `deconnexion`() {
        val s = connexion("jade.nguyen@cairn.ca", "Randonneur2026!")
        mvc.perform(post("/api/auth/deconnexion").session(s).with(csrf())).andExpect(status().isNoContent)
        mvc.perform(get("/api/inscriptions/miennes").session(s)).andExpect(status().isUnauthorized)
    }
}
