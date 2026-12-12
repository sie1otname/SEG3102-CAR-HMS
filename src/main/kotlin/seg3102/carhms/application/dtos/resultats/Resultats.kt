package seg3102.carhms.application.dtos.resultats

import java.time.LocalDate
import java.time.LocalDateTime

/** Résultats des requêtes du livrable 3 : données à plat, sans objet du domaine (la couche web ne voit pas le domaine). */

data class IdentityDto(
    val email: String,
    val passwordHash: String,
    val roles: Set<String>,
    val hikerId: String?,
    val name: String?,
    val organizer: Boolean
)

data class TrailDto(
    val id: String,
    val nom: String,
    val difficulte: String,
    val saison: String,
    val secteur: String,
    val type: String,
    val surface: String,
    val stationnement: Boolean,
    val randonneePermise: Boolean,
    val departLatitude: Double,
    val departLongitude: Double
)

data class StatusChangeDto(val statut: String, val survenuLe: LocalDateTime, val acteur: String)

data class ParticipantDto(
    val nom: String,
    val niveau: String,
    val statut: String,
    val positionAttente: Int?,
    val contactUrgence: String?
)

data class MyRegistrationDto(
    val inscriptionId: String,
    val hikeId: String,
    val titre: String,
    val debut: LocalDateTime,
    val sentier: String,
    val statut: String,
    val positionAttente: Int?,
    val statutRandonnee: String,
    val annulable: Boolean
)

data class HikeDetailsDto(
    val hikeId: String,
    val titre: String,
    val description: String,
    val sentier: TrailDto?,
    val difficulte: String,
    val debut: LocalDateTime,
    val dureeMinutes: Long,
    val dateLimite: LocalDateTime,
    val capacite: Int,
    val placesRestantes: Int,
    val enAttente: Int,
    val statut: String,
    val motifAnnulation: String?,
    val organisateur: String,
    val historique: List<StatusChangeDto>,
    val compatibleAvecMonNiveau: Boolean?,
    val inscriptionsOuvertes: Boolean,
    val monInscription: MyRegistrationDto?,
    val peutGerer: Boolean,
    val participants: List<ParticipantDto>?,
    /** Bonus : point de rencontre (point de départ du sentier si l'organisateur n'en a pas choisi). */
    val rencontreLatitude: Double?,
    val rencontreLongitude: Double?
)

data class ManagedHikeDto(
    val hikeId: String,
    val titre: String,
    val sentier: String,
    val debut: LocalDateTime,
    val dateLimite: LocalDateTime,
    val statut: String,
    val capacite: Int,
    val confirmees: Int,
    val enAttente: Int,
    val organisateur: String
)

data class HikerProfileDto(
    val id: String,
    val email: String,
    val nom: String,
    val telephone: String,
    val adresse: String,
    val dateNaissance: LocalDate,
    val contactUrgenceNom: String,
    val contactUrgenceTelephone: String,
    val niveau: String,
    val statutAdhesion: String,
    val certificationNumero: String?,
    val certificationDebut: LocalDate?,
    val certificationFin: LocalDate?,
    val niveauOrganisateur: String?
)

data class TrailUsageDto(
    val sentierId: String,
    val sentier: String,
    val nombreRandonnees: Int,
    val nombreParticipants: Int,
    val nombreAnnulees: Int
)

/** Bonus : tracé d'un sentier publié par la CCN (lignes de points [longitude, latitude]). */
data class TrailTraceDto(val sentierId: String, val lignes: List<List<List<Double>>>)

data class TrailReportDto(val debut: LocalDate, val fin: LocalDate, val lignes: List<TrailUsageDto>)
