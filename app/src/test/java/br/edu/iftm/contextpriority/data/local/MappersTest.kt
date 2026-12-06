package br.edu.iftm.contextpriority.data.local

import br.edu.iftm.contextpriority.core.Capacities
import br.edu.iftm.contextpriority.core.Limit
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Status
import br.edu.iftm.contextpriority.core.Task
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.Title

import java.time.LocalDateTime
import java.time.ZoneId

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Testes da conversão entre as linhas do banco e o domínio.
 */
class MappersTest {

    private val zone = ZoneId.of("America/Sao_Paulo")

    private val task = Task(
        id = 9,
        title = checkNotNull(Title.parse("Trocar o filtro da água")),
        context = TaskContext.HOME_PERSONAL,
        priority = Priority.LOW,
        deadline = LocalDateTime.of(2026, 12, 12, 10, 30),
        status = Status.Done(LocalDateTime.of(2026, 12, 8, 19, 45)),
        createdAt = LocalDateTime.of(2026, 12, 1, 8, 0)
    )

    /**
     * Uma pendência salva e lida de volta continua igual.
     */
    @Test
    fun taskSurvivesTheRoundTrip() {
        assertEquals(task, task.toEntity("uid-1", zone).toTask(zone))
    }

    /**
     * A linha guarda o dono, os nomes dos valores e os instantes em milissegundos.
     */
    @Test
    fun entityStoresOwnerNamesAndInstants() {
        val entity = task.toEntity("uid-1", zone)
        assertEquals("uid-1", entity.ownerId)
        assertEquals("HOME_PERSONAL", entity.context)
        assertEquals("LOW", entity.priority)
        assertEquals("DONE", entity.stage)
        assertEquals(task.deadline.atZone(zone).toInstant().toEpochMilli(), entity.deadline)
        assertEquals(task.completedAt?.atZone(zone)?.toInstant()?.toEpochMilli(), entity.completedAt)
    }

    /**
     * Uma pendência aberta não guarda data de conclusão e volta aberta.
     */
    @Test
    fun openTaskHasNoCompletionTime() {
        val open = task.copy(status = Status.InProgress)
        val entity = open.toEntity("uid-1", zone)
        assertEquals(null, entity.completedAt)
        assertEquals(Status.InProgress, entity.toTask(zone).status)
        assertEquals(Status.Pending, open.copy(status = Status.Pending).toEntity("uid-1", zone).toTask(zone).status)
    }

    /**
     * Os limites salvos substituem os iniciais, e os contextos sem linha mantêm o valor inicial.
     */
    @Test
    fun savedLimitsReplaceTheDefaults() {
        val rows = listOf(CapacityEntity("uid-1", "URGENT", 5))
        val expected = Capacities.DEFAULT.with(TaskContext.URGENT, checkNotNull(Limit.of(5)))
        assertEquals(expected, rows.toCapacities())
        assertEquals(Capacities.DEFAULT, emptyList<CapacityEntity>().toCapacities())
    }

    /**
     * Um limite fora da faixa ou um contexto desconhecido no banco mantém o valor inicial.
     */
    @Test
    fun invalidSavedLimitsKeepTheDefaults() {
        val rows = listOf(CapacityEntity("uid-1", "URGENT", 0), CapacityEntity("uid-1", "UNKNOWN", 3))
        assertEquals(Capacities.DEFAULT, rows.toCapacities())
    }
}
