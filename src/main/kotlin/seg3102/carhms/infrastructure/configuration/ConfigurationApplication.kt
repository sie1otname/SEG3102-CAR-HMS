package seg3102.carhms.infrastructure.configuration

import org.aopalliance.intercept.MethodInterceptor
import org.springframework.aop.framework.ProxyFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.interceptor.MatchAlwaysTransactionAttributeSource
import org.springframework.transaction.interceptor.TransactionInterceptor
import seg3102.carhms.application.services.ServiceCourriel
import seg3102.carhms.application.services.ServiceDonneesCcn
import seg3102.carhms.application.services.ServiceMeteo
import seg3102.carhms.application.usecases.*
import seg3102.carhms.application.usecases.implementation.*
import seg3102.carhms.domain.authentification.facade.AuthentificationFacade
import seg3102.carhms.domain.communications.facade.CommunicationsFacade
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacade
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.rapports.facade.RapportsFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.util.concurrent.locks.ReentrantLock

/**
 * Racine de composition de la couche application : chaque réalisation de cas d'utilisation (Kotlin pur)
 * est exposée sous son interface, enveloppée par l'infrastructure dans
 *  - une transaction (tout ou rien : une erreur technique annule toutes les écritures de la commande);
 *  - pour les commandes qui modifient les places d'une randonnée, un verrou commun qui sérialise
 *    les inscriptions concurrentes (aucun dépassement de capacité, ordre de la liste d'attente respecté).
 */
@Configuration
class ConfigurationApplication(private val transactions: PlatformTransactionManager) {

    private val verrouPlaces = ReentrantLock(true)

    private fun <T : Any> transactionnel(cible: T, type: Class<T>, serialise: Boolean = false): T {
        val proxy = ProxyFactory(cible)
        proxy.setInterfaces(type)
        if (serialise) proxy.addAdvice(MethodInterceptor { appel ->
            verrouPlaces.lock()
            try { appel.proceed() } finally { verrouPlaces.unlock() }
        })
        proxy.addAdvice(TransactionInterceptor(transactions, MatchAlwaysTransactionAttributeSource()))
        @Suppress("UNCHECKED_CAST")
        return proxy.proxy as T
    }

    @Bean
    fun notificateur(communications: CommunicationsFacade, courriel: ServiceCourriel) = Notificateur(communications, courriel)

    // --- Commandes du livrable 1 ---
    @Bean
    fun creerRandonnee(rn: RandonneursFacade, s: SentiersFacade, r: RandonneesFacade, h: Clock): CreerRandonnee =
        transactionnel(CreerRandonneeImpl(rn, s, r, h), CreerRandonnee::class.java)

    @Bean
    fun inscrireRandonnee(rn: RandonneursFacade, r: RandonneesFacade, i: InscriptionsFacade, s: SentiersFacade,
                          n: Notificateur, h: Clock): InscrireRandonnee =
        transactionnel(InscrireRandonneeImpl(rn, r, i, s, n, h), InscrireRandonnee::class.java, serialise = true)

    @Bean
    fun annulerInscription(rn: RandonneursFacade, r: RandonneesFacade, i: InscriptionsFacade, s: SentiersFacade,
                           n: Notificateur, h: Clock): AnnulerInscription =
        transactionnel(AnnulerInscriptionImpl(rn, r, i, s, n, h), AnnulerInscription::class.java, serialise = true)

    @Bean
    fun enregistrerRandonneur(rn: RandonneursFacade, a: AuthentificationFacade, h: Clock): EnregistrerRandonneur =
        transactionnel(EnregistrerRandonneurImpl(rn, a, h), EnregistrerRandonneur::class.java)

    @Bean
    fun mettreAJourRandonneur(rn: RandonneursFacade, a: AuthentificationFacade, h: Clock): MettreAJourRandonneur =
        transactionnel(MettreAJourRandonneurImpl(rn, a, h), MettreAJourRandonneur::class.java)

