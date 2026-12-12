package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.usecases.MotifRefus
import seg3102.carhms.application.dtos.queries.CancelSignUpDto
import seg3102.carhms.application.usecases.AnnulerInscription
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.communications.objetsvaleurs.ContenuMessage
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacade
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.time.LocalDateTime

class AnnulerInscriptionImpl(
    private val randonneurs: RandonneursFacade,
    private val randonnees: RandonneesFacade,
    private val inscriptions: InscriptionsFacade,
    private val sentiers: SentiersFacade,
    private val notificateur: Notificateur,
    private val horloge: Clock
) : AnnulerInscription {

    override fun cancelSignUp(req: CancelSignUpDto): Boolean {
        val maintenant = LocalDateTime.now(horloge)
        val (resultat, randonnee) = try {
            val randonneur = randonneurs.trouverParCourriel(req.email)
            val inscription = inscriptions.trouver(req.insId)
            exiger(randonneur != null && inscription != null) { "Randonneur ou inscription introuvable" }
            val randonnee = randonnees.verifierOuverteAuxInscriptions(inscription!!.randonneeId, maintenant)
            val res = inscriptions.annulerInscription(req.insId, randonneur!!.id, maintenant)
            if (res.placeLiberee && res.randonneurPromuId == null && randonnee.statut == StatutRandonnee.COMPLETE) {
                randonnees.rouvrir(randonnee.id, req.email, maintenant)
            }
            res to randonnee
        } catch (e: ExceptionDomaine) {
            MotifRefus.consigner(e)
            return false
        }
        resultat.randonneurPromuId?.let { promuId ->
            randonneurs.trouverParId(promuId)?.let { promu ->
                val sentier = sentiers.trouverSentier(randonnee.sentierId)
                notificateur.notifier(
                    promu.courriel.valeur, TypeNotification.PROMOTION,
                    ContenuMessage(randonnee.titre, randonnee.debut, sentier?.nom ?: randonnee.sentierId), maintenant
                )
            }
        }
        return true
    }
}
