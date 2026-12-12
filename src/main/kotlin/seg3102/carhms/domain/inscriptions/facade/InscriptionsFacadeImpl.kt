package seg3102.carhms.domain.inscriptions.facade

import seg3102.carhms.domain.commun.*
import seg3102.carhms.domain.inscriptions.depots.InscriptionRepository
import seg3102.carhms.domain.inscriptions.entites.Inscription
import seg3102.carhms.domain.inscriptions.fabriques.InscriptionFactory
import seg3102.carhms.domain.inscriptions.objetsvaleurs.ResultatAnnulation
import seg3102.carhms.domain.inscriptions.objetsvaleurs.ResultatInscription
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import seg3102.carhms.domain.inscriptions.services.GestionnaireListeAttente
import seg3102.carhms.domain.inscriptions.services.PolitiqueNiveau
import java.time.LocalDateTime

class InscriptionsFacadeImpl(
    private val inscriptionRepository: InscriptionRepository,
    private val inscriptionFactory: InscriptionFactory,
    private val emetteur: EmetteurEvenements,
    private val politiqueNiveau: PolitiqueNiveau = PolitiqueNiveau(),
    private val listeAttente: GestionnaireListeAttente = GestionnaireListeAttente()
) : InscriptionsFacade {

    override fun inscrire(
        randonneeId: String, randonneurId: String, niveau: NiveauHabilete, difficulte: Difficulte,
        capacite: Int, maintenant: LocalDateTime
    ): ResultatInscription {
        exiger(politiqueNiveau.estAdmissible(niveau, difficulte)) {
            "Niveau $niveau insuffisant pour une randonnée $difficulte"
        }
        val existantes = inscriptionRepository.findByRandonnee(randonneeId)
        exiger(existantes.none { it.randonneurId == randonneurId && it.estActive }) {
            "Le randonneur est déjà inscrit à cette randonnée"
        }
        val statut = listeAttente.statutPourNouvelle(existantes, capacite)
        val position = if (statut == StatutInscription.EN_ATTENTE) listeAttente.listeAttente(existantes).size + 1 else null
        val inscription = inscriptionFactory.creerInscription(randonneeId, randonneurId, statut, position, maintenant)
        enregistrer(inscription)
        val complete = statut == StatutInscription.CONFIRMEE &&
            listeAttente.confirmees(existantes).size + 1 == capacite
        return ResultatInscription(inscription.id, statut, position, complete)
    }

    override fun trouver(inscriptionId: String) = inscriptionRepository.findById(inscriptionId)

    override fun annulerInscription(inscriptionId: String, randonneurId: String, maintenant: LocalDateTime): ResultatAnnulation {
        val inscription = inscriptionRepository.findById(inscriptionId)
            ?: throw ElementIntrouvable("Inscription $inscriptionId introuvable")
        exiger(inscription.randonneurId == randonneurId) { "L'inscription $inscriptionId n'appartient pas à ce randonneur" }
        val etaitConfirmee = inscription.statut == StatutInscription.CONFIRMEE
        inscription.annuler(maintenant)
        enregistrer(inscription)

        var promu: Inscription? = null
        if (etaitConfirmee) {
            promu = listeAttente.premierEnAttente(inscriptionRepository.findByRandonnee(inscription.randonneeId))
            promu?.let {
                it.promouvoir(maintenant)
                enregistrer(it)
            }
        }
        return ResultatAnnulation(inscription.randonneeId, etaitConfirmee, promu?.randonneurId)
    }

    override fun annulerToutes(randonneeId: String, maintenant: LocalDateTime): List<String> =
        inscriptionRepository.findByRandonnee(randonneeId).filter { it.estActive }.map {
            it.annuler(maintenant)
            enregistrer(it)
            it.randonneurId
        }

    override fun randonneursConfirmes(randonneeId: String) =
        listeAttente.confirmees(inscriptionRepository.findByRandonnee(randonneeId)).map { it.randonneurId }

    override fun nombreConfirmees(randonneeId: String) =
        listeAttente.confirmees(inscriptionRepository.findByRandonnee(randonneeId)).size

    override fun inscriptionsDuRandonneur(randonneurId: String) =
        inscriptionRepository.findByRandonneur(randonneurId).sortedByDescending { it.horodatage }

    override fun inscriptionsActives(randonneeId: String) =
        inscriptionRepository.findByRandonnee(randonneeId).filter { it.estActive }

    override fun positionAttente(inscription: Inscription): Int? =
        if (inscription.statut != StatutInscription.EN_ATTENTE) null
        else GestionnaireListeAttente().listeAttente(inscriptionRepository.findByRandonnee(inscription.randonneeId))
            .indexOfFirst { it.id == inscription.id }.takeIf { it >= 0 }?.plus(1)

    private fun enregistrer(i: Inscription) {
        inscriptionRepository.save(i)
        i.retirerEvenements().forEach(emetteur::emettre)
    }
}
