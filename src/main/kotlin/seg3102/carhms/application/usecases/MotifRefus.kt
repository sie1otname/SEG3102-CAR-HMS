package seg3102.carhms.application.usecases

/**
 * Motif du dernier refus d'une commande sur le fil d'exécution courant (livrable 3).
 * Les commandes du livrable 1 retournent un booléen; pour afficher un message utile à l'utilisateur,
 * leurs réalisations consignent ici le message de l'exception de domaine qui a causé le refus.
 */
object MotifRefus {
    private val dernier = ThreadLocal<String?>()

    fun consigner(e: Exception) = dernier.set(e.message)

    /** Retourne puis efface le motif du dernier refus. */
    fun consommer(): String? = dernier.get().also { dernier.remove() }
}
