package br.edu.iftm.contextpriority.core

import java.time.LocalDateTime

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Testes da validação do formulário de pendência.
 */
class DraftTest {

    private val now = LocalDateTime.of(2026, 12, 7, 9, 0)

    private val empty = Workload(emptyList(), Capacities.DEFAULT)

    private val valid = TaskDraft(
        title = "  Estudar para a prova ",
        context = TaskContext.STUDY_WORK,
        priority = Priority.HIGH,
        deadline = now.plusDays(2),
        stage = Stage.IN_PROGRESS
    )

    /**
     * Um rascunho completo vira uma entrada com o título já limpo.
     */
    @Test
    fun completeDraftIsAccepted() {
        val expected = TaskEntry(
            title = checkNotNull(Title.parse("Estudar para a prova")),
            context = TaskContext.STUDY_WORK,
            priority = Priority.HIGH,
            deadline = now.plusDays(2),
            stage = Stage.IN_PROGRESS
        )
        assertEquals(DraftCheck.Accepted(expected), valid.check(now, empty))
    }

    /**
     * Todos os campos que faltam aparecem juntos.
     */
    @Test
    fun everyMissingFieldIsReported() {
        val errors = setOf(DraftError.TITLE_EMPTY, DraftError.CONTEXT_MISSING, DraftError.DEADLINE_MISSING)
        assertEquals(DraftCheck.Rejected(errors), TaskDraft().check(now, empty))
    }

    /**
     * Um título longo demais é recusado.
     */
    @Test
    fun longTitleIsRejected() {
        val draft = valid.copy(title = "a".repeat(Title.MAX_LENGTH + 1))
        assertEquals(DraftCheck.Rejected(setOf(DraftError.TITLE_TOO_LONG)), draft.check(now, empty))
    }

    /**
     * Um prazo no passado ou no momento atual é recusado.
     */
    @Test
    fun deadlineMustBeInTheFuture() {
        val rejected = DraftCheck.Rejected(setOf(DraftError.DEADLINE_PAST))
        assertEquals(rejected, valid.copy(deadline = now.minusMinutes(1)).check(now, empty))
        assertEquals(rejected, valid.copy(deadline = now).check(now, empty))
    }

    /**
     * Editar uma pendência atrasada sem mexer no prazo é permitido.
     */
    @Test
    fun editingKeepsAnOverdueDeadline() {
        val overdue = sampleTask(deadline = now.minusDays(1))
        val draft = TaskDraft.of(overdue).copy(title = "Relatório revisado")
        val accepted = draft.check(now, Workload(listOf(overdue), Capacities.DEFAULT), overdue)
        assertEquals(DraftCheck.Accepted::class, accepted::class)
    }

    /**
     * Trocar o prazo de uma pendência atrasada por outro no passado é recusado.
     */
    @Test
    fun editingCannotMoveTheDeadlineToAnotherPastTime() {
        val overdue = sampleTask(deadline = now.minusDays(1))
        val draft = TaskDraft.of(overdue).copy(deadline = now.minusHours(2))
        val result = draft.check(now, Workload(listOf(overdue), Capacities.DEFAULT), overdue)
        assertEquals(DraftCheck.Rejected(setOf(DraftError.DEADLINE_PAST)), result)
    }

    /**
     * Um contexto cheio recusa uma pendência nova aberta, mas aceita uma já concluída.
     */
    @Test
    fun fullContextRejectsOnlyNewOpenTasks() {
        val full = Workload(
            listOf(sampleTask(id = 1, context = TaskContext.URGENT), sampleTask(id = 2, context = TaskContext.URGENT)),
            Capacities.DEFAULT
        )
        val urgent = valid.copy(context = TaskContext.URGENT)
        assertEquals(DraftCheck.Rejected(setOf(DraftError.CONTEXT_FULL)), urgent.check(now, full))
        assertEquals(DraftCheck.Accepted::class, urgent.copy(stage = Stage.DONE).check(now, full)::class)
    }

    /**
     * Editar uma ativa dentro do próprio contexto cheio é permitido, mas levá-la para outro contexto cheio não.
     */
    @Test
    fun editingInsideAFullContextIsAllowed() {
        val first = sampleTask(id = 1, context = TaskContext.URGENT)
        val other = sampleTask(id = 3, context = TaskContext.STUDY_WORK)
        val full = Workload(listOf(first, sampleTask(id = 2, context = TaskContext.URGENT), other), Capacities.DEFAULT)
        assertEquals(DraftCheck.Accepted::class, TaskDraft.of(first).check(now, full, first)::class)
        val moved = TaskDraft.of(other).copy(context = TaskContext.URGENT)
        assertEquals(DraftCheck.Rejected(setOf(DraftError.CONTEXT_FULL)), moved.check(now, full, other))
    }

    /**
     * Uma pendência nova começa na etapa escolhida e com o momento do cadastro.
     */
    @Test
    fun newEntryBecomesATask() {
        val entry = (valid.copy(stage = Stage.DONE).check(now, empty) as DraftCheck.Accepted).entry
        val task = entry.toTask(now)
        assertEquals(0L, task.id)
        assertEquals(Status.Done(now), task.status)
        assertEquals(now, task.createdAt)
        assertEquals(TaskContext.STUDY_WORK, task.context)
        assertEquals(Priority.HIGH, task.priority)
        assertEquals("Estudar para a prova", task.title.text)
    }

    /**
     * Salvar uma pendência sem mudanças devolve exatamente a mesma pendência.
     */
    @Test
    fun savingAnUnchangedTaskIsIdempotent() {
        val finished = sampleTask(id = 7, status = Status.Done(now.minusDays(1)))
        val workload = Workload(listOf(finished), Capacities.DEFAULT)
        val entry = (TaskDraft.of(finished).check(now, workload, finished) as DraftCheck.Accepted).entry
        assertEquals(finished, entry.toTask(now, finished))
    }

    /**
     * Concluir pela edição registra o momento atual como conclusão.
     */
    @Test
    fun finishingThroughTheEditorRecordsNow() {
        val open = sampleTask(id = 7)
        val workload = Workload(listOf(open), Capacities.DEFAULT)
        val draft = TaskDraft.of(open).copy(stage = Stage.DONE)
        val entry = (draft.check(now, workload, open) as DraftCheck.Accepted).entry
        val saved = entry.toTask(now, open)
        assertEquals(Status.Done(now), saved.status)
        assertEquals(7L, saved.id)
        assertEquals(open.createdAt, saved.createdAt)
    }
}
