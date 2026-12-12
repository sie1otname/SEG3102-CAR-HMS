package seg3102.carhms.domain.sentiers.depots

import seg3102.carhms.domain.sentiers.entites.Sentier

interface SentierRepository {
    fun findById(id: String): Sentier?
    fun findByNomContenant(nom: String): List<Sentier>
    fun findAll(): List<Sentier>
}
