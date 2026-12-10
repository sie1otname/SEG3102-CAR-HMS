package seg3102.carhms.domain.inscriptions.objetsvaleurs

enum class StatutInscription { CONFIRMEE, EN_ATTENTE, ANNULEE }

/** Résultat d'une inscription retourné à la couche application. */
data class ResultatInscription(
    val inscriptionId: String,
    val statut: StatutInscription,
    val positionAttente: Int?,
    val randonneeComplete: Boolean
)

/** Résultat d'une annulation : place libérée et, le cas échéant, randonneur promu de la liste d'attente. */
data class ResultatAnnulation(
    val randonneeId: String,
    val placeLiberee: Boolean,
    val randonneurPromuId: String?
)
