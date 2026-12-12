package seg3102.carhms.infrastructure.persistance.entites

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

/*
 * Modèle de persistance (tables) : distinct du modèle du domaine pour que le domaine reste indépendant de JPA.
 * Chaque agrégat du domaine correspond à une table; les objets-valeurs sont aplatis en colonnes;
 * les références entre agrégats restent des identifiants (aucune clé étrangère navigable).
 */

@Entity
@Table(name = "sentier")
class SentierJpa(
    @Id var id: String = "",
    var nom: String = "",
    var numeros: String = "",
    @Column(length = 500) var type: String = "",
    var surface: String = "",
    var difficulte: String = "",
    var saison: String = "",
    var secteur: String = "",
    var zone: String = "",
    var stationnement: Boolean = false,
    var randonneePermise: Boolean = false,
    var departLatitude: Double = 0.0,
    var departLongitude: Double = 0.0,
    /** Tracé GeoJSON (coordonnées d'un MultiLineString) répliqué de la CCN. */
    @Column(length = 400_000) var trace: String = "[]"
)

@Entity
@Table(name = "randonneur", indexes = [Index(columnList = "courriel", unique = true)])
class RandonneurJpa(
    @Id var id: String = "",
    var courriel: String = "",
    var nom: String = "",
    var telephone: String = "",
    var adresse: String = "",
    var dateNaissance: LocalDate = LocalDate.MIN,
    var contactUrgenceNom: String = "",
    var contactUrgenceTelephone: String = "",
    var niveau: String = "",
    var adhesionStatut: String = "",
    var adhesionDepuis: LocalDate = LocalDate.MIN,
    var dechargeAccepteeLe: LocalDate = LocalDate.MIN,
    var tuteurLegal: String? = null,
    var certificationNumero: String? = null,
    var certificationDelivreeLe: LocalDate? = null,
    var certificationExpireLe: LocalDate? = null,
    var certificationNiveau: String? = null
)

@Entity
@Table(name = "code_invitation")
class CodeInvitationJpa(
    @Id var code: String = "",
    var utilisePar: String? = null
)

@Entity
@Table(name = "utilisateur", indexes = [Index(columnList = "courriel", unique = true)])
class UtilisateurJpa(
    @Id var id: String = "",
    var courriel: String = "",
    var motDePasseHache: String = "",
    /** Rôles séparés par des virgules (RANDONNEUR, ADMINISTRATEUR). */
    var roles: String = ""
)

@Embeddable
class ChangementStatutJpa(
    var statut: String = "",
    var survenuLe: LocalDateTime = LocalDateTime.MIN,
    var acteur: String = ""
)

@Entity
@Table(name = "randonnee", indexes = [Index(columnList = "statut"), Index(columnList = "sentierId"), Index(columnList = "organisateurId")])
class RandonneeJpa(
    @Id var id: String = "",
    var titre: String = "",
    @Column(length = 4000) var description: String = "",
    var sentierId: String = "",
    var organisateurId: String = "",
    var debut: LocalDateTime = LocalDateTime.MIN,
    var dureeMinutes: Long = 0,
    var dateLimite: LocalDateTime = LocalDateTime.MIN,
    var capacite: Int = 0,
    var difficulte: String = "",
    var statut: String = "",
    @Column(length = 1000) var motifAnnulation: String? = null,
    var rencontreLatitude: Double? = null,
    var rencontreLongitude: Double? = null,
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "randonnee_historique", joinColumns = [JoinColumn(name = "randonnee_id")])
    @OrderColumn(name = "rang")
    var historique: MutableList<ChangementStatutJpa> = mutableListOf()
)

@Entity
@Table(name = "inscription", indexes = [Index(columnList = "randonneeId"), Index(columnList = "randonneurId")])
class InscriptionJpa(
    @Id var id: String = "",
    var randonneeId: String = "",
    var randonneurId: String = "",
    var horodatage: LocalDateTime = LocalDateTime.MIN,
    var statut: String = ""
)

@Entity
@Table(name = "notification")
class NotificationJpa(
    @Id var id: String = "",
    var destinataire: String = "",
    var type: String = "",
    @Column(length = 500) var sujet: String = "",
    @Column(length = 8000) var corps: String = "",
    var creeLe: LocalDateTime = LocalDateTime.MIN,
    var statut: String = ""
)

/** Journal des événements de domaine émis (traçabilité : qui a effectué chaque étape et quand). */
@Entity
@Table(name = "journal_evenement", indexes = [Index(columnList = "survenuLe")])
class EvenementJournalJpa(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null,
    var type: String = "",
    var survenuLe: LocalDateTime = LocalDateTime.MIN,
    @Column(length = 4000) var contenu: String = ""
)
