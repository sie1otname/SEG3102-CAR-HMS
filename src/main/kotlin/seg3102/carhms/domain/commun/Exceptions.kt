package seg3102.carhms.domain.commun

/** Exception de base levée par le domaine lorsqu'une commande ne peut pas être exécutée. */
open class ExceptionDomaine(message: String) : RuntimeException(message)

/** Une règle métier (précondition, invariant) n'est pas respectée. */
class ViolationRegleMetier(message: String) : ExceptionDomaine(message)

/** L'élément recherché n'existe pas. */
class ElementIntrouvable(message: String) : ExceptionDomaine(message)

fun exiger(condition: Boolean, message: () -> String) {
    if (!condition) throw ViolationRegleMetier(message())
}
