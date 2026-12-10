package seg3102.carhms.domain.randonneurs.entites

import seg3102.carhms.domain.commun.RacineAgregat
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.randonneurs.evenements.CodeInvitationUtilise
import java.time.LocalDateTime

/** Racine de l'agrégat CodeInvitation : code remis par les administrateurs à un nouveau membre (processus externe). */
class CodeInvitation(val code: String, utilisePar: String? = null) : RacineAgregat() {
    var utilisePar: String? = utilisePar; private set
    val estUtilise get() = utilisePar != null

    fun utiliser(randonneurId: String, maintenant: LocalDateTime) {
        exiger(!estUtilise) { "Le code d'invitation $code a déjà été utilisé" }
        utilisePar = randonneurId
        enregistrer(CodeInvitationUtilise(code, randonneurId, maintenant))
    }
}
