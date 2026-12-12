package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.HikeDetailsQuery
import seg3102.carhms.application.dtos.queries.HikerProfileQuery
import seg3102.carhms.application.dtos.queries.TrailReportQuery
import seg3102.carhms.application.dtos.resultats.*
import seg3102.carhms.application.services.ServiceDonneesCcn
import seg3102.carhms.application.usecases.*
import seg3102.carhms.domain.authentification.facade.AuthentificationFacade
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.inscriptions.entites.Inscription
import seg3102.carhms.domain.inscriptions.facade.InscriptionsFacade
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import seg3102.carhms.domain.inscriptions.services.PolitiqueNiveau
import seg3102.carhms.domain.randonnees.entites.Randonnee
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee
import seg3102.carhms.domain.randonneurs.entites.Randonneur
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.rapports.facade.RapportsFacade
import seg3102.carhms.domain.rapports.objetsvaleurs.DonneesRandonnee
import seg3102.carhms.domain.rapports.objetsvaleurs.Periode
import seg3102.carhms.domain.sentiers.entites.Sentier
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.time.LocalDateTime

/* Réalisations des consultations du livrable 3 (aucun changement d'état, aucun événement). */

internal fun Sentier.versDto() = TrailDto(
    id, nom, difficulte.name, saison.name, secteur, type, surface, stationnement, randonneePermise,
    pointDepart.latitude, pointDepart.longitude
)

internal fun Randonneur.versProfil() = HikerProfileDto(
    id, courriel.valeur, nom, telephone, adresse.valeur, dateNaissance, contactUrgence.nom, contactUrgence.telephone,
    niveau.name, adhesion.statut.name, certification?.numero, certification?.delivreeLe, certification?.expireLe,
    certification?.niveauOrganisateur?.name
)

class ConsulterIdentiteImpl(
    private val authentification: AuthentificationFacade,
    private val randonneurs: RandonneursFacade
) : ConsulterIdentite {
    override fun identity(email: String): IdentityDto? {
        val compte = authentification.trouverCompte(email.trim()) ?: return null
        val randonneur = randonneurs.trouverParCourriel(compte.courriel)
        return IdentityDto(
            compte.courriel, compte.motDePasseHache, compte.roles.map { it.name }.toSet(),
            randonneur?.id, randonneur?.nom ?: "Administrateur", randonneur?.estOrganisateur ?: false
        )
    }
}

class ConsulterSentiersImpl(private val sentiers: SentiersFacade) : ConsulterSentiers {
    override fun listTrails(nom: String?): List<TrailDto> {
        val tous = sentiers.tous()
        return (if (nom.isNullOrBlank()) tous else tous.filter { it.nom.contains(nom.trim(), ignoreCase = true) }).map { it.versDto() }
    }
}

class ConsulterRandonneeImpl(
    private val randonnees: RandonneesFacade,
    private val sentiers: SentiersFacade,
    private val inscriptions: InscriptionsFacade,
    private val randonneurs: RandonneursFacade,
    private val authentification: AuthentificationFacade,
    private val horloge: Clock,
    private val politiqueNiveau: PolitiqueNiveau = PolitiqueNiveau()
) : ConsulterRandonnee {

    override fun hikeDetails(req: HikeDetailsQuery): HikeDetailsDto? {
        val maintenant = LocalDateTime.now(horloge)
        val r = randonnees.trouver(req.hikeId) ?: return null
        val lecteur = req.viewer?.let { randonneurs.trouverParCourriel(it) }
        val admin = req.viewer?.let { authentification.estAdministrateur(it) } ?: false
        val gere = admin || (lecteur != null && lecteur.id == r.organisateurId)
        // Sans connexion, seules les randonnées ouvertes (ou complètes) à venir sont consultables.
        val publique = r.statut in setOf(StatutRandonnee.OUVERTE, StatutRandonnee.COMPLETE) && r.debut.isAfter(maintenant)
        if (req.viewer == null && !publique) return null

        val actives = inscriptions.inscriptionsActives(r.id)
        val confirmees = actives.count { it.statut == StatutInscription.CONFIRMEE }
        val mienne = lecteur?.let { l -> actives.firstOrNull { it.randonneurId == l.id } }
        val sentier = sentiers.trouverSentier(r.sentierId)
        return HikeDetailsDto(
            hikeId = r.id, titre = r.titre, description = r.description,
            sentier = sentier?.versDto(), difficulte = r.difficulte.name,
            debut = r.debut, dureeMinutes = r.duree.toMinutes(), dateLimite = r.dateLimite, capacite = r.capacite,
            placesRestantes = r.capacite - confirmees, enAttente = actives.size - confirmees,
            statut = r.statut.name, motifAnnulation = r.motifAnnulation,
            organisateur = randonneurs.trouverParId(r.organisateurId)?.nom ?: r.organisateurId,
            historique = r.historique.map { StatusChangeDto(it.statut.name, it.survenuLe, it.acteur) },
            compatibleAvecMonNiveau = lecteur?.let { politiqueNiveau.estAdmissible(it.niveau, r.difficulte) },
            inscriptionsOuvertes = r.accepteInscriptions(maintenant),
            monInscription = mienne?.let { versInscription(it, r, maintenant) },
            peutGerer = gere,
            // Confidentialité : la liste des participants n'est visible que par l'organisateur et les administrateurs.
            participants = if (!gere) null else actives.map { i ->
                val p = randonneurs.trouverParId(i.randonneurId)
                ParticipantDto(p?.nom ?: i.randonneurId, p?.niveau?.name ?: "", i.statut.name, inscriptions.positionAttente(i),
                    p?.let { "${it.contactUrgence.nom} (${it.contactUrgence.telephone})" })
            },
            rencontreLatitude = r.pointRencontre?.latitude ?: sentier?.pointDepart?.latitude,
            rencontreLongitude = r.pointRencontre?.longitude ?: sentier?.pointDepart?.longitude
        )
    }

    private fun versInscription(i: Inscription, r: Randonnee, maintenant: LocalDateTime) = MyRegistrationDto(
        i.id, r.id, r.titre, r.debut, sentiers.trouverSentier(r.sentierId)?.nom ?: r.sentierId, i.statut.name,
        inscriptions.positionAttente(i), r.statut.name, i.estActive && r.accepteInscriptions(maintenant)
    )
}

