package seg3102.carhms.application.services

/**
 * Données géographiques publiées par la CCN (bonus du livrable 3) : tracé d'un sentier, sous forme de lignes
 * de points [longitude, latitude]. Implémenté dans l'infrastructure (réplication locale des données de la CCN).
 */
interface ServiceDonneesCcn {
    fun traceDuSentier(sentierId: String): List<List<List<Double>>>?
}
