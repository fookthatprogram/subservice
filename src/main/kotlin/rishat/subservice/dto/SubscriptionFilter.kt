package rishat.subservice.dto

import io.swagger.v3.oas.annotations.media.Schema
import rishat.subservice.Status
import java.time.Instant

@Schema(description = "Фильтр для выборки подписок. Все поля опциональны.")
data class SubscriptionFilter(

    @field:Schema(description = "Фильтр по пользователю", example = "1001")
    val userId: Long? = null,

    @field:Schema(description = "Точное совпадение по названию сервиса", example = "Kinopoisk")
    val serviceName: String? = null,

    @field:Schema(description = "Фильтр по статусу подписки")
    val status: Status? = null,

    @field:Schema(description = "Нижняя граница startDate (включительно)", example = "2010-01-01T00:00:00Z")
    val startDateFrom: Instant? = null,

    @field:Schema(description = "Верхняя граница startDate (включительно)", example = "2077-12-31T23:59:59Z")
    val startDateTo: Instant? = null,

    @field:Schema(description = "Нижняя граница endDate (включительно)", example = "2026-01-01T00:00:00Z")
    val endDateFrom: Instant? = null,

    @field:Schema(description = "Верхняя граница endDate (включительно)", example = "2027-01-01T00:00:00Z")
    val endDateTo: Instant? = null,
)