class ConsulterMesInscriptionsImpl(
    private val randonnees: RandonneesFacade,
    private val sentiers: SentiersFacade,
    private val inscriptions: InscriptionsFacade,
    private val randonneurs: RandonneursFacade,
    private val horloge: Clock
) : ConsulterMesInscriptions {
    override fun myRegistrations(email: String): List<MyRegistrationDto> {
        val maintenant = LocalDateTime.now(horloge)
        val randonneur = randonneurs.trouverParCourriel(email) ?: return emptyList()
        return inscriptions.inscriptionsDuRandonneur(randonneur.id).mapNotNull { i ->
            randonnees.trouver(i.randonneeId)?.let { r ->
                MyRegistrationDto(i.id, r.id, r.titre, r.debut, sentiers.trouverSentier(r.sentierId)?.nom ?: r.sentierId,
                    i.statut.name, inscriptions.positionAttente(i), r.statut.name, i.estActive && r.accepteInscriptions(maintenant))
            }
        }.sortedBy { it.debut }
    }
}

class ConsulterRandonneesGereesImpl(
    private val randonnees: RandonneesFacade,
    private val sentiers: SentiersFacade,
    private val inscriptions: InscriptionsFacade,
    private val randonneurs: RandonneursFacade,
    private val authentification: AuthentificationFacade
) : ConsulterRandonneesGerees {
    override fun managedHikes(email: String): List<ManagedHikeDto> {
        val liste = if (authentification.estAdministrateur(email)) randonnees.toutes()
        else randonneurs.trouverParCourriel(email)?.let { randonnees.parOrganisateur(it.id) } ?: emptyList()
        return liste.map { r ->
            val actives = inscriptions.inscriptionsActives(r.id)
            val confirmees = actives.count { it.statut == StatutInscription.CONFIRMEE }
            ManagedHikeDto(r.id, r.titre, sentiers.trouverSentier(r.sentierId)?.nom ?: r.sentierId, r.debut, r.dateLimite,
                r.statut.name, r.capacite, confirmees, actives.size - confirmees,
                randonneurs.trouverParId(r.organisateurId)?.nom ?: r.organisateurId)
        }
    }
}

class ConsulterRandonneursImpl(
    private val randonneurs: RandonneursFacade,
    private val authentification: AuthentificationFacade
) : ConsulterRandonneurs {
    override fun hikerProfile(req: HikerProfileQuery): HikerProfileDto? {
        if (!req.viewer.equals(req.email, ignoreCase = true) && !authentification.estAdministrateur(req.viewer)) return null
        return randonneurs.trouverParCourriel(req.email)?.versProfil()
    }

    override fun listHikers(viewer: String): List<HikerProfileDto> =
        if (!authentification.estAdministrateur(viewer)) emptyList() else randonneurs.tous().map { it.versProfil() }
}

class GenererRapportUtilisationImpl(
    private val randonnees: RandonneesFacade,
    private val sentiers: SentiersFacade,
    private val inscriptions: InscriptionsFacade,
    private val rapports: RapportsFacade,
    private val authentification: AuthentificationFacade
) : GenererRapportUtilisation {
    override fun trailUsageReport(req: TrailReportQuery): TrailReportDto? = try {
        if (!authentification.estAdministrateur(req.acteur)) null
        else {
            val periode = Periode(req.debut, req.fin)
            val cibles = req.trailId?.takeIf { it.isNotBlank() }?.let { listOfNotNull(sentiers.trouverSentier(it)) } ?: sentiers.tous()
            val lignes = cibles.mapNotNull { s ->
                val donnees = randonnees.parSentier(s.id).map { r ->
                    DonneesRandonnee(r.debut.toLocalDate(), r.statut == StatutRandonnee.ANNULEE, inscriptions.nombreConfirmees(r.id))
                }
                val rapport = rapports.genererRapport(s.id, periode, donnees)
                if (req.trailId.isNullOrBlank() && rapport.nombreRandonnees == 0) null
                else TrailUsageDto(s.id, s.nom, rapport.nombreRandonnees, rapport.nombreParticipants, rapport.nombreAnnulees)
            }.sortedByDescending { it.nombreParticipants }
            TrailReportDto(req.debut, req.fin, lignes)
        }
    } catch (e: ExceptionDomaine) {
        MotifRefus.consigner(e)
        null
    }
}

class ConsulterEcheancesImpl(private val randonnees: RandonneesFacade, private val horloge: Clock) : ConsulterEcheances {
    override fun dueForClosing() = randonnees.aFermer(LocalDateTime.now(horloge))
    override fun dueForReminder() = randonnees.aRappeler(LocalDateTime.now(horloge).toLocalDate())
}

/** Bonus : tracé d'un sentier, obtenu du service de données de la CCN (application.services). */
class ConsulterTraceSentierImpl(private val donneesCcn: ServiceDonneesCcn) : ConsulterTraceSentier {
    override fun trailTrace(sentierId: String): TrailTraceDto? =
        donneesCcn.traceDuSentier(sentierId)?.let { TrailTraceDto(sentierId, it) }
}
