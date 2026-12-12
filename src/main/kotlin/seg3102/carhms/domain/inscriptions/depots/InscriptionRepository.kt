package seg3102.carhms.domain.inscriptions.depots

import seg3102.carhms.domain.inscriptions.entites.Inscription

interface InscriptionRepository {
    fun findById(id: String): Inscription?
    /** Les inscriptions d'une randonnée, dans l'ordre où elles ont été faites. */
    fun findByRandonnee(randonneeId: String): List<Inscription>
    fun save(inscription: Inscription)
    /** Les inscriptions d'un randonneur, toutes randonnées confondues. */
    fun findByRandonneur(randonneurId: String): List<Inscription>
}
