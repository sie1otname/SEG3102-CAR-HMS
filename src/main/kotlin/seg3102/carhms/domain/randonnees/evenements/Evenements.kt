package seg3102.carhms.domain.randonnees.evenements

import seg3102.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime

data class RandonneeCreee(val randonneeId: String, val sentierId: String, val organisateurId: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class RandonneeDevenueComplete(val randonneeId: String, val acteur: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class RandonneeRouverte(val randonneeId: String, val acteur: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class RandonneeFermee(val randonneeId: String, val acteur: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class RandonneeAnnulee(val randonneeId: String, val motif: String, val acteur: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class RandonneeTerminee(val randonneeId: String, override val survenuLe: LocalDateTime) : EvenementDomaine
