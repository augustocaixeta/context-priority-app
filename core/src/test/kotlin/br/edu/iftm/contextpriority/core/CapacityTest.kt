package br.edu.iftm.contextpriority.core

import java.time.LocalDateTime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Testes do limite de pendências ativas por contexto.
 */
class CapacityTest {

    private val now = LocalDateTime.of(2026, 12, 7, 9, 0)

    private val done = Status.Done(now)

    /**
     * Os limites iniciais seguem o exemplo da atividade: 3 em estudos e trabalho, 4 em casa e 2 em urgências.
     */
    @Test
    fun defaultLimitsFollowTheSuggestedValues() {
        val capacities = Capacities.DEFAULT
        assertEquals(3, capacities.limitOf(TaskContext.STUDY_WORK).value)
        assertEquals(4, capacities.limitOf(TaskContext.HOME_PERSONAL).value)
        assertEquals(2, capacities.limitOf(TaskContext.URGENT).value)
    }

    /**
     * Um limite fica entre o mínimo e o máximo, e os passos param nas pontas.
     */
    @Test
    fun limitStaysWithinRange() {
        assertNull(Limit.of(Limit.MIN - 1))
        assertNull(Limit.of(Limit.MAX + 1))
        assertEquals(Limit.MIN, Limit.of(Limit.MIN)?.value)
        assertEquals(Limit.MAX, Limit.of(Limit.MAX)?.value)
        assertNull(Limit.of(Limit.MAX)?.next())
        assertNull(Limit.of(Limit.MIN)?.previous())
        assertEquals(5, Limit.of(4)?.next()?.value)
        assertEquals(3, Limit.of(4)?.previous()?.value)
    }

    /**
     * Trocar o limite de um contexto mantém os outros.
     */
    @Test
    fun changingOneContextKeepsTheOthers() {
        val changed = Capacities.DEFAULT.with(TaskContext.URGENT, checkNotNull(Limit.of(5)))
        assertEquals(5, changed.limitOf(TaskContext.URGENT).value)
        assertEquals(3, changed.limitOf(TaskContext.STUDY_WORK).value)
        assertEquals(4, changed.limitOf(TaskContext.HOME_PERSONAL).value)
        val study = Capacities.DEFAULT.with(TaskContext.STUDY_WORK, checkNotNull(Limit.of(1)))
        assertEquals(1, study.limitOf(TaskContext.STUDY_WORK).value)
        val home = Capacities.DEFAULT.with(TaskContext.HOME_PERSONAL, checkNotNull(Limit.of(6)))
        assertEquals(6, home.limitOf(TaskContext.HOME_PERSONAL).value)
    }

    /**
     * Só pendências abertas do mesmo contexto ocupam vaga.
     */
    @Test
    fun onlyOpenTasksOfTheContextAreActive() {
        val workload = Workload(
            listOf(
                sampleTask(id = 1),
                sampleTask(id = 2, status = Status.InProgress),
                sampleTask(id = 3, status = done),
                sampleTask(id = 4, context = TaskContext.URGENT)
            ),
            Capacities.DEFAULT
        )
        assertEquals(2, workload.activeIn(TaskContext.STUDY_WORK))
        assertEquals(1, workload.activeIn(TaskContext.URGENT))
        assertEquals(0, workload.activeIn(TaskContext.HOME_PERSONAL))
        assertTrue(workload.hasRoomIn(TaskContext.STUDY_WORK))
    }

    /**
     * Um contexto com tantas ativas quanto o limite não tem vaga.
     */
    @Test
    fun contextAtTheLimitHasNoRoom() {
        val workload = Workload(
            listOf(sampleTask(id = 1, context = TaskContext.URGENT), sampleTask(id = 2, context = TaskContext.URGENT)),
            Capacities.DEFAULT
        )
        assertFalse(workload.hasRoomIn(TaskContext.URGENT))
    }

    /**
     * Reabrir uma concluída num contexto cheio é bloqueado, mas concluir e começar uma aberta não.
     */
    @Test
    fun onlyReopeningNeedsRoom() {
        val finished = sampleTask(id = 3, context = TaskContext.URGENT, status = done)
        val open = sampleTask(id = 1, context = TaskContext.URGENT)
        val workload = Workload(
            listOf(open, sampleTask(id = 2, context = TaskContext.URGENT), finished),
            Capacities.DEFAULT
        )
        assertFalse(workload.canMove(finished, Stage.PENDING))
        assertTrue(workload.canMove(open, Stage.IN_PROGRESS))
        assertTrue(workload.canMove(open, Stage.DONE))
        assertTrue(workload.canMove(finished, Stage.DONE))
    }

    /**
     * Reabrir uma concluída num contexto com vaga é permitido.
     */
    @Test
    fun reopeningWithRoomIsAllowed() {
        val finished = sampleTask(id = 3, status = done)
        val workload = Workload(listOf(finished), Capacities.DEFAULT)
        assertTrue(workload.canMove(finished, Stage.IN_PROGRESS))
    }
}
