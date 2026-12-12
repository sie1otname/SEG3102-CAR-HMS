package seg3102.carhms.infrastructure.web

import org.springframework.web.bind.annotation.*
import seg3102.carhms.application.usecases.ConsulterSentiers

/** Sentiers répliqués de la CCN (pour la recherche et la création d'une randonnée). */
@RestController
@RequestMapping("/api/sentiers")
class SentiersControleur(private val sentiers: ConsulterSentiers) {
    @GetMapping
    fun liste(@RequestParam(required = false) nom: String?) = sentiers.listTrails(nom)
}
