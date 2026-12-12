package seg3102.carhms.domain.authentification.facade

import seg3102.carhms.domain.authentification.depots.UtilisateurRepository
import seg3102.carhms.domain.authentification.fabriques.UtilisateurFactory
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.commun.EmetteurEvenements
import seg3102.carhms.domain.commun.exiger
import java.time.LocalDateTime

class AuthentificationFacadeImpl(
    private val utilisateurRepository: UtilisateurRepository,
    private val utilisateurFactory: UtilisateurFactory,
    private val emetteur: EmetteurEvenements
) : AuthentificationFacade {

    override fun compteExiste(courriel: String) = utilisateurRepository.existsByCourriel(courriel)

    override fun creerCompte(courriel: String, motDePasse: String, role: Role, maintenant: LocalDateTime): String {
        exiger(!utilisateurRepository.existsByCourriel(courriel)) { "Un compte existe déjà pour $courriel" }
        exiger(motDePasse.length >= 8) { "Le mot de passe doit contenir au moins 8 caractères" }
        val utilisateur = utilisateurFactory.creerUtilisateur(courriel, motDePasse, setOf(role), maintenant)
        utilisateurRepository.save(utilisateur)
        utilisateur.retirerEvenements().forEach(emetteur::emettre)
        return utilisateur.id
    }

    override fun estAdministrateur(courriel: String) =
        utilisateurRepository.findByCourriel(courriel)?.aLeRole(Role.ADMINISTRATEUR) ?: false

    override fun trouverCompte(courriel: String) = utilisateurRepository.findByCourriel(courriel)
}
