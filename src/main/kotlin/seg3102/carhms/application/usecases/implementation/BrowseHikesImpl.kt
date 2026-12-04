package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.BrowseHikesQueryDto
import seg3102.carhms.application.dtos.queries.HikeSummaryDto
import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.hike.valueobjects.HikeSearchCriteria
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.trail.facade.TrailFacade

/** UC05 Parcourir les randonnées (requête sans changement d'état). */
class BrowseHikesImpl(
    private val hikeFacade: HikeFacade,
    private val memberFacade: MemberFacade,
    private val trailFacade: TrailFacade
) : BrowseHikes {
    override fun browseHikes(query: BrowseHikesQueryDto): List<HikeSummaryDto> {
        TODO("Implémentation du cas d'utilisation à venir")
    }
}
