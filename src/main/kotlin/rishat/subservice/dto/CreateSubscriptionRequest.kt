package rishat.subservice.dto

import com.fasterxml.jackson.annotation.JsonIgnore
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.Instant

@Schema(description = "Запрос на создание подписки")
data class CreateSubscriptionRequest(

    @field:NotNull
    @field:Positive
    @field:Schema(description = "ID пользователя", example = "1001", requiredMode = Schema.RequiredMode.REQUIRED)
    val userId: Long?,

    @field:NotBlank
    @field:Schema(description = "Название сервиса", example = "OKKO", requiredMode = Schema.RequiredMode.REQUIRED)
    val serviceName: String?,

    @field:NotBlank
    @field:Schema(description = "Название тарифа", example = "Free", requiredMode = Schema.RequiredMode.REQUIRED)
    val tariffName: String?,

    @field:NotNull
    @field:DecimalMin(value = "0")
    @field:Schema(description = "Стоимость подписки", example = "0.00", requiredMode = Schema.RequiredMode.REQUIRED)
    val price: BigDecimal?,

    @field:NotNull
    @field:Schema(
        description = "Дата начала действия",
        example = "2026-05-16T00:00:00Z",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    val startDate: Instant?,

    @field:NotNull
    @field:Schema(
        description = "Дата окончания (должна быть позже startDate)",
        example = "2026-06-16T00:00:00Z",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    val endDate: Instant?,
) {
    @JsonIgnore
    @AssertTrue(message = "endDate must be after startDate")
    fun isDateRangeValid(): Boolean {
        val s = startDate ?: return true
        val e = endDate ?: return true
        return e.isAfter(s)
    }
}