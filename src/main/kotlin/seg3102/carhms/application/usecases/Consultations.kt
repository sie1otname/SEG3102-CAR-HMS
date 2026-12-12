package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.HikeDetailsQuery
import seg3102.carhms.application.dtos.queries.HikerProfileQuery
import seg3102.carhms.application.dtos.queries.TrailReportQuery
import seg3102.carhms.application.dtos.resultats.*

/*
 * Interfaces d'application ajoutées au livrable 3. Les commandes du livrable 1 sont inchangées;
 * ces interfaces exposent les consultations dont l'interface utilisateur a besoin et le cas
 * Générer le rapport d'utilisation des sentiers. Les adaptateurs web n'appellent que ces interfaces.
 */

/** Identité de connexion (cas Se connecter, utilisé par l'adaptateur de sécurité). */
interface ConsulterIdentite {
    fun identity(email: String): IdentityDto?
}

interface ConsulterSentiers {
    fun listTrails(nom: String? = null): List<TrailDto>
}

interface ConsulterRandonnee {
    /** null si la randonnée n'existe pas ou n'est pas visible pour cet utilisateur. */
    fun hikeDetails(req: HikeDetailsQuery): HikeDetailsDto?
}

interface ConsulterMesInscriptions {
    fun myRegistrations(email: String): List<MyRegistrationDto>
}

/** Randonnées gérées : celles de l'organisateur, ou toutes pour un administrateur. */
interface ConsulterRandonneesGerees {
    fun managedHikes(email: String): List<ManagedHikeDto>
}

interface ConsulterRandonneurs {
    /** Profil d'un randonneur : visible par lui-même ou par un administrateur (confidentialité). */
    fun hikerProfile(req: HikerProfileQuery): HikerProfileDto?
    /** Liste des randonneurs : administrateurs seulement. */
    fun listHikers(viewer: String): List<HikerProfileDto>
}

/** Cas Générer le rapport d'utilisation des sentiers (administrateur). */
interface GenererRapportUtilisation {
    fun trailUsageReport(req: TrailReportQuery): TrailReportDto?
}

/** Échéances utilisées par le planificateur de l'infrastructure (Fermer une randonnée, Envoyer un rappel). */
interface ConsulterEcheances {
    fun dueForClosing(): List<String>
    fun dueForReminder(): List<String>
}

/** Bonus du livrable 3 : tracé d'un sentier à afficher sur la carte. */
interface ConsulterTraceSentier {
    fun trailTrace(sentierId: String): TrailTraceDto?
}
