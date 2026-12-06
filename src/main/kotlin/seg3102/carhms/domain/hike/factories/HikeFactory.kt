package seg3102.carhms.domain.hike.factories

import seg3102.carhms.domain.hike.entities.Hike
import seg3102.carhms.domain.hike.entities.Registration
import seg3102.carhms.domain.hike.valueobjects.HikeSchedule
import seg3102.carhms.domain.hike.valueobjects.MeetingPoint
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDateTime
import java.util.UUID

/** Fabrique des entités de l'agrégat Hike (implémentée par un stub au livrable 2). */
interface HikeFactory {
    fun createHike(
        organizerId: UUID,
        trailId: String,
        difficulty: SkillLevel,
        title: String,
        description: String,
        schedule: HikeSchedule,
        capacity: Int,
        createdAt: LocalDateTime,
        meetingPoint: MeetingPoint? = null
    ): Hike

    fun createRegistration(hikerId: UUID, registeredAt: LocalDateTime): Registration
}
