package rishat.subservice

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import rishat.subservice.Status.*
import rishat.subservice.dto.SubscriptionFilter
import rishat.subservice.exception.IllegalRenewal
import rishat.subservice.exception.SubscriptionNotFoundException
import rishat.subservice.exception.IllegalStatusTransitionException
import java.math.BigDecimal
import java.time.Instant

@Service
@Transactional
class SubscriptionService(private val subscriptionRepository: SubscriptionRepository) {
    @Transactional(readOnly = true)
    fun getAll(filter: SubscriptionFilter, pageable: Pageable): Page<Subscription> =
        subscriptionRepository.findAll(SubscriptionSpecs.byFilter(filter), pageable)

    @Transactional(readOnly = true)
    fun getUserActive(userId: Long, pageable: Pageable): Page<Subscription> =
        subscriptionRepository.findAll(SubscriptionSpecs.userActiveFilter(userId), pageable)

    @Transactional(readOnly = true)
    fun getById(id: Long): Subscription =
        subscriptionRepository.findById(id).orElseThrow { SubscriptionNotFoundException(id) }

    fun create (
        userId: Long,
        serviceName: String,
        tariffName: String,
        price: BigDecimal,
        startDate: Instant,
        endDate: Instant
    ) : Subscription {
        val subscription = Subscription(userId = userId,
            serviceName = serviceName,
            tariffName = tariffName,
            price = price,
            startDate = startDate,
            endDate = endDate)
        return subscriptionRepository.save(subscription)
    }
    fun pause(id: Long): Subscription = transition(id, PAUSED)

    fun cancel(id: Long): Subscription = transition(id, CANCELED)

    fun activate(id: Long): Subscription = transition(id, ACTIVE)

    fun renew(id: Long, newEndDate: Instant): Subscription {
        val subscription = getById(id)
        if (newEndDate.isBefore(subscription.endDate)) {
            throw IllegalRenewal(id, "newEndDate ($newEndDate) must be after current endDate (${subscription.endDate})")
        }
        if (subscription.status == CANCELED) {
            throw IllegalRenewal(id, "Cant renew canceled")
        }
        subscription.endDate = newEndDate
        if (subscription.status == EXPIRED) {
            subscription.status = ACTIVE
        }
        return subscription
    }

    private fun transition(id: Long, newStatus: Status) : Subscription {
        val subscription = getById(id)
        val oldStatus = subscription.status
        if (oldStatus == CANCELED) {
            throw IllegalStatusTransitionException(id, oldStatus, newStatus, "Cant do anything with canceled")
        }
        if (oldStatus == EXPIRED) {
            throw IllegalStatusTransitionException(id, oldStatus, newStatus, "Cant activate after ${subscription.endDate}, pls renew")
        }
        subscription.status = newStatus
        return subscription
    }

}