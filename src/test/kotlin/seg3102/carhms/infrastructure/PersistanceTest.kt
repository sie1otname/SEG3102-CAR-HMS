package seg3102.carhms.infrastructure

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.domain.authentification.depots.UtilisateurRepository
import seg3102.carhms.domain.authentification.fabriques.UtilisateurFactory
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.inscriptions.depots.InscriptionRepository
import seg3102.carhms.domain.inscriptions.fabriques.InscriptionFactory
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import seg3102.carhms.domain.randonnees.depots.RandonneeRepository
import seg3102.carhms.domain.randonnees.fabriques.RandonneeFactory
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee
import seg3102.carhms.domain.randonneurs.depots.RandonneurRepository
import seg3102.carhms.domain.randonneurs.fabriques.RandonneurFactory
import seg3102.carhms.domain.randonneurs.objetsvaleurs.*
import seg3102.carhms.domain.sentiers.depots.SentierRepository
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Vérifie que les adaptateurs JPA reconstituent fidèlement les agrégats du domaine (aller-retour en base H2). */
@SpringBootTest(properties = ["spring.datasource.url=jdbc:h2:mem:persistance;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE", "carhms.demo.actif=false", "carhms.planification.actif=false"])
@Transactional
class PersistanceTest {
    @Autowired lateinit var sentiers: SentierRepository
    @Autowired lateinit var randonnees: RandonneeRepository
    @Autowired lateinit var fabriqueRandonnees: RandonneeFactory
    @Autowired lateinit var randonneurs: RandonneurRepository
    @Autowired lateinit var fabriqueRandonneurs: RandonneurFactory
    @Autowired lateinit var inscriptions: InscriptionRepository
    @Autowired lateinit var fabriqueInscriptions: InscriptionFactory
    @Autowired lateinit var utilisateurs: UtilisateurRepository
    @Autowired lateinit var fabriqueUtilisateurs: UtilisateurFactory

    private val maintenant = LocalDateTime.of(2026, 12, 1, 10, 0)

    @Test
    fun `les sentiers de la CCN sont repliques au demarrage`() {
        val wolf = sentiers.findById("CCN-WOLF")!!
        assertEquals(wolf.id, sentiers.findByNomContenant("des loups").single().id)
        assertEquals(Difficulte.TRES_DIFFICILE, wolf.difficulte)
        assertTrue(wolf.randonneePermise)
        assertTrue(wolf.pointDepart.latitude in 45.0..46.0)
    }

    @Test
    fun `une randonnee et son historique sont conserves`() {
        val r = fabriqueRandonnees.creerRandonnee("Sortie", "desc", "CCN-WOLF", "RN-1", maintenant.plusDays(5),
            Duration.ofMinutes(150), maintenant.plusDays(4), 8, Difficulte.DIFFICILE, "org@cairn.ca", maintenant)
        r.marquerComplete("org@cairn.ca", maintenant.plusHours(1))
        randonnees.save(r)
        val relue = randonnees.findById(r.id)!!
        assertEquals(StatutRandonnee.COMPLETE, relue.statut)
        assertEquals(listOf(StatutRandonnee.OUVERTE, StatutRandonnee.COMPLETE), relue.historique.map { it.statut })
        assertEquals(Duration.ofMinutes(150), relue.duree)
        assertEquals(1, randonnees.findByStatutIn(setOf(StatutRandonnee.COMPLETE)).size)
    }

    @Test
    fun `un randonneur certifie et ses inscriptions sont conserves dans l'ordre`() {
        val rn = fabriqueRandonneurs.creerRandonneur(Courriel("Lea@Cairn.ca"), "Léa", "613-555-0101", Adresse("1 rue X"),
            LocalDate.of(2000, 1, 1), ContactUrgence("Paul", "613-555-0102"), NiveauHabilete.AVANCE,
            Decharge(LocalDate.of(2026, 1, 1)), maintenant)
        rn.certifierOrganisateur(CertificationChef("C-1", LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1), Difficulte.DIFFICILE), "admin", maintenant)
        randonneurs.save(rn)
        val relu = randonneurs.findByCourriel("lea@cairn.ca")!!
        assertEquals("C-1", relu.certification?.numero)
        assertTrue(relu.peutDiriger(Difficulte.DIFFICILE, LocalDate.of(2026, 6, 1)))

        val a = fabriqueInscriptions.creerInscription("RD-X", rn.id, StatutInscription.CONFIRMEE, null, maintenant)
        val b = fabriqueInscriptions.creerInscription("RD-X", "RN-2", StatutInscription.EN_ATTENTE, 1, maintenant.plusMinutes(1))
        inscriptions.save(b); inscriptions.save(a)
        assertEquals(listOf(a.id, b.id), inscriptions.findByRandonnee("RD-X").map { it.id })
    }

    @Test
    fun `les mots de passe sont haches`() {
        val u = fabriqueUtilisateurs.creerUtilisateur("Admin@Cairn.ca", "MotDePasse!", setOf(Role.ADMINISTRATEUR), maintenant)
        utilisateurs.save(u)
        val relu = utilisateurs.findByCourriel("admin@cairn.ca")!!
        assertNotEquals("MotDePasse!", relu.motDePasseHache)
        assertTrue(relu.motDePasseHache.startsWith("\$2"))
        assertTrue(relu.aLeRole(Role.ADMINISTRATEUR))
    }
}
