package seg3102.carhms.infrastructure.donnees

import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate
import seg3102.carhms.application.dtos.queries.*
import seg3102.carhms.application.usecases.*
import seg3102.carhms.domain.authentification.facade.AuthentificationFacade
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.randonneurs.depots.CodeInvitationRepository
import seg3102.carhms.domain.randonneurs.entites.CodeInvitation
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/**
 * Jeu de données de démonstration (comptes du README, codes d'invitation, randonnées relatives à la date du jour).
 * Les randonneurs, la certification, les randonnées et les inscriptions sont créés par les cas d'utilisation
 * eux-mêmes, donc avec toutes les règles du domaine. Chargé seulement si la base ne contient aucun compte.
 */
@Component
@Order(2)
@ConditionalOnProperty("carhms.demo.actif", havingValue = "true", matchIfMissing = true)
class DonneesDemonstration(
    private val authentification: AuthentificationFacade,
    private val identite: ConsulterIdentite,
    private val codes: CodeInvitationRepository,
    private val enregistrer: EnregistrerRandonneur,
    private val mettreAJour: MettreAJourRandonneur,
    private val creer: CreerRandonnee,
    private val inscrire: InscrireRandonnee,
    private val parcourir: ParcourirRandonnees,
    private val transactions: TransactionTemplate,
    private val horloge: Clock
) : ApplicationRunner {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments) {
        if (identite.identity(ADMIN) != null) return
        log.info("Chargement des données de démonstration")
        transactions.executeWithoutResult {
            authentification.creerCompte(ADMIN, "Admin2026!", Role.ADMINISTRATEUR, LocalDateTime.now(horloge))
            (1..12).forEach { codes.save(CodeInvitation("CAIRN-2026-%03d".format(it))) }
        }
        randonneur("CAIRN-2026-001", ORGANISATRICE, "Organisateur2026!", "Marie Tremblay", "EXPERT")
        randonneur("CAIRN-2026-002", "alex.roy@cairn.ca", "Randonneur2026!", "Alex Roy", "AVANCE")
        randonneur("CAIRN-2026-003", "jade.nguyen@cairn.ca", "Randonneur2026!", "Jade Nguyen", "EXPERT")
        randonneur("CAIRN-2026-004", "samuel.cote@cairn.ca", "Randonneur2026!", "Samuel Côté", "AVANCE")
        randonneur("CAIRN-2026-005", "noah.gagnon@cairn.ca", "Randonneur2026!", "Noah Gagnon", "DEBUTANT")
        verifier("certification", mettreAJour.updateHiker(UpdateHikerDto(ADMIN, ORGANISATRICE, certNum = "CHEF-2026-017",
            certDeb = LocalDate.of(2026, 1, 15), certFin = LocalDate.of(2028, 1, 15), nivOrg = "TRES_DIFFICILE")))

        val aujourdhui = LocalDate.now(horloge)
        val demain = aujourdhui.plusDays(1)
        randonnee("CCN-CHAMPLAIN-LOOKOUT", "Lever de soleil au belvédère Champlain",
            "Courte marche facile jusqu'au belvédère, idéale pour une première sortie avec le club.",
            demain.atTime(9, 0), 120, demain.atTime(7, 0), 12)
        randonnee("CCN-WOLF", "Boucle exigeante du sentier Des Loups",
            "Boucle de 8 km avec dénivelé important. Bonne forme physique et bottes à crampons requises.",
            aujourdhui.plusDays(6).atTime(8, 30), 300, aujourdhui.plusDays(5).atTime(20, 0), 2)
        randonnee("CCN-LAC-DES-FEES", "Sortie express au Lac-des-Fées",
            "Date limite d'inscription très proche : sert à démontrer la fermeture automatique.",
            aujourdhui.plusDays(3).atTime(13, 0), 90,
            LocalDateTime.now(horloge).plusMinutes(3).truncatedTo(ChronoUnit.MINUTES), 10)
        randonnee("CCN-HURON", "Découverte du sentier Huron",
            "Sentier de difficulté intermédiaire au cœur de la boucle de la promenade.",
            aujourdhui.plusDays(10).atTime(10, 0), 180, aujourdhui.plusDays(9).atTime(18, 0), 15)
        randonnee("CCN-LUSK-CAVE-TRAIL", "Expédition à la caverne Lusk",
            "Longue journée vers la caverne de marbre; lampe frontale obligatoire.",
            aujourdhui.plusDays(12).atTime(8, 0), 420, aujourdhui.plusDays(11).atTime(12, 0), 8)

        val ids = parcourir.browseHikes(BrowseHikesDto()).associate { it.titre to it.hikeId }
        fun inscrireA(titre: String, vararg courriels: String) = courriels.forEach { c ->
            verifier("inscription de $c", inscrire.signUpForHike(SignUpForHikeDto(ids.getValue(titre), c)))
        }
        inscrireA("Lever de soleil au belvédère Champlain", "alex.roy@cairn.ca", "jade.nguyen@cairn.ca")
        inscrireA("Boucle exigeante du sentier Des Loups", "alex.roy@cairn.ca", "jade.nguyen@cairn.ca", "samuel.cote@cairn.ca")
        inscrireA("Sortie express au Lac-des-Fées", "noah.gagnon@cairn.ca", "samuel.cote@cairn.ca")
        inscrireA("Découverte du sentier Huron", "jade.nguyen@cairn.ca")
        log.info("Données de démonstration chargées : {} randonnées", ids.size)
    }

    private fun randonneur(code: String, courriel: String, motDePasse: String, nom: String, niveau: String) =
        verifier("adhésion de $courriel", enregistrer.registerHiker(RegisterHikerDto(code, courriel, motDePasse, nom,
            "613-555-01%02d".format(courriel.length), "${courriel.length * 7} rue Principale, Chelsea (QC)",
            LocalDate.of(1990, 5, 12), "Contact de $nom", "819-555-0199", niveau, true)))

    private fun randonnee(sentier: String, titre: String, description: String, debut: LocalDateTime, duree: Int,
                          limite: LocalDateTime, capacite: Int) =
        verifier("randonnée $titre", creer.createHike(CreateHikeDto(ORGANISATRICE, sentier, titre, description,
            debut.truncatedTo(ChronoUnit.MINUTES), duree, limite, capacite)))

    private fun verifier(etape: String, ok: Boolean) {
        if (!ok) log.warn("Données de démonstration : étape refusée ({}) : {}", etape, MotifRefus.consommer())
    }

    companion object {
        const val ADMIN = "admin@cairn.ca"
        const val ORGANISATRICE = "marie.tremblay@cairn.ca"
    }
}
