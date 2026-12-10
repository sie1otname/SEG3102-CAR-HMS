package seg3102.carhms.domain.commun

import java.time.LocalDateTime

/** Événement de domaine : un fait métier survenu, identifiant les entités concernées. */
interface EvenementDomaine {
    val survenuLe: LocalDateTime
}

/** Émetteur d'événements de domaine (implémentation réelle au livrable 3, stub dans les tests). */
interface EmetteurEvenements {
    fun emettre(evenement: EvenementDomaine)
}
