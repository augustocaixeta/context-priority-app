package br.edu.iftm.contextpriority.core

import java.time.LocalDateTime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * Testes do título, do status e das mudanças de etapa de uma pendência.
 */
class TaskTest {

    private val now = LocalDateTime.of(2026, 12, 7, 9, 0)

    /**
     * O título guarda o texto sem os espaços das pontas.
     */
    @Test
    fun titleKeepsTheTextWithoutSurroundingSpaces() {
        assertEquals("Pagar boleto", Title.parse("  Pagar boleto ")?.text)
    }

    /**
     * Um título em branco não existe.
     */
    @Test
    fun blankTitleIsRejected() {
        assertNull(Title.parse("   "))
        assertEquals(DraftError.TITLE_EMPTY, Title.problemWith("   "))
    }

    /**
     * O título aceita até o limite de caracteres e recusa o que passa dele.
     */
    @Test
    fun titleAcceptsUpToTheLimit() {
        val atLimit = "a".repeat(Title.MAX_LENGTH)
        assertEquals(atLimit, Title.parse(atLimit)?.text)
        assertNull(Title.parse(atLimit + "a"))
        assertEquals(DraftError.TITLE_TOO_LONG, Title.problemWith(atLimit + "a"))
    }

    /**
     * Concluir uma pendência registra o momento da conclusão.
     */
    @Test
    fun movingToDoneRecordsTheCompletionTime() {
        val done = sampleTask().movedTo(Stage.DONE, now)
        assertEquals(Status.Done(now), done.status)
        assertEquals(Stage.DONE, done.status.stage)
    }

    /**
     * Reabrir uma pendência concluída apaga o momento da conclusão.
     */
    @Test
    fun reopeningClearsTheCompletionTime() {
        val reopened = sampleTask(status = Status.Done(now)).movedTo(Stage.IN_PROGRESS, now.plusHours(1))
        assertEquals(Status.InProgress, reopened.status)
    }

    /**
     * Mover para a etapa atual não muda nada, nem o momento da conclusão.
     */
    @Test
    fun movingToTheCurrentStageKeepsTheTask() {
        val done = sampleTask(status = Status.Done(now))
        assertSame(done, done.movedTo(Stage.DONE, now.plusDays(1)))
    }

    /**
     * Cada etapa escolhida vira o status correspondente.
     */
    @Test
    fun everyStageBecomesItsStatus() {
        assertEquals(Status.Pending, statusFor(Stage.PENDING, now))
        assertEquals(Status.InProgress, statusFor(Stage.IN_PROGRESS, now))
        assertEquals(Status.Done(now), statusFor(Stage.DONE, now))
    }

    /**
     * O toque rápido avança de pendente para em andamento, depois para concluída, e reabre a concluída.
     */
    @Test
    fun nextStageCyclesThroughTheStages() {
        assertEquals(Stage.IN_PROGRESS, Stage.PENDING.next())
        assertEquals(Stage.DONE, Stage.IN_PROGRESS.next())
        assertEquals(Stage.PENDING, Stage.DONE.next())
    }
}
