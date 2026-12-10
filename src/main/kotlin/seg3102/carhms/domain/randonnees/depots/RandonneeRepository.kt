package seg3102.carhms.domain.randonnees.depots

import seg3102.carhms.domain.randonnees.entites.Randonnee
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee

interface RandonneeRepository {
    fun findById(id: String): Randonnee?
    fun findByStatutIn(statuts: Set<StatutRandonnee>): List<Randonnee>
    fun save(randonnee: Randonnee)
}
