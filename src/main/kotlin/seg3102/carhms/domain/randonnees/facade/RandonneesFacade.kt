package seg3102.carhms.domain.randonnees.facade

import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.randonnees.entites.Randonnee
import seg3102.carhms.domain.randonnees.objetsvaleurs.CritereRecherche
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

interface RandonneesFacade {
    fun creerRandonnee(
        titre: String, description: String, sentierId: String, organisateurId: String, creePar: String,
        debut: LocalDateTime, duree: Duration, dateLimite: LocalDateTime, capacite: Int,
        difficulte: Difficulte, maintenant: LocalDateTime
    ): String
    fun trouver(randonneeId: String): Randonnee?
    /** Retourne la randonnée si elle accepte encore des inscriptions et des annulations d'inscription. */
    fun verifierOuverteAuxInscriptions(randonneeId: String, maintenant: LocalDateTime): Randonnee
    fun marquerComplete(randonneeId: String, acteur: String, maintenant: LocalDateTime)
    fun rouvrir(randonneeId: String, acteur: String, maintenant: LocalDateTime)
    fun fermer(randonneeId: String, maintenant: LocalDateTime)
    fun annuler(randonneeId: String, motif: String, acteur: String, maintenant: LocalDateTime)
    /** Retourne la randonnée si elle a lieu le lendemain et n'est pas annulée. */
    fun obtenirPourRappel(randonneeId: String, aujourdhui: LocalDate): Randonnee
    fun rechercherOuvertes(critere: CritereRecherche, maintenant: LocalDateTime): List<Randonnee>
}
