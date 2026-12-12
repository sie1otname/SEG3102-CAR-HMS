package seg3102.carhms.infrastructure.configuration

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import seg3102.carhms.domain.authentification.depots.UtilisateurRepository
import seg3102.carhms.domain.authentification.facade.AuthentificationFacade
import seg3102.carhms.domain.authentification.facade.AuthentificationFacadeImpl
import seg3102.carhms.domain.authentification.fabriques.UtilisateurFactory
import seg3102.carhms.domain.commun.EmetteurEvenements
import seg3102.carhms.domain.communications.depots.NotificationRepository
import seg3102.carhms.domain.communications.fabriques.NotificationFactory
import seg3102.carhms.domain.communications.facade.CommunicationsFacade
import seg3102.carhms.domain.communications.facade.CommunicationsFacadeImpl
import seg3102.carhms.domain.inscriptions.depots.InscriptionRepository
import seg3102.carhms.domain.inscriptions.fabriques.InscriptionFactory
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacade
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacadeImpl
import seg3102.carhms.domain.randonnees.depots.RandonneeRepository
import seg3102.carhms.domain.randonnees.fabriques.RandonneeFactory
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonnees.facade.RandonneesFacadeImpl
import seg3102.carhms.domain.randonneurs.depots.CodeInvitationRepository
import seg3102.carhms.domain.randonneurs.depots.RandonneurRepository
import seg3102.carhms.domain.randonneurs.fabriques.RandonneurFactory
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacadeImpl
import seg3102.carhms.domain.rapports.facade.RapportsFacade
import seg3102.carhms.domain.rapports.facade.RapportsFacadeImpl
import seg3102.carhms.domain.sentiers.depots.SentierRepository
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacadeImpl
import java.time.Clock
import java.time.ZoneId

/**
 * Racine de composition : les façades du domaine (Kotlin pur, sans annotation Spring) reçoivent par injection
 * les adaptateurs de l'infrastructure qui implémentent leurs interfaces de dépôts, de fabriques et d'émetteur.
 */
@Configuration
class ConfigurationDomaine {
    @Bean
    fun horloge(@Value("\${carhms.fuseau-horaire}") fuseau: String): Clock = Clock.system(ZoneId.of(fuseau))

    @Bean
    fun encodeurMotsDePasse(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun sentiersFacade(depot: SentierRepository): SentiersFacade = SentiersFacadeImpl(depot)

    @Bean
    fun randonneursFacade(depot: RandonneurRepository, codes: CodeInvitationRepository, fabrique: RandonneurFactory,
                          emetteur: EmetteurEvenements): RandonneursFacade =
        RandonneursFacadeImpl(depot, codes, fabrique, emetteur)

    @Bean
    fun authentificationFacade(depot: UtilisateurRepository, fabrique: UtilisateurFactory,
                               emetteur: EmetteurEvenements): AuthentificationFacade =
        AuthentificationFacadeImpl(depot, fabrique, emetteur)

    @Bean
    fun randonneesFacade(depot: RandonneeRepository, fabrique: RandonneeFactory, emetteur: EmetteurEvenements): RandonneesFacade =
        RandonneesFacadeImpl(depot, fabrique, emetteur)

    @Bean
    fun inscriptionsFacade(depot: InscriptionRepository, fabrique: InscriptionFactory, emetteur: EmetteurEvenements): InscriptionsFacade =
        InscriptionsFacadeImpl(depot, fabrique, emetteur)

    @Bean
    fun communicationsFacade(depot: NotificationRepository, fabrique: NotificationFactory,
                             emetteur: EmetteurEvenements): CommunicationsFacade =
        CommunicationsFacadeImpl(depot, fabrique, emetteur)

    @Bean
    fun rapportsFacade(): RapportsFacade = RapportsFacadeImpl()
}
