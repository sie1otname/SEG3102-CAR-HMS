package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.usecases.MotifRefus
import seg3102.carhms.application.dtos.queries.UpdateHikerDto
import seg3102.carhms.application.usecases.MettreAJourRandonneur
import seg3102.carhms.domain.authentification.facade.AuthentificationFacade
import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.commun.ViolationRegleMetier
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.randonneurs.objetsvaleurs.CertificationChef
import seg3102.carhms.domain.randonneurs.objetsvaleurs.StatutAdhesion
import java.time.Clock
import java.time.LocalDateTime

class MettreAJourRandonneurImpl(
    private val randonneurs: RandonneursFacade,
    private val authentification: AuthentificationFacade,
    private val horloge: Clock
) : MettreAJourRandonneur {

    override fun updateHiker(req: UpdateHikerDto): Boolean = try {
        val maintenant = LocalDateTime.now(horloge)
        val profil = listOf(req.nom, req.tel, req.adr, req.niv).any { it != null }
        val certification = listOf(req.certNum, req.certDeb, req.certFin, req.nivOrg).any { it != null }
        val admin = req.statut != null || certification
        exiger(profil || admin) { "Aucune information à mettre à jour" }
        exiger(randonneurs.trouverParCourriel(req.email) != null) { "Randonneur ${req.email} introuvable" }
        exiger(!profil || req.acteur == req.email) { "Seul le randonneur peut modifier ses informations personnelles" }
        exiger(!admin || authentification.estAdministrateur(req.acteur)) { "Privilèges d'administrateur requis" }

        // Validation complète avant toute modification (la commande est tout ou rien).
        val niveau = req.niv?.let { enumOuNull<NiveauHabilete>(it) ?: throw ViolationRegleMetier("Niveau inconnu") }
        val statut = req.statut?.let { enumOuNull<StatutAdhesion>(it) ?: throw ViolationRegleMetier("Statut inconnu") }
        val cert = if (certification) CertificationChef(
            req.certNum ?: throw ViolationRegleMetier("Numéro de certificat manquant"),
            req.certDeb ?: throw ViolationRegleMetier("Date de délivrance manquante"),
            req.certFin ?: throw ViolationRegleMetier("Date d'expiration manquante"),
            enumOuNull<Difficulte>(req.nivOrg) ?: throw ViolationRegleMetier("Niveau d'organisateur inconnu")
        ) else null

        if (profil) randonneurs.mettreAJourProfil(req.email, req.nom, req.tel, req.adr, niveau, maintenant)
        statut?.let { randonneurs.changerStatutAdhesion(req.email, it, req.acteur, maintenant) }
        cert?.let { randonneurs.certifierOrganisateur(req.email, it, req.acteur, maintenant) }
        true
    } catch (e: ExceptionDomaine) {
        MotifRefus.consigner(e)
        false
    }
}
