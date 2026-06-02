package rishat.subservice

import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import rishat.subservice.dto.CreateSubscriptionRequest
import rishat.subservice.dto.RenewSubscriptionRequest
import rishat.subservice.dto.SubscriptionFilter
import rishat.subservice.dto.SubscriptionResponse


@RestController
@RequestMapping("/subscriptions")
class SubscriptionController(private val subscriptionService: SubscriptionService) {
    @GetMapping
    @Operation(
        summary = "Получение списка подписок с фильтрацией и пагинацией"
    )
    fun getAll(
        @ParameterObject @ModelAttribute filter: SubscriptionFilter,
        @ParameterObject pageable: Pageable
    ): Page<SubscriptionResponse> =
        subscriptionService.getAll(filter, pageable).map(SubscriptionResponse::from)

    @GetMapping("/{id}")
    @Operation(summary = "Просмотр подписки по id")
    fun getById(@PathVariable id: Long): SubscriptionResponse =
        SubscriptionResponse.from(subscriptionService.getById(id))


    @GetMapping("/user/{userId}")
    @Operation(
        summary = "Получение списка активных подписок юзера с фильтрацией и пагинацией"
    )
    fun getUserActive(@PathVariable userId: Long, @ParameterObject pageable: Pageable): Page<SubscriptionResponse> =
        subscriptionService.getUserActive(userId, pageable).map(SubscriptionResponse::from)

    @PostMapping
    @Operation(
        summary = "Создание подписки"
    )
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody createSubscriptionRequest: CreateSubscriptionRequest): SubscriptionResponse =
        SubscriptionResponse.from(
            subscriptionService.create(
                userId = createSubscriptionRequest.userId!!,
                serviceName = createSubscriptionRequest.serviceName!!,
                tariffName = createSubscriptionRequest.tariffName!!,
                price = createSubscriptionRequest.price!!,
                startDate = createSubscriptionRequest.startDate!!,
                endDate = createSubscriptionRequest.endDate!!
            )
        )

    @Operation(
        summary = "Пауза подписки"
    )
    @PostMapping("/{id}/pause")
    fun pause(@PathVariable id: Long): SubscriptionResponse =
        SubscriptionResponse.from(subscriptionService.pause(id))

    @Operation(
        summary = "Активация подписки"
    )
    @PostMapping("/{id}/activate")
    fun activate(@PathVariable id: Long): SubscriptionResponse =
        SubscriptionResponse.from(subscriptionService.activate(id))

    @Operation(
        summary = "Отмена подписки"
    )
    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: Long): SubscriptionResponse =
        SubscriptionResponse.from(subscriptionService.cancel(id))

    @Operation(
        summary = "Продление подписки"
    )
    @PostMapping("/{id}/renew")
    fun renew(@PathVariable id: Long, @Valid @RequestBody request: RenewSubscriptionRequest): SubscriptionResponse =
        SubscriptionResponse.from(subscriptionService.renew(id, request.newEndDate!!))
}