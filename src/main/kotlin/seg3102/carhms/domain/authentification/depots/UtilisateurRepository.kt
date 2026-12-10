package seg3102.carhms.domain.authentification.depots

import seg3102.carhms.domain.authentification.entites.Utilisateur

interface UtilisateurRepository {
    fun findByCourriel(courriel: String): Utilisateur?
    fun existsByCourriel(courriel: String): Boolean
    fun save(utilisateur: Utilisateur)
}
