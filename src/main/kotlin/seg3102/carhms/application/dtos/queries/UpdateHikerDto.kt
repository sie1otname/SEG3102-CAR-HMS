package seg3102.carhms.application.dtos.queries

import java.time.LocalDate

/** acteur : courriel de l'utilisateur connecté (le randonneur lui-même ou un administrateur). */
data class UpdateHikerDto(
    val acteur: String,
    val email: String,
    val nom: String? = null,
    val tel: String? = null,
    val adr: String? = null,
    val niv: String? = null,
    val statut: String? = null,
    val certNum: String? = null,
    val certDeb: LocalDate? = null,
    val certFin: LocalDate? = null,
    val nivOrg: String? = null
)
