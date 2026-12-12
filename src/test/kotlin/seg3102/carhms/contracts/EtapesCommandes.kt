package seg3102.carhms.contracts

import io.cucumber.java.fr.Quand
import seg3102.carhms.application.dtos.queries.*
import seg3102.carhms.contracts.Contexte.Companion.dateHeure
import java.time.LocalDate

/** Étapes « Quand » : chaque étape envoie une commande d'application du livrable 1. */
class EtapesCommandes(private val ctx: Contexte) {

    @Quand("{string} crée la randonnée {string} sur le sentier {string} le {string} pour {int} minutes, limite {string}, capacité {int}")
    fun creerRandonnee(org: String, titre: String, sentier: String, date: String, duree: Int, limite: String, capacite: Int) =
        ctx.executer {
            ctx.creerRandonnee.createHike(
                CreateHikeDto(org, sentier, titre, "Description de $titre", dateHeure(date), duree, dateHeure(limite), capacite)
            )
        }

    @Quand("{string} crée la randonnée {string} sur le sentier {string} le {string} pour {int} minutes, limite {string}, capacité {int}, point de rencontre {string}")
    fun creerRandonneeAvecPoint(org: String, titre: String, sentier: String, date: String, duree: Int, limite: String, capacite: Int, point: String) =
        ctx.executer {
            val (lat, lon) = point.split(",").map { it.trim().toDouble() }
            ctx.creerRandonnee.createHike(
                CreateHikeDto(org, sentier, titre, "Description de $titre", dateHeure(date), duree, dateHeure(limite), capacite, lat, lon)
            )
        }

    @Quand("{string} s'inscrit à la randonnée {string}")
    fun inscrire(courriel: String, randonnee: String) =
        ctx.executer { ctx.inscrireRandonnee.signUpForHike(SignUpForHikeDto(randonnee, courriel)) }

    @Quand("{string} annule l'inscription {string}")
    fun annulerInscription(courriel: String, inscription: String) =
        ctx.executer { ctx.annulerInscription.cancelSignUp(CancelSignUpDto(inscription, courriel)) }

    @Quand("{string} annule la randonnée {string} pour le motif {string}")
    fun annulerRandonnee(acteur: String, randonnee: String, motif: String) =
        ctx.executer { ctx.annulerRandonnee.cancelHike(CancelHikeDto(randonnee, acteur, motif)) }

    @Quand("le système ferme la randonnée {string}")
    fun fermer(randonnee: String) =
        ctx.executer { ctx.fermerRandonnee.closeHike(CloseHikeDto(randonnee)) }

    @Quand("le système envoie le rappel de la randonnée {string}")
    fun rappel(randonnee: String) =
        ctx.executer { ctx.envoyerRappel.sendHikeReminder(SendHikeReminderDto(randonnee)) }

    @Quand("{string} s'enregistre avec le code {string}, le mot de passe {string}, né le {string}, niveau {string}, décharge {string} et tuteur {string}")
    fun enregistrer(courriel: String, code: String, motDePasse: String, naissance: String, niveau: String, accord: String, tuteur: String) =
        ctx.executer {
            ctx.enregistrerRandonneur.registerHiker(
                RegisterHikerDto(
                    code = code, email = courriel, motDePasse = motDePasse, nom = "Nouveau ${courriel.substringBefore('@')}",
                    tel = "819-555-0142", adr = "12 chemin de la Montagne, Chelsea", nais = LocalDate.parse(naissance),
                    urgNom = "Contact d'urgence", urgTel = "819-555-0100", niv = niveau,
                    accord = accord == "acceptée", tuteur = tuteur.ifBlank { null }
                )
            )
        }

    @Quand("{string} modifie le champ {string} de {string} avec {string}")
    fun modifierChamp(acteur: String, champ: String, courriel: String, valeur: String) =
        ctx.executer {
            val dto = when (champ) {
                "nom" -> UpdateHikerDto(acteur, courriel, nom = valeur)
                "telephone" -> UpdateHikerDto(acteur, courriel, tel = valeur)
                "adresse" -> UpdateHikerDto(acteur, courriel, adr = valeur)
                "niveau" -> UpdateHikerDto(acteur, courriel, niv = valeur)
                "statut" -> UpdateHikerDto(acteur, courriel, statut = valeur)
                else -> error("Champ inconnu : $champ")
            }
            ctx.mettreAJourRandonneur.updateHiker(dto)
        }

    @Quand("{string} modifie le téléphone {string} et le niveau {string} de {string}")
    fun modifierProfil(acteur: String, telephone: String, niveau: String, courriel: String) =
        ctx.executer { ctx.mettreAJourRandonneur.updateHiker(UpdateHikerDto(acteur, courriel, tel = telephone, niv = niveau)) }

    @Quand("{string} certifie {string} organisateur de niveau {string} avec le certificat {string} valide du {string} au {string}")
    fun certifier(acteur: String, courriel: String, niveau: String, numero: String, debut: String, fin: String) =
        ctx.executer {
            ctx.mettreAJourRandonneur.updateHiker(
                UpdateHikerDto(acteur, courriel, certNum = numero, certDeb = LocalDate.parse(debut), certFin = LocalDate.parse(fin), nivOrg = niveau)
            )
        }

    @Quand("{string} soumet une mise à jour vide pour {string}")
    fun miseAJourVide(acteur: String, courriel: String) =
        ctx.executer { ctx.mettreAJourRandonneur.updateHiker(UpdateHikerDto(acteur, courriel)) }

    @Quand("un visiteur parcourt les randonnées sans filtre")
    fun parcourirSansFiltre() = parcourir(BrowseHikesDto())

    @Quand("un visiteur recherche les randonnées du sentier {string}")
    fun parcourirParNom(nom: String) = parcourir(BrowseHikesDto(nom = nom))

    @Quand("un visiteur recherche les randonnées du {string}")
    fun parcourirParDate(date: String) = parcourir(BrowseHikesDto(date = LocalDate.parse(date)))

    @Quand("un visiteur recherche les randonnées de difficulté {string}")
    fun parcourirParDifficulte(difficulte: String) = parcourir(BrowseHikesDto(diff = difficulte))

    @Quand("le randonneur connecté {string} parcourt les randonnées")
    fun parcourirConnecte(courriel: String) = parcourir(BrowseHikesDto(courriel = courriel))

    private fun parcourir(dto: BrowseHikesDto) {
        ctx.resultatRecherche = ctx.parcourirRandonnees.browseHikes(dto)
    }
}
