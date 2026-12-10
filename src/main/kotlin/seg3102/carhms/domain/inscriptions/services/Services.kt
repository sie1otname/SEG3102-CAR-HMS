package seg3102.carhms.domain.inscriptions.services

import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.inscriptions.entites.Inscription
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription

/** Service de domaine : un randonneur peut s'inscrire à une difficulté de son niveau ou d'un niveau au-dessus. */
class PolitiqueNiveau {
    fun estAdmissible(niveau: NiveauHabilete, difficulte: Difficulte) = difficulte.rang <= niveau.rang + 1
}

/** Service de domaine : places confirmées et liste d'attente FIFO (ordre des inscriptions, stable en cas d'égalité). */
class GestionnaireListeAttente {
    fun confirmees(inscriptions: List<Inscription>) = inscriptions.filter { it.statut == StatutInscription.CONFIRMEE }

    fun listeAttente(inscriptions: List<Inscription>) =
        inscriptions.filter { it.statut == StatutInscription.EN_ATTENTE }.sortedBy { it.horodatage }

    fun statutPourNouvelle(inscriptions: List<Inscription>, capacite: Int) =
        if (confirmees(inscriptions).size < capacite) StatutInscription.CONFIRMEE else StatutInscription.EN_ATTENTE

    fun premierEnAttente(inscriptions: List<Inscription>) = listeAttente(inscriptions).firstOrNull()
}
