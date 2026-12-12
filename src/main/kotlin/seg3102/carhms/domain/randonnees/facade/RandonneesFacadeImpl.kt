package seg3102.carhms.domain.randonnees.facade

import seg3102.carhms.domain.commun.*
import seg3102.carhms.domain.randonnees.depots.RandonneeRepository
import seg3102.carhms.domain.randonnees.entites.Randonnee
import seg3102.carhms.domain.randonnees.fabriques.RandonneeFactory
import seg3102.carhms.domain.randonnees.objetsvaleurs.CritereRecherche
import seg3102.carhms.domain.randonnees.objetsvaleurs.PointRencontre
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee
import seg3102.carhms.domain.randonnees.services.PolitiquePlanification
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

class RandonneesFacadeImpl(
    private val randonneeRepository: RandonneeRepository,
    private val randonneeFactory: RandonneeFactory,
    private val emetteur: EmetteurEvenements,
    private val politique: PolitiquePlanification = PolitiquePlanification()
) : RandonneesFacade {

    override fun creerRandonnee(
        titre: String, description: String, sentierId: String, organisateurId: String, creePar: String,
        debut: LocalDateTime, duree: Duration, dateLimite: LocalDateTime, capacite: Int,
        difficulte: Difficulte, maintenant: LocalDateTime,
        pointRencontre: PointRencontre?, departSentier: PointRencontre?
    ): String {
        politique.verifier(debut, dateLimite, maintenant)
        val point = pointRencontre ?: departSentier
        if (point != null && departSentier != null) {
            exiger(point.distanceKm(departSentier) <= PointRencontre.DISTANCE_MAXIMALE_KM) {
                "Le point de rencontre doit être à moins de ${PointRencontre.DISTANCE_MAXIMALE_KM.toInt()} km du départ du sentier"
            }
        }
        val randonnee = randonneeFactory.creerRandonnee(
            titre, description, sentierId, organisateurId, debut, duree, dateLimite, capacite, difficulte, creePar, maintenant,
            point
        )
        enregistrer(randonnee)
        return randonnee.id
    }

    override fun trouver(randonneeId: String) = randonneeRepository.findById(randonneeId)

    override fun verifierOuverteAuxInscriptions(randonneeId: String, maintenant: LocalDateTime): Randonnee {
        val r = charger(randonneeId)
        exiger(r.accepteInscriptions(maintenant)) { "La randonnée $randonneeId n'accepte plus d'inscriptions (statut ${r.statut})" }
        return r
    }

    override fun marquerComplete(randonneeId: String, acteur: String, maintenant: LocalDateTime) =
        modifier(randonneeId) { it.marquerComplete(acteur, maintenant) }

    override fun rouvrir(randonneeId: String, acteur: String, maintenant: LocalDateTime) =
        modifier(randonneeId) { it.rouvrir(acteur, maintenant) }

    override fun fermer(randonneeId: String, maintenant: LocalDateTime) =
        modifier(randonneeId) { it.fermer(maintenant) }

    override fun annuler(randonneeId: String, motif: String, acteur: String, maintenant: LocalDateTime) =
        modifier(randonneeId) { it.annuler(motif, acteur, maintenant) }

    override fun obtenirPourRappel(randonneeId: String, aujourdhui: LocalDate): Randonnee {
        val r = charger(randonneeId)
        exiger(r.statut != StatutRandonnee.ANNULEE) { "La randonnée $randonneeId est annulée" }
        exiger(r.debut.toLocalDate() == aujourdhui.plusDays(1)) { "La randonnée $randonneeId n'a pas lieu demain" }
        return r
    }

    override fun rechercherOuvertes(critere: CritereRecherche, maintenant: LocalDateTime): List<Randonnee> =
        randonneeRepository.findByStatutIn(setOf(StatutRandonnee.OUVERTE, StatutRandonnee.COMPLETE))
            .asSequence()
            .filter { it.debut.isAfter(maintenant) }
            .filter { r -> critere.sentierIds?.let { r.sentierId in it } ?: true }
            .filter { r -> critere.date?.let { r.debut.toLocalDate() == it } ?: true }
            .filter { r -> critere.difficulte?.let { r.difficulte == it } ?: true }
            .sortedBy { it.debut }
            .toList()

    private fun modifier(randonneeId: String, action: (Randonnee) -> Unit) {
        val r = charger(randonneeId)
        action(r)
        enregistrer(r)
    }

    override fun aFermer(maintenant: LocalDateTime) =
        randonneeRepository.findByStatutIn(setOf(StatutRandonnee.OUVERTE, StatutRandonnee.COMPLETE))
            .filter { !maintenant.isBefore(it.dateLimite) }.map { it.id }

    override fun aRappeler(aujourdhui: LocalDate) =
        randonneeRepository.findByStatutIn(setOf(StatutRandonnee.OUVERTE, StatutRandonnee.COMPLETE, StatutRandonnee.FERMEE))
            .filter { it.debut.toLocalDate() == aujourdhui.plusDays(1) }.map { it.id }

    override fun toutes() = randonneeRepository.findAll().sortedBy { it.debut }
    override fun parSentier(sentierId: String) = randonneeRepository.findBySentier(sentierId).sortedBy { it.debut }
    override fun parOrganisateur(organisateurId: String) = randonneeRepository.findByOrganisateur(organisateurId).sortedBy { it.debut }

    private fun enregistrer(r: Randonnee) {
        randonneeRepository.save(r)
        r.retirerEvenements().forEach(emetteur::emettre)
    }

    private fun charger(randonneeId: String) =
        randonneeRepository.findById(randonneeId) ?: throw ElementIntrouvable("Randonnée $randonneeId introuvable")
}
