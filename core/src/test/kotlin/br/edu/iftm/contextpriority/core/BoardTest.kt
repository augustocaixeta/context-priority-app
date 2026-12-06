package br.edu.iftm.contextpriority.core

import java.time.LocalDateTime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Testes da carga de cada contexto e do resumo global do painel.
 */
class BoardTest {

    private val now = LocalDateTime.of(2026, 12, 9, 15, 0)

    private val study = listOf(
        sampleTask(id = 1, status = Status.Done(now.minusDays(1))),
        sampleTask(id = 2, deadline = now.minusHours(1)),
        sampleTask(id = 3, deadline = now.plusHours(3), status = Status.InProgress),
        sampleTask(id = 4, deadline = now.plusDays(4))
    )

    private val home = sampleTask(id = 5, context = TaskContext.HOME_PERSONAL, deadline = now.plusDays(1).plusHours(1))

    private val workload = Workload(study + home, Capacities.DEFAULT)

    /**
     * A carga de um contexto conta só as pendências dele, com progresso, vagas e alertas.
     */
    @Test
    fun loadCountsTheTasksOfItsContext() {
        val load = workload.loadOf(TaskContext.STUDY_WORK, now)
        assertEquals(4, load.total)
        assertEquals(1, load.done)
        assertEquals(3, load.active)
        assertEquals(1, load.overdue)
        assertEquals(1, load.dueSoon)
        assertEquals(25, load.percentDone)
        assertEquals(3, load.limit.value)
        assertTrue(load.isFull)
    }

    /**
     * Um contexto sem pendências tem progresso zero e vagas livres.
     */
    @Test
    fun emptyContextHasNoProgress() {
        val load = workload.loadOf(TaskContext.URGENT, now)
        assertEquals(0, load.total)
        assertEquals(0, load.percentDone)
        assertFalse(load.isFull)
    }

    /**
     * O painel mostra todos os contextos, sempre na mesma ordem.
     */
    @Test
    fun loadsCoverEveryContextInOrder() {
        assertEquals(TaskContext.entries.toList(), workload.loads(now).map { it.context })
        assertEquals(listOf(4, 1, 0), workload.loads(now).map { it.total })
    }

    /**
     * O resumo conta as abertas, as concluídas desde segunda-feira e a taxa de resolução.
     */
    @Test
    fun summaryCountsOpenWeeklyDoneAndResolution() {
        val monday = LocalDateTime.of(2026, 12, 7, 0, 0)
        val tasks = listOf(
            sampleTask(id = 1, status = Status.Done(monday)),
            sampleTask(id = 2, status = Status.Done(monday.minusMinutes(1))),
            sampleTask(id = 3, status = Status.Done(now)),
            sampleTask(id = 4),
            sampleTask(id = 5, status = Status.InProgress)
        )
        assertEquals(Summary(open = 2, doneThisWeek = 2, resolutionRate = 60), Workload(tasks, Capacities.DEFAULT).summary(now))
    }

    /**
     * A taxa de resolução é arredondada e vale zero sem pendências.
     */
    @Test
    fun resolutionRateIsRounded() {
        val done = Status.Done(now)
        val third = listOf(sampleTask(id = 1, status = done), sampleTask(id = 2), sampleTask(id = 3))
        val twoThirds = listOf(sampleTask(id = 1, status = done), sampleTask(id = 2, status = done), sampleTask(id = 3))
        assertEquals(33, Workload(third, Capacities.DEFAULT).summary(now).resolutionRate)
        assertEquals(67, Workload(twoThirds, Capacities.DEFAULT).summary(now).resolutionRate)
        assertEquals(0, Workload(emptyList(), Capacities.DEFAULT).summary(now).resolutionRate)
    }

    /**
     * A semana começa na segunda-feira à meia-noite.
     */
    @Test
    fun weekStartsOnMondayAtMidnight() {
        assertEquals(LocalDateTime.of(2026, 12, 7, 0, 0), startOfWeek(now))
        assertEquals(LocalDateTime.of(2026, 12, 7, 0, 0), startOfWeek(LocalDateTime.of(2026, 12, 7, 0, 0)))
        assertEquals(LocalDateTime.of(2026, 12, 7, 0, 0), startOfWeek(LocalDateTime.of(2026, 12, 13, 23, 59)))
    }

    /**
     * A lista de atenção traz só as atrasadas e as que vencem logo, das mais graves para as menos.
     */
    @Test
    fun attentionListsOverdueThenDueSoon() {
        assertEquals(listOf(2L, 3L), workload.attention(now).map { it.id })
    }
}
