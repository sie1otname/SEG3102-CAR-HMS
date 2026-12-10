package seg3102.carhms.contracts

import io.cucumber.datatable.DataTable
import io.cucumber.java.fr.Soit
import seg3102.carhms.application.services.PrevisionMeteo
import seg3102.carhms.contracts.Contexte.Companion.dateHeure
import seg3102.carhms.domain.authentification.entites.Utilisateur
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.inscriptions.entites.Inscription
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import seg3102.carhms.domain.randonnees.entites.Randonnee
import seg3102.carhms.domain.randonnees.objetsvaleurs.ChangementStatut
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee
import seg3102.carhms.domain.randonneurs.entites.CodeInvitation
import seg3102.carhms.domain.randonneurs.entites.Randonneur
import seg3102.carhms.domain.randonneurs.objetsvaleurs.*
import seg3102.carhms.domain.sentiers.entites.Sentier
import seg3102.carhms.domain.sentiers.objetsvaleurs.Coordonnees
import seg3102.carhms.domain.sentiers.objetsvaleurs.Saison
import java.time.Duration
import java.time.LocalDate

/** Étapes « Étant donné » : mise en place de l'état initial directement dans les dépôts stubs (aucun événement émis). */
class EtapesDonnees(private val ctx: Contexte) {

    @Soit("nous sommes le {string}")
    fun nousSommesLe(dateHeure: String) {
        ctx.maintenant = dateHeure(dateHeure)
    }

    @Soit("les sentiers suivants sont publiés par la CCN :")
    fun sentiersPublies(table: DataTable) {
        table.asMaps().forEach { l ->
            ctx.sentierRepository.sentiers[l["id"]!!] = Sentier(
                id = l["id"]!!, nom = l["nom"]!!, type = "sentier", surface = "terre",
                difficulte = Difficulte.valueOf(l["difficulte"]!!), saison = Saison.valueOf(l["saison"] ?: "TOUTE_ANNEE"),
                secteur = "Parc de la Gatineau", zone = "Gatineau", stationnement = true,
                randonneePermise = (l["permise"] ?: "oui") == "oui",
                pointDepart = Coordonnees(l["latitude"]?.toDouble() ?: 45.5, l["longitude"]?.toDouble() ?: -75.9)
            )
        }
    }

    @Soit("les randonneurs suivants sont enregistrés :")
    fun randonneursEnregistres(table: DataTable) {
        table.asMaps().forEachIndexed { i, l ->
            val courriel = l["courriel"]!!
            ctx.randonneurRepository.save(
                Randonneur(
                    id = "RD-${ctx.randonneurRepository.randonneurs.size + 1}",
                    courriel = Courriel(courriel),
                    nom = l["nom"] ?: courriel.substringBefore('@'),
                    telephone = l["telephone"] ?: "613-555-01${10 + i}",
                    adresse = Adresse("${100 + i} rue Wellington, Ottawa"),
                    dateNaissance = LocalDate.parse(l["naissance"] ?: "1990-01-01"),
                    contactUrgence = ContactUrgence("Contact de $courriel", "613-555-0000"),
                    niveau = NiveauHabilete.valueOf(l["niveau"] ?: "INTERMEDIAIRE"),
                    adhesion = Adhesion(StatutAdhesion.valueOf(l["adhesion"] ?: "ACTIVE"), LocalDate.of(2026, 1, 1)),
                    decharge = Decharge(LocalDate.of(2026, 1, 1))
                )
            )
        }
    }

    @Soit("{string} est organisateur certifié de niveau {string} valide du {string} au {string}")
    fun organisateurCertifie(courriel: String, niveau: String, debut: String, fin: String) {
        val r = ctx.randonneur(courriel)
        r.certifierOrganisateur(
            CertificationChef("CERT-${r.id}", LocalDate.parse(debut), LocalDate.parse(fin), Difficulte.valueOf(niveau)),
            "admin@cairn.ca", ctx.maintenant
        )
        r.retirerEvenements()
    }

    @Soit("{string} est un administrateur")
    fun administrateur(courriel: String) {
        ctx.utilisateurRepository.save(Utilisateur("U-$courriel", courriel, "{stub}hash", setOf(Role.ADMINISTRATEUR)))
    }

    @Soit("les codes d'invitation suivants existent :")
    fun codesInvitation(table: DataTable) {
        table.asMaps().forEach { l ->
            ctx.codeInvitationRepository.save(CodeInvitation(l["code"]!!, l["utilise par"]?.takeIf { it.isNotBlank() }))
        }
    }

    @Soit("les randonnées suivantes existent :")
    fun randonneesExistantes(table: DataTable) {
        table.asMaps().forEach { l ->
            val sentier = ctx.sentierRepository.findById(l["sentier"]!!) ?: error("Sentier ${l["sentier"]} absent")
            val organisateur = ctx.randonneur(l["organisateur"]!!)
            val statut = StatutRandonnee.valueOf(l["statut"] ?: "OUVERTE")
            val debut = dateHeure(l["debut"]!!)
            val historique = mutableListOf(ChangementStatut(StatutRandonnee.OUVERTE, debut.minusDays(20), organisateur.courriel.valeur))
            if (statut != StatutRandonnee.OUVERTE) historique += ChangementStatut(statut, ctx.maintenant.minusHours(1), "SYSTEME")
            ctx.randonneeRepository.save(
                Randonnee(
                    id = l["id"]!!, titre = l["titre"]!!, description = "Randonnée ${l["titre"]}",
                    sentierId = sentier.id, organisateurId = organisateur.id, debut = debut,
                    duree = Duration.ofMinutes(180), dateLimite = dateHeure(l["limite"]!!),
                    capacite = l["capacite"]!!.toInt(), difficulte = sentier.difficulte,
                    statut = statut, historique = historique,
                    motifAnnulation = if (statut == StatutRandonnee.ANNULEE) "Annulée lors de la préparation" else null
                )
            )
        }
    }

    @Soit("les inscriptions suivantes existent :")
    fun inscriptionsExistantes(table: DataTable) {
        table.asMaps().forEach { l ->
            ctx.inscriptionRepository.save(
                Inscription(
                    id = l["id"]!!, randonneeId = l["randonnee"]!!,
                    randonneurId = ctx.randonneur(l["randonneur"]!!).id,
                    horodatage = dateHeure(l["horodatage"]!!),
                    statut = StatutInscription.valueOf(l["statut"]!!)
                )
            )
        }
    }

    @Soit("le service météo prévoit {string} sans précipitations")
    fun meteoSansPrecipitations(description: String) {
        ctx.serviceMeteo.prevision = PrevisionMeteo(pluie = false, neige = false, description = description)
    }

    @Soit("le service météo prévoit de la pluie : {string}")
    fun meteoPluie(description: String) {
        ctx.serviceMeteo.prevision = PrevisionMeteo(pluie = true, neige = false, description = description)
    }

    @Soit("le service météo prévoit de la neige : {string}")
    fun meteoNeige(description: String) {
        ctx.serviceMeteo.prevision = PrevisionMeteo(pluie = false, neige = true, description = description)
    }

    @Soit("le service météo est indisponible")
    fun meteoIndisponible() {
        ctx.serviceMeteo.indisponible = true
    }

    @Soit("le service de courriel est indisponible")
    fun courrielIndisponible() {
        ctx.serviceCourriel.enPanne = true
    }
}
