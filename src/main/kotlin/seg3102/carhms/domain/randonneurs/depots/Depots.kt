package seg3102.carhms.domain.randonneurs.depots

import seg3102.carhms.domain.randonneurs.entites.CodeInvitation
import seg3102.carhms.domain.randonneurs.entites.Randonneur

interface RandonneurRepository {
    fun findById(id: String): Randonneur?
    fun findByCourriel(courriel: String): Randonneur?
    fun existsByCourriel(courriel: String): Boolean
    fun findAll(): List<Randonneur>
    fun save(randonneur: Randonneur)
}

interface CodeInvitationRepository {
    fun findByCode(code: String): CodeInvitation?
    fun save(code: CodeInvitation)
}
