package seg3102.carhms.infrastructure.persistance.depots

import org.springframework.data.jpa.repository.JpaRepository
import seg3102.carhms.infrastructure.persistance.entites.*

/** Dépôts Spring Data : utilisés uniquement par les adaptateurs qui implémentent les dépôts du domaine. */
interface SentierJpaRepository : JpaRepository<SentierJpa, String> {
    fun findByNomContainingIgnoreCase(nom: String): List<SentierJpa>
}

interface RandonneurJpaRepository : JpaRepository<RandonneurJpa, String> {
    fun findByCourrielIgnoreCase(courriel: String): RandonneurJpa?
    fun existsByCourrielIgnoreCase(courriel: String): Boolean
}

interface CodeInvitationJpaRepository : JpaRepository<CodeInvitationJpa, String>

interface UtilisateurJpaRepository : JpaRepository<UtilisateurJpa, String> {
    fun findByCourrielIgnoreCase(courriel: String): UtilisateurJpa?
    fun existsByCourrielIgnoreCase(courriel: String): Boolean
}

interface RandonneeJpaRepository : JpaRepository<RandonneeJpa, String> {
    fun findByStatutIn(statuts: Collection<String>): List<RandonneeJpa>
    fun findBySentierId(sentierId: String): List<RandonneeJpa>
    fun findByOrganisateurId(organisateurId: String): List<RandonneeJpa>
}

interface InscriptionJpaRepository : JpaRepository<InscriptionJpa, String> {
    fun findByRandonneeIdOrderByHorodatageAscIdAsc(randonneeId: String): List<InscriptionJpa>
    fun findByRandonneurId(randonneurId: String): List<InscriptionJpa>
}

interface NotificationJpaRepository : JpaRepository<NotificationJpa, String>

interface EvenementJournalJpaRepository : JpaRepository<EvenementJournalJpa, Long>
