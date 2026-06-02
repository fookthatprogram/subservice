package rishat.subservice.dto

import io.swagger.v3.oas.annotations.media.Schema
import rishat.subservice.Status
import rishat.subservice.Subscription
import java.math.BigDecimal
import java.time.Instant

@Schema(description = "Подписка")
data class SubscriptionResponse(
    @field:Schema(description = "ID подписки", example = "8080")
    val id: Long,

    @field:Schema(description = "ID пользователя", example = "67")
    val userId: Long,

    @field:Schema(description = "Название сервиса", example = "Kinopoisk")
    val serviceName: String,

    @field:Schema(description = "Название тарифа", example = "Max")
    val tariffName: String,

    @field:Schema(description = "Стоимость подписки", example = "499.00")
    val price: BigDecimal,

    @field:Schema(description = "Дата начала действия", example = "2026-05-16T00:00:00Z")
    val startDate: Instant,

    @field:Schema(description = "Дата окончания действия", example = "2026-06-16T00:00:00Z")
    val endDate: Instant,

    @field:Schema(description = "Текущий статус подписки", example = "ACTIVE")
    val status: Status,
) {
    companion object {
        fun from(s: Subscription) = SubscriptionResponse(
            id = s.id,
            userId = s.userId,
            serviceName = s.serviceName,
            tariffName = s.tariffName,
            price = s.price,
            startDate = s.startDate,
            endDate = s.endDate,
            status = s.status,
        )
    }
}