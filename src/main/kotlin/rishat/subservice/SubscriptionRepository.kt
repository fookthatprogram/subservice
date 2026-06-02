package rishat.subservice

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant


interface SubscriptionRepository :
    JpaRepository<Subscription, Long>,
    JpaSpecificationExecutor<Subscription> {

    @Modifying
    @Query(
        """
          update Subscription s
           set s.status = rishat.subservice.Status.EXPIRED
         where s.status in (rishat.subservice.Status.ACTIVE, rishat.subservice.Status.PAUSED)
           and s.endDate < :now
            """
    )
    fun expire(@Param("now") now: Instant): Int
}

