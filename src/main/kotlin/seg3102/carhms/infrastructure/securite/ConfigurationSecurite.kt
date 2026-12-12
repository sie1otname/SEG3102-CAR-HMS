package seg3102.carhms.infrastructure.securite

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.security.web.csrf.*
import org.springframework.util.StringUtils
import org.springframework.web.filter.OncePerRequestFilter
import seg3102.carhms.application.usecases.ConsulterIdentite
import java.util.function.Supplier

/**
 * Sécurité (attributs de qualité « authentification et autorisation » et « confidentialité ») :
 *  - session côté serveur (cookie HttpOnly, SameSite=Lax), identifiant de session renouvelé à la connexion;
 *  - mots de passe vérifiés avec BCrypt (jamais conservés en clair);
 *  - protection CSRF par jeton (cookie XSRF-TOKEN lu par Angular et renvoyé dans l'en-tête X-XSRF-TOKEN);
 *  - autorisations par rôle : seule la consultation des randonnées ouvertes et l'inscription au club
 *    (avec un code d'invitation) sont permises sans connexion.
 */
@Configuration
@EnableWebSecurity
class ConfigurationSecurite {

    @Bean
    fun utilisateurs(identite: ConsulterIdentite) = UserDetailsService { courriel ->
        val id = identite.identity(courriel) ?: throw UsernameNotFoundException("Compte inconnu")
        User.withUsername(id.email).password(id.passwordHash)
            .authorities(*id.roles.map { "ROLE_$it" }.toTypedArray())
            .build()
    }

    @Bean
    fun gestionnaireAuthentification(utilisateurs: UserDetailsService, encodeur: PasswordEncoder): AuthenticationManager =
        ProviderManager(DaoAuthenticationProvider(encodeur).apply { setUserDetailsService(utilisateurs) })

    @Bean
    fun depotContexte(): SecurityContextRepository = HttpSessionSecurityContextRepository()

    @Bean
    fun chaineSecurite(http: HttpSecurity, depotContexte: SecurityContextRepository): SecurityFilterChain {
        http
            .securityContext { it.securityContextRepository(depotContexte) }
            .csrf {
                it.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    .csrfTokenRequestHandler(GestionnaireJetonCsrfSpa())
            }
            .addFilterAfter(FiltreCookieCsrf(), BasicAuthenticationFilter::class.java)
            .authorizeHttpRequests {
                it
                    // Public : consultation des randonnées ouvertes, tracés des sentiers, adhésion avec code d'invitation
                    .requestMatchers(HttpMethod.GET, "/api/randonnees", "/api/randonnees/*", "/api/sentiers/*/trace").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/randonneurs").permitAll()
                    .requestMatchers("/api/auth/connexion", "/api/auth/moi").permitAll()
                    .requestMatchers("/api/admin/**").hasRole("ADMINISTRATEUR")
                    .requestMatchers("/api/**").authenticated()
                    .anyRequest().permitAll()
            }
            .exceptionHandling { it.authenticationEntryPoint(HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)) }
            .formLogin { it.disable() }
            .httpBasic { it.disable() }
            .logout {
                it.logoutUrl("/api/auth/deconnexion")
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID")
                    .logoutSuccessHandler(HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT))
            }
        return http.build()
    }
}

/** Gestion du jeton CSRF pour une application monopage (modèle recommandé par Spring Security). */
class GestionnaireJetonCsrfSpa : CsrfTokenRequestHandler {
    private val clair = CsrfTokenRequestAttributeHandler()
    private val masque = XorCsrfTokenRequestAttributeHandler()

    override fun handle(requete: HttpServletRequest, reponse: HttpServletResponse, jeton: Supplier<CsrfToken>) =
        masque.handle(requete, reponse, jeton)

    override fun resolveCsrfTokenValue(requete: HttpServletRequest, jeton: CsrfToken): String? =
        if (StringUtils.hasText(requete.getHeader(jeton.headerName))) clair.resolveCsrfTokenValue(requete, jeton)
        else masque.resolveCsrfTokenValue(requete, jeton)
}

/** Force l'émission du cookie XSRF-TOKEN à chaque réponse pour que l'application Angular puisse le lire. */
class FiltreCookieCsrf : OncePerRequestFilter() {
    override fun doFilterInternal(requete: HttpServletRequest, reponse: HttpServletResponse, suite: FilterChain) {
        (requete.getAttribute("_csrf") as? CsrfToken)?.token
        suite.doFilter(requete, reponse)
    }
}
