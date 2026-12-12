package seg3102.carhms.domain.randonneurs.facade

import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.randonneurs.entites.Randonneur
import seg3102.carhms.domain.randonneurs.objetsvaleurs.CertificationChef
import seg3102.carhms.domain.randonneurs.objetsvaleurs.StatutAdhesion
import java.time.LocalDate
import java.time.LocalDateTime

/** Informations d'enregistrement transmises par la couche application (indépendantes des DTO). */
data class DemandeEnregistrement(
    val codeInvitation: String, val courriel: String, val nom: String, val telephone: String,
    val adresse: String, val dateNaissance: LocalDate, val contactUrgenceNom: String,
    val contactUrgenceTelephone: String, val niveau: NiveauHabilete, val accordDecharge: Boolean,
    val tuteurLegal: String?
)

interface RandonneursFacade {
    fun enregistrerRandonneur(demande: DemandeEnregistrement, maintenant: LocalDateTime): String
    fun trouverParCourriel(courriel: String): Randonneur?
    fun trouverParId(randonneurId: String): Randonneur?
    /** Retourne le randonneur s'il existe et que son adhésion est active. */
    fun verifierAdhesionActive(courriel: String): Randonneur
    /** Retourne l'id du randonneur s'il est organisateur certifié pour cette difficulté à cette date. */
    fun verifierPeutDiriger(courriel: String, difficulte: Difficulte, date: LocalDate): String
    fun mettreAJourProfil(courriel: String, nom: String?, telephone: String?, adresse: String?, niveau: NiveauHabilete?, maintenant: LocalDateTime)
    fun changerStatutAdhesion(courriel: String, statut: StatutAdhesion, acteur: String, maintenant: LocalDateTime)
    fun certifierOrganisateur(courriel: String, certification: CertificationChef, acteur: String, maintenant: LocalDateTime)
    fun tous(): List<Randonneur>
}
