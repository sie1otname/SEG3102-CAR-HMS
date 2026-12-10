package seg3102.carhms.domain.authentification.fabriques

import seg3102.carhms.domain.authentification.entites.Utilisateur
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import java.time.LocalDateTime

/** La fabrique attribue l'identifiant et hache le mot de passe (algorithme choisi au livrable 3). */
interface UtilisateurFactory {
    fun creerUtilisateur(courriel: String, motDePasse: String, roles: Set<Role>, maintenant: LocalDateTime): Utilisateur
}
