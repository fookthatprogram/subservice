package rishat.subservice

import jakarta.transaction.Transactional
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class ExpireScheduler(private val subscriptionRepository: SubscriptionRepository) {
    @Scheduled(fixedRate = 10_000)
    @Transactional
    fun expire() = subscriptionRepository.expire(Instant.now())
}