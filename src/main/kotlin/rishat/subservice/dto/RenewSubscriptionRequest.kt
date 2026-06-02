package rishat.subservice.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Future
import jakarta.validation.constraints.NotNull
import java.time.Instant

@Schema(description = "Запрос на продление подписки")
data class RenewSubscriptionRequest(
    @field:NotNull
    @field:Future
    @field:Schema(
        description = "Новая дата окончания. Должна быть в будущем и позже текущего endDate.",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    val newEndDate: Instant?,
)