package seg3102.carhms.domain.commun

/**
 * Noyau partagé : difficulté d'un sentier (publiée par la CCN) et niveau d'habileté d'un randonneur.
 * Le rang permet de comparer les deux échelles (hypothèse H5 du document du livrable 2).
 */
enum class Difficulte(val rang: Int) {
    FACILE(1), MODERE(2), DIFFICILE(3), TRES_DIFFICILE(4)
}

enum class NiveauHabilete(val rang: Int) {
    DEBUTANT(1), INTERMEDIAIRE(2), AVANCE(3), EXPERT(4)
}

/** Acteur enregistré dans l'historique lorsque le système effectue lui-même une étape. */
const val ACTEUR_SYSTEME = "SYSTEME"
