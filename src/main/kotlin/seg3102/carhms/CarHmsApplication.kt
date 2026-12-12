package seg3102.carhms

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Point d'entrée du CAR-HMS. Seule l'infrastructure (paquetage infrastructure) dépend de Spring :
 * les couches domaine et application restent du Kotlin pur, assemblé par injection dans ConfigurationDomaine.
 */
@SpringBootApplication
class CarHmsApplication

fun main(args: Array<String>) {
    runApplication<CarHmsApplication>(*args)
}
