package seg3102.carhms.domain.randonneurs.entites

import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.commun.RacineAgregat
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.randonneurs.evenements.OrganisateurCertifie
import seg3102.carhms.domain.randonneurs.evenements.ProfilRandonneurModifie
import seg3102.carhms.domain.randonneurs.evenements.RandonneurEnregistre
import seg3102.carhms.domain.randonneurs.evenements.StatutAdhesionModifie
import seg3102.carhms.domain.randonneurs.objetsvaleurs.*
import java.time.LocalDate
import java.time.LocalDateTime

/** Racine de l'agrégat Randonneur (membre du club identifié de façon unique par son courriel). */
class Randonneur(
    val id: String,
    val courriel: Courriel,
    nom: String,
    telephone: String,
    adresse: Adresse,
    val dateNaissance: LocalDate,
    val contactUrgence: ContactUrgence,
    niveau: NiveauHabilete,
    adhesion: Adhesion,
    val decharge: Decharge,
    certification: CertificationChef? = null
) : RacineAgregat() {

    var nom: String = nom; private set
    var telephone: String = telephone; private set
    var adresse: Adresse = adresse; private set
    var niveau: NiveauHabilete = niveau; private set
    var adhesion: Adhesion = adhesion; private set
    var certification: CertificationChef? = certification; private set

    init {
        exiger(nom.isNotBlank()) { "Le nom est obligatoire" }
        exiger(telephone.isNotBlank()) { "Le téléphone est obligatoire" }
    }

    val estOrganisateur get() = certification != null

    fun peutDiriger(difficulte: Difficulte, date: LocalDate): Boolean {
        val cert = certification ?: return false
        return cert.estValideLe(date) && cert.niveauOrganisateur.rang >= difficulte.rang
    }

    fun mettreAJourProfil(nom: String?, telephone: String?, adresse: Adresse?, niveau: NiveauHabilete?, maintenant: LocalDateTime) {
        nom?.let { exiger(it.isNotBlank()) { "Le nom est obligatoire" }; this.nom = it }
        telephone?.let { exiger(it.isNotBlank()) { "Le téléphone est obligatoire" }; this.telephone = it }
        adresse?.let { this.adresse = it }
        niveau?.let { this.niveau = it }
        enregistrer(ProfilRandonneurModifie(id, maintenant))
    }

    fun changerStatutAdhesion(statut: StatutAdhesion, acteur: String, maintenant: LocalDateTime) {
        adhesion = Adhesion(statut, maintenant.toLocalDate())
        enregistrer(StatutAdhesionModifie(id, statut, acteur, maintenant))
    }

    fun certifierOrganisateur(cert: CertificationChef, acteur: String, maintenant: LocalDateTime) {
        certification = cert
        enregistrer(OrganisateurCertifie(id, cert.numero, cert.niveauOrganisateur, acteur, maintenant))
    }

    companion object {
        /** Création d'un nouveau randonneur, avec une adhésion active (postcondition de registerHiker). */
        fun creer(
            id: String, courriel: Courriel, nom: String, telephone: String, adresse: Adresse,
            dateNaissance: LocalDate, contactUrgence: ContactUrgence, niveau: NiveauHabilete,
            decharge: Decharge, maintenant: LocalDateTime
        ): Randonneur {
            val r = Randonneur(
                id, courriel, nom, telephone, adresse, dateNaissance, contactUrgence, niveau,
                Adhesion(StatutAdhesion.ACTIVE, maintenant.toLocalDate()), decharge
            )
            r.enregistrer(RandonneurEnregistre(id, courriel.valeur, maintenant))
            return r
        }
    }
}
