package seg3102.carhms.domain.randonneurs.facade

import seg3102.carhms.domain.commun.*
import seg3102.carhms.domain.randonneurs.depots.CodeInvitationRepository
import seg3102.carhms.domain.randonneurs.depots.RandonneurRepository
import seg3102.carhms.domain.randonneurs.entites.Randonneur
import seg3102.carhms.domain.randonneurs.fabriques.RandonneurFactory
import seg3102.carhms.domain.randonneurs.objetsvaleurs.*
import seg3102.carhms.domain.randonneurs.services.PolitiqueDecharge
import java.time.LocalDate
import java.time.LocalDateTime

class RandonneursFacadeImpl(
    private val randonneurRepository: RandonneurRepository,
    private val codeInvitationRepository: CodeInvitationRepository,
    private val randonneurFactory: RandonneurFactory,
    private val emetteur: EmetteurEvenements,
    private val politiqueDecharge: PolitiqueDecharge = PolitiqueDecharge()
) : RandonneursFacade {

    override fun enregistrerRandonneur(demande: DemandeEnregistrement, maintenant: LocalDateTime): String {
        val code = codeInvitationRepository.findByCode(demande.codeInvitation)
            ?: throw ViolationRegleMetier("Code d'invitation inconnu")
        exiger(!code.estUtilise) { "Le code d'invitation a déjà été utilisé" }
        exiger(!randonneurRepository.existsByCourriel(demande.courriel)) { "Un randonneur utilise déjà ce courriel" }
        politiqueDecharge.verifier(demande.dateNaissance, demande.accordDecharge, demande.tuteurLegal, maintenant.toLocalDate())

        val randonneur = randonneurFactory.creerRandonneur(
            Courriel(demande.courriel), demande.nom, demande.telephone, Adresse(demande.adresse),
            demande.dateNaissance, ContactUrgence(demande.contactUrgenceNom, demande.contactUrgenceTelephone),
            demande.niveau, Decharge(maintenant.toLocalDate(), demande.tuteurLegal?.takeIf { it.isNotBlank() }),
            maintenant
        )
        code.utiliser(randonneur.id, maintenant)
        randonneurRepository.save(randonneur)
        codeInvitationRepository.save(code)
        publier(randonneur)
        code.retirerEvenements().forEach(emetteur::emettre)
        return randonneur.id
    }

    override fun trouverParCourriel(courriel: String) = randonneurRepository.findByCourriel(courriel)

    override fun trouverParId(randonneurId: String) = randonneurRepository.findById(randonneurId)

    override fun verifierAdhesionActive(courriel: String): Randonneur {
        val r = charger(courriel)
        exiger(r.adhesion.estActive) { "L'adhésion de $courriel n'est pas active" }
        return r
    }

    override fun verifierPeutDiriger(courriel: String, difficulte: Difficulte, date: LocalDate): String {
        val r = verifierAdhesionActive(courriel)
        exiger(r.peutDiriger(difficulte, date)) {
            "$courriel n'est pas un organisateur certifié pour une randonnée ${difficulte} le $date"
        }
        return r.id
    }

    override fun mettreAJourProfil(courriel: String, nom: String?, telephone: String?, adresse: String?, niveau: NiveauHabilete?, maintenant: LocalDateTime) {
        val r = charger(courriel)
        r.mettreAJourProfil(nom, telephone, adresse?.let(::Adresse), niveau, maintenant)
        randonneurRepository.save(r)
        publier(r)
    }

    override fun changerStatutAdhesion(courriel: String, statut: StatutAdhesion, acteur: String, maintenant: LocalDateTime) {
        val r = charger(courriel)
        r.changerStatutAdhesion(statut, acteur, maintenant)
        randonneurRepository.save(r)
        publier(r)
    }

    override fun certifierOrganisateur(courriel: String, certification: CertificationChef, acteur: String, maintenant: LocalDateTime) {
        val r = charger(courriel)
        r.certifierOrganisateur(certification, acteur, maintenant)
        randonneurRepository.save(r)
        publier(r)
    }

    override fun tous() = randonneurRepository.findAll().sortedBy { it.nom }

    private fun charger(courriel: String) =
        randonneurRepository.findByCourriel(courriel) ?: throw ElementIntrouvable("Randonneur $courriel introuvable")

    private fun publier(r: Randonneur) = r.retirerEvenements().forEach(emetteur::emettre)
}
