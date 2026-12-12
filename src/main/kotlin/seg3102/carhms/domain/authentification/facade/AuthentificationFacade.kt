package seg3102.carhms.domain.authentification.facade

import seg3102.carhms.domain.authentification.entites.Utilisateur
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import java.time.LocalDateTime

interface AuthentificationFacade {
    fun compteExiste(courriel: String): Boolean
    fun creerCompte(courriel: String, motDePasse: String, role: Role, maintenant: LocalDateTime): String
    fun estAdministrateur(courriel: String): Boolean
    /** Compte de connexion (identifiants hachés et rôles), utilisé par l'adaptateur de sécurité. */
    fun trouverCompte(courriel: String): Utilisateur?
}
