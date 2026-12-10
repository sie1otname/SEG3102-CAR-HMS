package seg3102.carhms.domain.randonneurs.evenements

import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.EvenementDomaine
import seg3102.carhms.domain.randonneurs.objetsvaleurs.StatutAdhesion
import java.time.LocalDateTime

data class RandonneurEnregistre(val randonneurId: String, val courriel: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class CodeInvitationUtilise(val code: String, val randonneurId: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class ProfilRandonneurModifie(val randonneurId: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class StatutAdhesionModifie(val randonneurId: String, val statut: StatutAdhesion, val acteur: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class OrganisateurCertifie(val randonneurId: String, val numeroCertificat: String, val niveauOrganisateur: Difficulte, val acteur: String, override val survenuLe: LocalDateTime) : EvenementDomaine
