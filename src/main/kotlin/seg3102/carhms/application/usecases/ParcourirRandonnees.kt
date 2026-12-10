package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.BrowseHikesDto
import seg3102.carhms.application.dtos.queries.HikeSummaryDto

interface ParcourirRandonnees {
    fun browseHikes(req: BrowseHikesDto): List<HikeSummaryDto>
}
