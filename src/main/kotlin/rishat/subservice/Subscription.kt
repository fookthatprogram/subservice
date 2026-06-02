package rishat.subservice

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "subscriptions")
class Subscription(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long = 0,

    @Column(name = "user_id", nullable = false, updatable = false)
    val userId: Long = 0,

    @Column(name = "service_name", nullable = false, updatable = false)
    val serviceName: String = "",

    @Column(name = "tariff_name", nullable = false)
    var tariffName: String = "",

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    var price: BigDecimal = BigDecimal.ZERO,

    @Column(name = "start_date", nullable = false, updatable = false)
    val startDate: Instant = Instant.now(),

    @Column(name = "end_date", nullable = false)
    var endDate: Instant = Instant.now(),

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    var status: Status = Status.ACTIVE,
)