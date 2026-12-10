package seg3102.carhms.domain.commun

/**
 * Classe de base des racines d'agrégat : elle accumule les événements de domaine
 * produits par les changements d'état, que la façade publie après l'enregistrement.
 */
abstract class RacineAgregat {
    private val evenements = mutableListOf<EvenementDomaine>()

    protected fun enregistrer(evenement: EvenementDomaine) {
        evenements += evenement
    }

    fun retirerEvenements(): List<EvenementDomaine> {
        val copie = evenements.toList()
        evenements.clear()
        return copie
    }
}
