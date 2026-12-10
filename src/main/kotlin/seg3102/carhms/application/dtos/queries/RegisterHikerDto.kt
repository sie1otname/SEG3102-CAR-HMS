package seg3102.carhms.application.dtos.queries

import java.time.LocalDate

data class RegisterHikerDto(
    val code: String,
    val email: String,
    val motDePasse: String,
    val nom: String,
    val tel: String,
    val adr: String,
    val nais: LocalDate,
    val urgNom: String,
    val urgTel: String,
    val niv: String,
    val accord: Boolean,
    val tuteur: String? = null
)
