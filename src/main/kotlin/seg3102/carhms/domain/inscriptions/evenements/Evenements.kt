package seg3102.carhms.domain.inscriptions.evenements

import seg3102.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime

data class InscriptionConfirmee(val inscriptionId: String, val randonneeId: String, val randonneurId: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class InscriptionMiseEnAttente(val inscriptionId: String, val randonneeId: String, val randonneurId: String, val position: Int, override val survenuLe: LocalDateTime) : EvenementDomaine
data class InscriptionAnnulee(val inscriptionId: String, val randonneeId: String, val randonneurId: String, override val survenuLe: LocalDateTime) : EvenementDomaine
data class InscriptionPromue(val inscriptionId: String, val randonneeId: String, val randonneurId: String, override val survenuLe: LocalDateTime) : EvenementDomaine
