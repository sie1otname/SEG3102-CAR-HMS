package seg3102.carhms.domain.sentiers.entites

import seg3102.carhms.domain.commun.Difficulte
import seg3102.carhms.domain.sentiers.objetsvaleurs.Coordonnees
import seg3102.carhms.domain.sentiers.objetsvaleurs.Saison

/**
 * Racine de l'agrégat Sentier. Les sentiers proviennent des données publiées par la CCN :
 * le CAR-HMS les consulte mais ne les crée ni ne les modifie (aucune fabrique, aucun événement).
 */
class Sentier(
    val id: String,
    val nom: String,
    val type: String,
    val surface: String,
    val difficulte: Difficulte,
    val saison: Saison,
    val secteur: String,
    val zone: String,
    val stationnement: Boolean,
    val randonneePermise: Boolean,
    val pointDepart: Coordonnees
)
