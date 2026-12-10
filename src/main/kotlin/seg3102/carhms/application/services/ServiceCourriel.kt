package seg3102.carhms.application.services

/** Service externe d'envoi de courriels (hypothèse A10 du livrable 1). */
interface ServiceCourriel {
    fun envoyer(destinataire: String, sujet: String, corps: String)
}
