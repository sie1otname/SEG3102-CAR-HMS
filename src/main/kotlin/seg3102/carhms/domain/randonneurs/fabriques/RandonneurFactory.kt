package seg3102.carhms.domain.randonneurs.fabriques

import seg3102.carhms.domain.commun.NiveauHabilete
import seg3102.carhms.domain.randonneurs.entites.Randonneur
import seg3102.carhms.domain.randonneurs.objetsvaleurs.Adresse
import seg3102.carhms.domain.randonneurs.objetsvaleurs.ContactUrgence
import seg3102.carhms.domain.randonneurs.objetsvaleurs.Courriel
import seg3102.carhms.domain.randonneurs.objetsvaleurs.Decharge
import java.time.LocalDate
import java.time.LocalDateTime

interface RandonneurFactory {
    fun creerRandonneur(
        courriel: Courriel, nom: String, telephone: String, adresse: Adresse, dateNaissance: LocalDate,
        contactUrgence: ContactUrgence, niveau: NiveauHabilete, decharge: Decharge, maintenant: LocalDateTime
    ): Randonneur
}
