package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.usecases.MotifRefus
import seg3102.carhms.application.dtos.queries.SignUpForHikeDto
import seg3102.carhms.application.usecases.InscrireRandonnee
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.communications.objetsvaleurs.ContenuMessage
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacade
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.time.LocalDateTime

class InscrireRandonneeImpl(
    private val randonneurs: RandonneursFacade,
    private val randonnees: RandonneesFacade,
    private val inscriptions: InscriptionsFacade,
    private val sentiers: SentiersFacade,
    private val notificateur: Notificateur,
    private val horloge: Clock
) : InscrireRandonnee {

    override fun signUpForHike(req: SignUpForHikeDto): Boolean {
        val maintenant = LocalDateTime.now(horloge)
        val resultat = try {
            val randonneur = randonneurs.verifierAdhesionActive(req.email)
            val randonnee = randonnees.verifierOuverteAuxInscriptions(req.hikeId, maintenant)
            val res = inscriptions.inscrire(
                randonnee.id, randonneur.id, randonneur.niveau, randonnee.difficulte, randonnee.capacite, maintenant
            )
            if (res.randonneeComplete) randonnees.marquerComplete(randonnee.id, req.email, maintenant)
            res to randonnee
        } catch (e: ExceptionDomaine) {
            MotifRefus.consigner(e)
            return false
        }
        val (res, randonnee) = resultat
        val sentier = sentiers.trouverSentier(randonnee.sentierId)
        val contenu = ContenuMessage(randonnee.titre, randonnee.debut, sentier?.nom ?: randonnee.sentierId, positionAttente = res.positionAttente)
        val type = if (res.statut == StatutInscription.CONFIRMEE) TypeNotification.CONFIRMATION_INSCRIPTION else TypeNotification.MISE_EN_ATTENTE
        notificateur.notifier(req.email, type, contenu, maintenant)
        return true
    }
}
