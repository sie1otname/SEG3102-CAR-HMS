package seg3102.carhms.infrastructure.web

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.core.Authentication
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import seg3102.carhms.application.usecases.MotifRefus

/** Réponse uniforme de l'API pour une commande. */
data class ReponseCommande(val succes: Boolean, val message: String)

/** Exécute une commande d'application (booléen) et traduit le refus en réponse 422 avec son motif. */
fun commande(messageSucces: String, statutSucces: HttpStatus = HttpStatus.OK, executer: () -> Boolean): ResponseEntity<ReponseCommande> {
    MotifRefus.consommer()
    return if (executer()) ResponseEntity.status(statutSucces).body(ReponseCommande(true, messageSucces))
    else ResponseEntity.unprocessableEntity().body(ReponseCommande(false, MotifRefus.consommer() ?: "La demande a été refusée"))
}

/** Courriel de l'utilisateur connecté : l'acteur d'une commande vient toujours de la session, jamais du corps de la requête. */
val Authentication?.courriel: String? get() = this?.takeIf { it.isAuthenticated && it.name != "anonymousUser" }?.name

@RestControllerAdvice
class GestionErreursWeb {
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validation(e: MethodArgumentNotValidException) = ResponseEntity.badRequest().body(
        ReponseCommande(false, e.bindingResult.fieldErrors.joinToString("; ") { "${it.field} : ${it.defaultMessage}" })
    )

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun illisible(e: HttpMessageNotReadableException) =
        ResponseEntity.badRequest().body(ReponseCommande(false, "Requête invalide : vérifiez les champs et le format des dates"))
}
