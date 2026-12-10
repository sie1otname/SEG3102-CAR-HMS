package seg3102.carhms.domain.authentification.evenements

import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.commun.EvenementDomaine
import java.time.LocalDateTime

data class CompteUtilisateurCree(val utilisateurId: String, val courriel: String, val roles: Set<Role>, override val survenuLe: LocalDateTime) : EvenementDomaine
