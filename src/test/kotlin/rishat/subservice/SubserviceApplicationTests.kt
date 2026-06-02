package rishat.subservice

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import rishat.subservice.exception.IllegalRenewal
import rishat.subservice.exception.IllegalStatusTransitionException
import rishat.subservice.exception.SubscriptionNotFoundException
import java.math.BigDecimal
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Optional

class SubscriptionApplicationTest {

    private val repo: SubscriptionRepository = mockk(relaxed = true)
    private val service = SubscriptionService(repo)

    private fun sub(
        id: Long = 1L,
        status: Status = Status.ACTIVE,
        endDate: Instant = Instant.now().plus(30, ChronoUnit.DAYS)
    ) = Subscription(
        id = id,
        userId = 67L,
        serviceName = "slop service",
        tariffName = "roskoshnyy maksimum",
        price = BigDecimal("13.37"),
        startDate = Instant.now().minus(1, ChronoUnit.DAYS),
        endDate = endDate,
        status = status,
    )


    @Test
    fun `getById returns subscription when found`() {
        val s = sub()
        every { repo.findById(1L) } returns Optional.of(s)

        assertSame(s, service.getById(1L))
    }

    @Test
    fun `getById throws when not found`() {
        every { repo.findById(99L) } returns Optional.empty()

        assertThrows(SubscriptionNotFoundException::class.java) { service.getById(99L) }
    }


    @Test
    fun `create saves subscription with given fields`() {
        val captured = slot<Subscription>()
        every { repo.save(capture(captured)) } answers { captured.captured.also { it.id = 1L } }

        val start = Instant.parse("2026-01-01T00:00:00Z")
        val end = Instant.parse("2026-02-01T00:00:00Z")

        val result = service.create(
            userId = 42L,
            serviceName = "slop",
            tariffName = "premium",
            price = BigDecimal("1.26"),
            startDate = start,
            endDate = end,
        )

        verify(exactly = 1) { repo.save(any()) }
        assertEquals(42L, result.userId)
        assertEquals("slop", result.serviceName)
        assertEquals("premium", result.tariffName)
        assertEquals(BigDecimal("1.26"), result.price)
        assertEquals(start, result.startDate)
        assertEquals(end, result.endDate)
        assertEquals(Status.ACTIVE, result.status)
    }

    @Test
    fun `pause changes status from ACTIVE to PAUSED`() {
        val s = sub(status = Status.ACTIVE)
        every { repo.findById(1L) } returns Optional.of(s)

        val result = service.pause(1L)

        assertEquals(Status.PAUSED, result.status)
    }

    @Test
    fun `activate changes status from PAUSED to ACTIVE`() {
        val s = sub(status = Status.PAUSED)
        every { repo.findById(1L) } returns Optional.of(s)

        val result = service.activate(1L)

        assertEquals(Status.ACTIVE, result.status)
    }

    @Test
    fun `cancel changes status to CANCELED`() {
        val s = sub(status = Status.ACTIVE)
        every { repo.findById(1L) } returns Optional.of(s)

        val result = service.cancel(1L)

        assertEquals(Status.CANCELED, result.status)
    }

    @Test
    fun `transition from CANCELED is forbidden`() {
        val s = sub(status = Status.CANCELED)
        every { repo.findById(1L) } returns Optional.of(s)

        assertThrows(IllegalStatusTransitionException::class.java) { service.pause(1L) }
        assertThrows(IllegalStatusTransitionException::class.java) { service.activate(1L) }
        assertThrows(IllegalStatusTransitionException::class.java) { service.cancel(1L) }
    }

    @Test
    fun `transition from EXPIRED is forbidden - renew required`() {
        val s = sub(status = Status.EXPIRED)
        every { repo.findById(1L) } returns Optional.of(s)

        assertThrows(IllegalStatusTransitionException::class.java) { service.activate(1L) }
    }

    @Test
    fun `renew extends endDate for ACTIVE subscription`() {
        val currentEnd = Instant.parse("2020-02-01T00:00:00Z")
        val newEnd = Instant.parse("2020-03-01T00:00:00Z")
        val s = sub(status = Status.ACTIVE, endDate = currentEnd)
        every { repo.findById(1L) } returns Optional.of(s)

        val result = service.renew(1L, newEnd)

        assertEquals(newEnd, result.endDate)
        assertEquals(Status.ACTIVE, result.status)
    }

    @Test
    fun `renew of EXPIRED subscription reactivates it`() {
        val currentEnd = Instant.parse("2020-02-01T00:00:00Z")
        val newEnd = Instant.parse("2020-03-01T00:00:00Z")
        val s = sub(status = Status.EXPIRED, endDate = currentEnd)
        every { repo.findById(1L) } returns Optional.of(s)

        val result = service.renew(1L, newEnd)

        assertEquals(newEnd, result.endDate)
        assertEquals(Status.ACTIVE, result.status)
    }

    @Test
    fun `renew with newEndDate before current endDate throws`() {
        val currentEnd = Instant.parse("2020-03-01T00:00:00Z")
        val newEnd = Instant.parse("2020-02-01T00:00:00Z")
        val s = sub(status = Status.ACTIVE, endDate = currentEnd)
        every { repo.findById(1L) } returns Optional.of(s)

        assertThrows(IllegalRenewal::class.java) { service.renew(1L, newEnd) }
    }

    @Test
    fun `renew of CANCELED subscription throws`() {
        val currentEnd = Instant.parse("2020-02-01T00:00:00Z")
        val newEnd = Instant.parse("2020-03-01T00:00:00Z")
        val s = sub(status = Status.CANCELED, endDate = currentEnd)
        every { repo.findById(1L) } returns Optional.of(s)

        assertThrows(IllegalRenewal::class.java) { service.renew(1L, newEnd) }
    }
}