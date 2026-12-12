package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.usecases.MotifRefus
import seg3102.carhms.application.dtos.queries.RegisterHikerDto
import seg3102.carhms.application.usecases.EnregistrerRandonneur
import seg3102.carhms.domain.authentification.facade.AuthentificationFacade
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.randonneurs.facade.DemandeEnregistrement
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import java.time.Clock
import java.time.LocalDateTime

class EnregistrerRandonneurImpl(
    private val randonneurs: RandonneursFacade,
    private val authentification: AuthentificationFacade,
    private val horloge: Clock
) : EnregistrerRandonneur {

    override fun registerHiker(req: RegisterHikerDto): Boolean = try {
        val maintenant = LocalDateTime.now(horloge)
        exiger(!authentification.compteExiste(req.email)) { "Un compte existe déjà pour ${req.email}" }
        exiger(req.motDePasse.length >= 8) { "Le mot de passe doit contenir au moins 8 caractères" }
        val niveau = enumOuNull<NiveauHabilete>(req.niv) ?: throw seg3102.carhms.domain.commun.ViolationRegleMetier("Niveau inconnu")
        randonneurs.enregistrerRandonneur(
            DemandeEnregistrement(
                req.code, req.email, req.nom, req.tel, req.adr, req.nais, req.urgNom, req.urgTel,
                niveau, req.accord, req.tuteur
            ), maintenant
        )
        authentification.creerCompte(req.email, req.motDePasse, Role.RANDONNEUR, maintenant)
        true
    } catch (e: ExceptionDomaine) {
        MotifRefus.consigner(e)
        false
    }
}