    @Bean
    fun fermerRandonnee(r: RandonneesFacade, h: Clock): FermerRandonnee =
        transactionnel(FermerRandonneeImpl(r, h), FermerRandonnee::class.java, serialise = true)

    @Bean
    fun envoyerRappel(r: RandonneesFacade, s: SentiersFacade, i: InscriptionsFacade, rn: RandonneursFacade,
                      n: Notificateur, m: ServiceMeteo, h: Clock): EnvoyerRappel =
        transactionnel(EnvoyerRappelImpl(r, s, i, rn, n, m, h), EnvoyerRappel::class.java)

    @Bean
    fun annulerRandonnee(r: RandonneesFacade, rn: RandonneursFacade, a: AuthentificationFacade, i: InscriptionsFacade,
                         s: SentiersFacade, n: Notificateur, h: Clock): AnnulerRandonnee =
        transactionnel(AnnulerRandonneeImpl(r, rn, a, i, s, n, h), AnnulerRandonnee::class.java, serialise = true)

    @Bean
    fun parcourirRandonnees(r: RandonneesFacade, s: SentiersFacade, i: InscriptionsFacade, rn: RandonneursFacade,
                            h: Clock): ParcourirRandonnees =
        transactionnel(ParcourirRandonneesImpl(r, s, i, rn, h), ParcourirRandonnees::class.java)

    // --- Consultations et rapport du livrable 3 ---
    @Bean
    fun consulterIdentite(a: AuthentificationFacade, rn: RandonneursFacade): ConsulterIdentite =
        transactionnel(ConsulterIdentiteImpl(a, rn), ConsulterIdentite::class.java)

    @Bean
    fun consulterSentiers(s: SentiersFacade): ConsulterSentiers =
        transactionnel(ConsulterSentiersImpl(s), ConsulterSentiers::class.java)

    @Bean
    fun consulterRandonnee(r: RandonneesFacade, s: SentiersFacade, i: InscriptionsFacade, rn: RandonneursFacade,
                           a: AuthentificationFacade, h: Clock): ConsulterRandonnee =
        transactionnel(ConsulterRandonneeImpl(r, s, i, rn, a, h), ConsulterRandonnee::class.java)

    @Bean
    fun consulterMesInscriptions(r: RandonneesFacade, s: SentiersFacade, i: InscriptionsFacade, rn: RandonneursFacade,
                                 h: Clock): ConsulterMesInscriptions =
        transactionnel(ConsulterMesInscriptionsImpl(r, s, i, rn, h), ConsulterMesInscriptions::class.java)

    @Bean
    fun consulterRandonneesGerees(r: RandonneesFacade, s: SentiersFacade, i: InscriptionsFacade, rn: RandonneursFacade,
                                  a: AuthentificationFacade): ConsulterRandonneesGerees =
        transactionnel(ConsulterRandonneesGereesImpl(r, s, i, rn, a), ConsulterRandonneesGerees::class.java)

    @Bean
    fun consulterRandonneurs(rn: RandonneursFacade, a: AuthentificationFacade): ConsulterRandonneurs =
        transactionnel(ConsulterRandonneursImpl(rn, a), ConsulterRandonneurs::class.java)

    @Bean
    fun genererRapportUtilisation(r: RandonneesFacade, s: SentiersFacade, i: InscriptionsFacade, rp: RapportsFacade,
                                  a: AuthentificationFacade): GenererRapportUtilisation =
        transactionnel(GenererRapportUtilisationImpl(r, s, i, rp, a), GenererRapportUtilisation::class.java)

    @Bean
    fun consulterTraceSentier(ccn: ServiceDonneesCcn): ConsulterTraceSentier =
        transactionnel(ConsulterTraceSentierImpl(ccn), ConsulterTraceSentier::class.java)

    @Bean
    fun consulterEcheances(r: RandonneesFacade, h: Clock): ConsulterEcheances =
        transactionnel(ConsulterEcheancesImpl(r, h), ConsulterEcheances::class.java)
}
