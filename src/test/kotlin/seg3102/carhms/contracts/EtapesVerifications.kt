package seg3102.carhms.contracts

import io.cucumber.datatable.DataTable
import io.cucumber.java.fr.Alors
import seg3102.carhms.contracts.stubs.UtilisateurFactoryStub
import seg3102.carhms.domain.authentification.objetsvaleurs.Role
import seg3102.carhms.domain.communications.objetsvaleurs.TypeNotification
import seg3102.carhms.domain.inscriptions.objetsvaleurs.StatutInscription
import seg3102.carhms.domain.randonnees.objetsvaleurs.StatutRandonnee
import java.time.LocalDate
import kotlin.test.*

/** Étapes « Alors » : vérification des postconditions, des événements de domaine et des courriels. */
class EtapesVerifications(private val ctx: Contexte) {

    // --- Résultat de la commande ---------------------------------------------------------------
    @Alors("la commande est acceptée")
    fun acceptee() = assertEquals(true, ctx.resultat, "La commande aurait dû être acceptée")

    @Alors("la commande est refusée")
    fun refusee() = assertEquals(false, ctx.resultat, "La commande aurait dû être refusée")

    // --- Événements de domaine -------------------------------------------------------------------
    private fun nomsEvenements() = ctx.emetteur.emis.map { it::class.simpleName }

    @Alors("l'événement {string} a été émis")
    fun evenementEmis(nom: String) = assertTrue(nom in nomsEvenements(), "Événement $nom attendu, émis : ${nomsEvenements()}")

    @Alors("l'événement {string} a été émis {int} fois")
    fun evenementEmisNFois(nom: String, n: Int) = assertEquals(n, nomsEvenements().count { it == nom }, "Événements émis : ${nomsEvenements()}")

    @Alors("l'événement {string} n'a pas été émis")
    fun evenementNonEmis(nom: String) = assertFalse(nom in nomsEvenements(), "Événement $nom inattendu")

    @Alors("aucun événement n'a été émis")
    fun aucunEvenement() = assertTrue(ctx.emetteur.emis.isEmpty(), "Aucun événement attendu, émis : ${nomsEvenements()}")

    // --- Courriels ------------------------------------------------------------------------------
    @Alors("un courriel {string} a été envoyé à {string}")
    fun courrielEnvoye(type: String, destinataire: String) {
        val notif = ctx.notificationRepository.notifications.values
            .firstOrNull { it.destinataire == destinataire && it.type == TypeNotification.valueOf(type) }
        assertNotNull(notif, "Aucune notification $type préparée pour $destinataire")
        assertTrue(ctx.serviceCourriel.envoyes.any { it.destinataire == destinataire && it.sujet == notif.sujet },
            "Le courriel $type n'a pas été envoyé à $destinataire")
    }

    @Alors("le courriel envoyé à {string} contient {string}")
    fun courrielContient(destinataire: String, texte: String) {
        val c = ctx.serviceCourriel.envoyes.lastOrNull { it.destinataire == destinataire }
        assertNotNull(c, "Aucun courriel envoyé à $destinataire")
        assertTrue(texte in c.sujet + "\n" + c.corps, "« $texte » absent de : ${c.corps}")
    }

    @Alors("le courriel envoyé à {string} ne contient pas {string}")
    fun courrielNeContientPas(destinataire: String, texte: String) {
        val c = ctx.serviceCourriel.envoyes.lastOrNull { it.destinataire == destinataire }
        assertNotNull(c, "Aucun courriel envoyé à $destinataire")
        assertFalse(texte in c.corps, "« $texte » ne devrait pas apparaître dans : ${c.corps}")
    }

    @Alors("aucun courriel n'a été envoyé à {string}")
    fun aucunCourrielA(destinataire: String) =
        assertTrue(ctx.serviceCourriel.envoyes.none { it.destinataire == destinataire }, "Courriel inattendu à $destinataire")

    @Alors("aucun courriel n'a été envoyé")
    fun aucunCourriel() = assertTrue(ctx.serviceCourriel.envoyes.isEmpty(), "Courriels inattendus : ${ctx.serviceCourriel.envoyes}")

    @Alors("{int} courriel(s) ont/a été envoyé(s)")
    fun nombreCourriels(n: Int) = assertEquals(n, ctx.serviceCourriel.envoyes.size)

