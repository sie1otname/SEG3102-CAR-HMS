package seg3102.carhms.domain.randonneurs.objetsvaleurs

import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.commun.exiger
import java.time.LocalDate

data class Courriel(val valeur: String) {
    init {
        exiger(FORMAT.matches(valeur)) { "Courriel invalide : $valeur" }
    }
    override fun toString() = valeur

    companion object {
        private val FORMAT = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}

data class Adresse(val valeur: String) {
    init {
        exiger(valeur.isNotBlank()) { "L'adresse est obligatoire" }
    }
}

data class ContactUrgence(val nom: String, val telephone: String) {
    init {
        exiger(nom.isNotBlank() && telephone.isNotBlank()) { "La personne-ressource en cas d'urgence est incomplète" }
    }
}

enum class StatutAdhesion { ACTIVE, EXPIREE, SUSPENDUE }

data class Adhesion(val statut: StatutAdhesion, val depuis: LocalDate) {
    val estActive get() = statut == StatutAdhesion.ACTIVE
}

/** Décharge de responsabilité; acceptée par un tuteur légal (nom consigné) si le randonneur est mineur. */
data class Decharge(val accepteeLe: LocalDate, val tuteurLegal: String? = null)

/** Certification de chef de randonnée délivrée par le club. */
data class CertificationChef(
    val numero: String,
    val delivreeLe: LocalDate,
    val expireLe: LocalDate,
    val niveauOrganisateur: Difficulte
) {
    init {
        exiger(numero.isNotBlank()) { "Le numéro de certificat est obligatoire" }
        exiger(expireLe.isAfter(delivreeLe)) { "La date d'expiration doit suivre la date de délivrance" }
    }

    fun estValideLe(date: LocalDate) = !date.isBefore(delivreeLe) && !date.isAfter(expireLe)
}
