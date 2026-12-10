package seg3102.carhms.domain.authentification.entites

import seg3102.carhms.domain.authentification.evenements.CompteUtilisateurCree
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.commun.RacineAgregat
import seg3102.carhms.domain.commun.exiger
import java.time.LocalDateTime

/** Racine de l'agrégat Utilisateur : identifiants de connexion et rôles (mot de passe toujours haché). */
class Utilisateur(
    val id: String,
    val courriel: String,
    val motDePasseHache: String,
    val roles: Set<Role>
) : RacineAgregat() {
    init {
        exiger(roles.isNotEmpty()) { "Un utilisateur doit avoir au moins un rôle" }
    }

    fun aLeRole(role: Role) = role in roles

    companion object {
        fun creer(id: String, courriel: String, motDePasseHache: String, roles: Set<Role>, maintenant: LocalDateTime): Utilisateur {
            val u = Utilisateur(id, courriel, motDePasseHache, roles)
            u.enregistrer(CompteUtilisateurCree(id, courriel, roles, maintenant))
            return u
        }
    }
}