    // --- Randonnées -----------------------------------------------------------------------------
    @Alors("la randonnée {string} a le statut {string}")
    fun statutRandonnee(cle: String, statut: String) {
        val r = ctx.randonneeParIdOuTitre(cle)
        assertNotNull(r, "Randonnée $cle introuvable")
        assertEquals(StatutRandonnee.valueOf(statut), r.statut)
    }

    @Alors("aucune randonnée intitulée {string} n'existe")
    fun aucuneRandonnee(titre: String) =
        assertTrue(ctx.randonneeRepository.randonnees.values.none { it.titre == titre }, "La randonnée $titre n'aurait pas dû être créée")

    @Alors("la randonnée {string} a les attributs suivants :")
    fun attributsRandonnee(cle: String, table: DataTable) {
        val r = ctx.randonneeParIdOuTitre(cle)
        assertNotNull(r, "Randonnée $cle introuvable")
        val l = table.asMaps().single()
        l["sentier"]?.let { assertEquals(it, r.sentierId) }
        l["organisateur"]?.let { assertEquals(ctx.randonneur(it).id, r.organisateurId) }
        l["debut"]?.let { assertEquals(Contexte.dateHeure(it), r.debut) }
        l["limite"]?.let { assertEquals(Contexte.dateHeure(it), r.dateLimite) }
        l["capacite"]?.let { assertEquals(it.toInt(), r.capacite) }
        l["difficulte"]?.let { assertEquals(it, r.difficulte.name) }
        l["duree"]?.let { assertEquals(it.toLong(), r.duree.toMinutes()) }
    }

    @Alors("le point de rencontre de la randonnée {string} est {string}")
    fun pointRencontre(cle: String, point: String) {
        val r = ctx.randonneeParIdOuTitre(cle)
        assertNotNull(r, "Randonnée $cle introuvable")
        val (lat, lon) = point.split(",").map { it.trim().toDouble() }
        assertEquals(lat, r.pointRencontre?.latitude)
        assertEquals(lon, r.pointRencontre?.longitude)
    }

    @Alors("l'historique de la randonnée {string} indique {string} par {string}")
    fun historique(cle: String, statut: String, acteur: String) {
        val r = ctx.randonneeParIdOuTitre(cle)
        assertNotNull(r, "Randonnée $cle introuvable")
        val dernier = r.historique.last()
        assertEquals(StatutRandonnee.valueOf(statut), dernier.statut)
        assertEquals(acteur, dernier.acteur)
        assertEquals(ctx.maintenant, dernier.survenuLe)
    }

    @Alors("le motif d'annulation de la randonnée {string} est {string}")
    fun motif(cle: String, motif: String) = assertEquals(motif, ctx.randonneeParIdOuTitre(cle)?.motifAnnulation)

    // --- Inscriptions ---------------------------------------------------------------------------
    @Alors("l'inscription de {string} à la randonnée {string} a le statut {string}")
    fun statutInscriptionDe(courriel: String, randonnee: String, statut: String) {
        val id = ctx.randonneur(courriel).id
        val i = ctx.inscriptionRepository.findByRandonnee(randonnee).lastOrNull { it.randonneurId == id }
        assertNotNull(i, "Aucune inscription de $courriel à $randonnee")
        assertEquals(StatutInscription.valueOf(statut), i.statut)
        assertEquals(ctx.maintenant, i.horodatage, "L'heure d'inscription doit être consignée")
    }

    @Alors("aucune inscription de {string} à la randonnée {string} n'existe")
    fun aucuneInscription(courriel: String, randonnee: String) {
        val id = ctx.randonneurRepository.findByCourriel(courriel)?.id
        assertTrue(ctx.inscriptionRepository.findByRandonnee(randonnee).none { it.randonneurId == id && it.horodatage == ctx.maintenant })
    }

    @Alors("l'inscription {string} a le statut {string}")
    fun statutInscription(id: String, statut: String) =
        assertEquals(StatutInscription.valueOf(statut), ctx.inscriptionRepository.findById(id)?.statut)

