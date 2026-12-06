package br.edu.iftm.contextpriority.core

import java.time.LocalDateTime

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Testes dos filtros rápidos e da ordem da lista de pendências.
 */
class FilterTest {

    private val now = LocalDateTime.of(2026, 12, 9, 15, 0)

    private val tasks = listOf(
        sampleTask(id = 1, priority = Priority.HIGH),
        sampleTask(id = 2, priority = Priority.LOW, status = Status.InProgress),
        sampleTask(id = 3, priority = Priority.HIGH, status = Status.Done(now)),
        sampleTask(id = 4, priority = Priority.MEDIUM, status = Status.InProgress)
    )

    /**
     * Sem filtro todas as pendências aparecem.
     */
    @Test
    fun emptyFilterAcceptsEverything() {
        assertEquals(listOf(1L, 2L, 3L, 4L), tasks.filter(TaskFilter()::accepts).map { it.id })
    }

    /**
     * O filtro de status mantém só a etapa escolhida.
     */
    @Test
    fun stageFilterKeepsTheChosenStage() {
        assertEquals(listOf(2L, 4L), tasks.filter(TaskFilter(stage = Stage.IN_PROGRESS)::accepts).map { it.id })
    }

    /**
     * O filtro de prioridade mantém só o nível escolhido.
     */
    @Test
    fun priorityFilterKeepsTheChosenLevel() {
        assertEquals(listOf(1L, 3L), tasks.filter(TaskFilter(priority = Priority.HIGH)::accepts).map { it.id })
    }

    /**
     * Os dois filtros juntos exigem as duas condições.
     */
    @Test
    fun bothFiltersMustMatch() {
        val filter = TaskFilter(stage = Stage.PENDING, priority = Priority.HIGH)
        assertEquals(listOf(1L), tasks.filter(filter::accepts).map { it.id })
    }

    /**
     * Atrasadas vêm primeiro, depois as que vencem logo, as em dia e por fim as concluídas.
     */
    @Test
    fun orderFollowsUrgency() {
        val list = listOf(
            sampleTask(id = 1, deadline = now.plusDays(3)),
            sampleTask(id = 2, status = Status.Done(now)),
            sampleTask(id = 3, deadline = now.plusHours(2)),
            sampleTask(id = 4, deadline = now.minusHours(2))
        )
        assertEquals(listOf(4L, 3L, 1L, 2L), list.ordered().map { it.id })
    }

    /**
     * Com o mesmo alerta, vence antes quem tem o prazo mais cedo e, no empate, a prioridade mais alta.
     */
    @Test
    fun sameUrgencyIsOrderedByDeadlineThenPriority() {
        val deadline = now.plusDays(3)
        val list = listOf(
            sampleTask(id = 1, deadline = deadline, priority = Priority.LOW),
            sampleTask(id = 2, deadline = deadline, priority = Priority.HIGH),
            sampleTask(id = 3, deadline = now.plusDays(2), priority = Priority.LOW)
        )
        assertEquals(listOf(3L, 2L, 1L), list.ordered().map { it.id })
    }

    /**
     * As concluídas aparecem da conclusão mais recente para a mais antiga.
     */
    @Test
    fun doneTasksShowTheLatestFirst() {
        val list = listOf(
            sampleTask(id = 1, status = Status.Done(now.minusDays(2))),
            sampleTask(id = 2, status = Status.Done(now.minusHours(1)))
        )
        assertEquals(listOf(2L, 1L), list.ordered().map { it.id })
        assertEquals(now.minusHours(1), list[1].completedAt)
        assertEquals(null, sampleTask().completedAt)
    }
}
