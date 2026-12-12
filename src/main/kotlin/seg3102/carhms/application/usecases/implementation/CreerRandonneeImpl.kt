package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.usecases.MotifRefus
import seg3102.carhms.application.dtos.queries.CreateHikeDto
import seg3102.carhms.application.usecases.CreerRandonnee
import seg3102.carhms.domain.commun.ExceptionDomaine
import seg3102.carhms.domain.commun.exiger
import seg3102.carhms.domain.randonnees.facade.RandonneesFacade
import seg3102.carhms.domain.randonnees.objetsvaleurs.PointRencontre
import seg3102.carhms.domain.randonneurs.facade.RandonneursFacade
import seg3102.carhms.domain.sentiers.facade.SentiersFacade
import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime

class CreerRandonneeImpl(
    private val randonneurs: RandonneursFacade,
    private val sentiers: SentiersFacade,
    private val randonnees: RandonneesFacade,
    private val horloge: Clock
) : CreerRandonnee {

    override fun createHike(req: CreateHikeDto): Boolean = try {
        val maintenant = LocalDateTime.now(horloge)
        val sentier = sentiers.verifierPlanifiable(req.trailId, req.date.toLocalDate())
        val organisateurId = randonneurs.verifierPeutDiriger(req.org, sentier.difficulte, req.date.toLocalDate())
        exiger((req.rencontreLat == null) == (req.rencontreLon == null)) { "Point de rencontre incomplet" }
        val point = req.rencontreLat?.let { PointRencontre(it, req.rencontreLon!!) }
        randonnees.creerRandonnee(
            req.titre, req.desc, sentier.id, organisateurId, req.org, req.date,
            Duration.ofMinutes(req.duree.toLong()), req.limite, req.capacite, sentier.difficulte, maintenant,
            point, PointRencontre(sentier.pointDepart.latitude, sentier.pointDepart.longitude)
        )
        true
    } catch (e: ExceptionDomaine) {
        MotifRefus.consigner(e)
        false
    }
}
