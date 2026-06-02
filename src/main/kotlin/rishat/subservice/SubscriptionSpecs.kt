package rishat.subservice

import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification
import rishat.subservice.dto.SubscriptionFilter

object SubscriptionSpecs {
    fun byFilter(filter: SubscriptionFilter): Specification<Subscription> =
        Specification { root, _, builder ->
            val predicates = mutableListOf<Predicate>()
            filter.userId?.let { predicates += builder.equal(root.get<Long>("userId"), it) }
            filter.serviceName?.let { predicates += builder.equal(root.get<String>("serviceName"), it) }
            filter.status?.let { predicates += builder.equal(root.get<Status>("status"), it) }
            filter.startDateFrom?.let { predicates += builder.greaterThanOrEqualTo(root.get("startDate"), it) }
            filter.startDateTo?.let { predicates += builder.lessThanOrEqualTo(root.get("startDate"), it) }
            filter.endDateFrom?.let { predicates += builder.greaterThanOrEqualTo(root.get("endDate"), it) }
            filter.endDateTo?.let { predicates += builder.lessThanOrEqualTo(root.get("endDate"), it) }
            builder.and(*predicates.toTypedArray())
        }

    fun userActiveFilter(userId: Long): Specification<Subscription> =
        Specification { root, _, builder ->
            builder.and(
                builder.equal(root.get<Long>("userId"), userId),
                builder.equal(root.get<Status>("status"), Status.ACTIVE)
            )
        }
}