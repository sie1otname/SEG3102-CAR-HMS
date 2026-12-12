package seg3102.carhms.infrastructure.web

import org.springframework.http.CacheControl
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import seg3102.carhms.application.dtos.resultats.TrailTraceDto
import seg3102.carhms.application.usecases.ConsulterSentiers
import seg3102.carhms.application.usecases.ConsulterTraceSentier
import java.util.concurrent.TimeUnit

/** Sentiers répliqués de la CCN (recherche, création d'une randonnée et tracé affiché sur la carte). */
@RestController
@RequestMapping("/api/sentiers")
class SentiersControleur(private val sentiers: ConsulterSentiers, private val traces: ConsulterTraceSentier) {
    @GetMapping
    fun liste(@RequestParam(required = false) nom: String?) = sentiers.listTrails(nom)

    /** Bonus : tracé du sentier (public, comme la consultation des randonnées ouvertes). */
    @GetMapping("/{id}/trace")
    fun trace(@PathVariable id: String): ResponseEntity<TrailTraceDto> =
        traces.trailTrace(id)?.let { ResponseEntity.ok().cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS)).body(it) }
            ?: ResponseEntity.notFound().build()
}