    // --- Randonneurs et comptes -----------------------------------------------------------------
    @Alors("le randonneur {string} existe avec une adhésion {string} et le niveau {string}")
    fun randonneurCree(courriel: String, adhesion: String, niveau: String) {
        val r = ctx.randonneurRepository.findByCourriel(courriel)
        assertNotNull(r, "Le randonneur $courriel n'a pas été créé")
        assertEquals(adhesion, r.adhesion.statut.name)
        assertEquals(niveau, r.niveau.name)
        assertTrue(r.id.startsWith("RD-NEW"), "Un nouvel identifiant doit être attribué par la fabrique")
    }

    @Alors("le code d'invitation {string} est utilisé par {string}")
    fun codeUtilise(code: String, courriel: String) =
        assertEquals(ctx.randonneur(courriel).id, ctx.codeInvitationRepository.findByCode(code)?.utilisePar)

    @Alors("un compte utilisateur {string} avec le rôle {string} existe et son mot de passe {string} est haché")
    fun compteCree(courriel: String, role: String, motDePasse: String) {
        val u = ctx.utilisateurRepository.findByCourriel(courriel)
        assertNotNull(u, "Aucun compte pour $courriel")
        assertTrue(u.aLeRole(Role.valueOf(role)))
        assertNotEquals(motDePasse, u.motDePasseHache)
        assertEquals(UtilisateurFactoryStub.hacher(motDePasse), u.motDePasseHache)
    }

    @Alors("la décharge de {string} a été acceptée par le tuteur {string}")
    fun dechargeTuteur(courriel: String, tuteur: String) {
        val d = ctx.randonneur(courriel).decharge
        assertEquals(tuteur, d.tuteurLegal)
        assertEquals(ctx.maintenant.toLocalDate(), d.accepteeLe)
    }

    @Alors("aucun nouveau randonneur n'a été enregistré")
    fun aucunNouveauRandonneur() = assertEquals(ctx.nombreRandonneursInitial, ctx.randonneurRepository.randonneurs.size)

    @Alors("aucun compte utilisateur n'a été créé")
    fun aucunCompte() = assertEquals(ctx.nombreUtilisateursInitial, ctx.utilisateurRepository.utilisateurs.size)

    @Alors("le téléphone de {string} est {string} et son niveau est {string}")
    fun profil(courriel: String, telephone: String, niveau: String) {
        val r = ctx.randonneur(courriel)
        assertEquals(telephone, r.telephone)
        assertEquals(niveau, r.niveau.name)
    }

    @Alors("l'adhésion de {string} est {string}")
    fun adhesion(courriel: String, statut: String) = assertEquals(statut, ctx.randonneur(courriel).adhesion.statut.name)

    @Alors("{string} est organisateur avec le certificat {string} de niveau {string} expirant le {string}")
    fun estOrganisateur(courriel: String, numero: String, niveau: String, fin: String) {
        val c = ctx.randonneur(courriel).certification
        assertNotNull(c, "$courriel n'est pas organisateur")
        assertEquals(numero, c.numero)
        assertEquals(niveau, c.niveauOrganisateur.name)
        assertEquals(LocalDate.parse(fin), c.expireLe)
    }

    @Alors("{string} n'est pas organisateur")
    fun nEstPasOrganisateur(courriel: String) = assertNull(ctx.randonneur(courriel).certification)

    // --- Parcourir les randonnées ---------------------------------------------------------------
    @Alors("les randonnées suivantes sont affichées dans cet ordre :")
    fun randonneesAffichees(table: DataTable) {
        val resultat = ctx.resultatRecherche
        assertNotNull(resultat, "La recherche n'a pas été exécutée")
        val attendues = table.asMaps()
        assertEquals(attendues.map { it["titre"] }, resultat.map { it.titre })
        attendues.zip(resultat).forEach { (a, r) ->
            a["sentier"]?.let { assertEquals(it, r.sentier) }
            a["organisateur"]?.let { assertEquals(it, r.organisateur) }
            a["places restantes"]?.let { assertEquals(it.toInt(), r.placesRestantes) }
            a["statut"]?.let { assertEquals(it, r.statut) }
            a["compatible"]?.let { assertEquals(it == "oui", r.compatibleAvecMonNiveau) }
        }
    }

    @Alors("aucune randonnée n'est affichée")
    fun aucuneAffichee() {
        val resultat = ctx.resultatRecherche
        assertNotNull(resultat, "La recherche n'a pas été exécutée")
        assertTrue(resultat.isEmpty(), "Résultat inattendu : ${resultat.map { it.titre }}")
    }
}
