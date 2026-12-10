package seg3102.carhms.application.usecases.implementation

/** Conversion tolérante d'une chaîne reçue dans un DTO vers une énumération du domaine (null si inconnue). */
internal inline fun <reified E : Enum<E>> enumOuNull(valeur: String?): E? =
    valeur?.let { v -> enumValues<E>().firstOrNull { it.name.equals(v.trim().replace(' ', '_'), ignoreCase = true) } }
