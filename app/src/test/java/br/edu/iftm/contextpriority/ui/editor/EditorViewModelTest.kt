package br.edu.iftm.contextpriority.ui.editor

import br.edu.iftm.contextpriority.FakeCapacityStore
import br.edu.iftm.contextpriority.FakeTaskStore
import br.edu.iftm.contextpriority.FakeTime
import br.edu.iftm.contextpriority.MainDispatcherRule
import br.edu.iftm.contextpriority.core.DraftError
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Stage
import br.edu.iftm.contextpriority.core.Status
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.TaskDraft
import br.edu.iftm.contextpriority.task

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Testes do ViewModel do cadastro e da edição de pendências.
 */
class EditorViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val now = LocalDateTime.of(2026, 12, 9, 15, 0)

    private val store = FakeTaskStore(listOf(task(1, deadline = now.plusDays(1))))

    /**
     * Um cadastro novo começa vazio e não salva sem os campos obrigatórios.
     */
    @Test
    fun emptyDraftIsNotSaved() = runTest {
        val model = editor(null)
        assertTrue(model.state.value.isNew)
        model.save()
        val expected = setOf(DraftError.TITLE_EMPTY, DraftError.CONTEXT_MISSING, DraftError.DEADLINE_MISSING)
        assertEquals(expected, model.state.value.errors)
        assertEquals(1, store.tasks.value.size)
        assertFalse(model.state.value.closed)
    }

    /**
     * Um cadastro completo é salvo com o momento atual e fecha a tela.
     */
    @Test
    fun completeDraftIsSaved() = runTest {
        val model = editor(null)
        model.onTitleChange("Lavar a louça")
        model.onContextChange(TaskContext.HOME_PERSONAL)
        model.onPriorityChange(Priority.LOW)
        model.onStageChange(Stage.IN_PROGRESS)
        model.onDeadlineDateChange(LocalDate.of(2026, 12, 10))
        model.save()
        val saved = store.tasks.value.first { it.id == 2L }
        assertEquals("Lavar a louça", saved.title.text)
        assertEquals(TaskContext.HOME_PERSONAL, saved.context)
        assertEquals(Priority.LOW, saved.priority)
        assertEquals(Status.InProgress, saved.status)
        assertEquals(LocalDateTime.of(2026, 12, 10, 18, 0), saved.deadline)
        assertEquals(now, saved.createdAt)
        assertTrue(model.state.value.closed)
    }

    /**
     * A data escolhida mantém o horário já escolhido, e o horário mantém a data.
     */
    @Test
    fun dateAndTimeAreChosenSeparately() = runTest {
        val model = editor(null)
        model.onDeadlineTimeChange(LocalTime.of(9, 30))
        assertEquals(LocalDateTime.of(2026, 12, 9, 9, 30), model.state.value.draft.deadline)
        model.onDeadlineDateChange(LocalDate.of(2026, 12, 11))
        assertEquals(LocalDateTime.of(2026, 12, 11, 9, 30), model.state.value.draft.deadline)
        model.onDeadlineTimeChange(LocalTime.of(20, 0))
        assertEquals(LocalDateTime.of(2026, 12, 11, 20, 0), model.state.value.draft.deadline)
    }

    /**
     * Depois da primeira tentativa, cada edição revalida o formulário.
     */
    @Test
    fun editsAfterTheFirstAttemptRevalidate() = runTest {
        val model = editor(null)
        model.onTitleChange("Comprar pão")
        assertEquals(emptySet<DraftError>(), model.state.value.errors)
        model.save()
        model.onContextChange(TaskContext.URGENT)
        assertEquals(setOf(DraftError.DEADLINE_MISSING), model.state.value.errors)
    }

    /**
     * A edição abre com os dados da pendência e salva no mesmo identificador.
     */
    @Test
    fun editingLoadsAndKeepsTheTask() = runTest {
        val model = editor(1)
        assertFalse(model.state.value.isNew)
        assertEquals(TaskDraft.of(store.tasks.value.first()), model.state.value.draft)
        model.onTitleChange("Relatório final")
        model.save()
        assertEquals(listOf(1L), store.tasks.value.map { it.id })
        assertEquals("Relatório final", store.tasks.value.first().title.text)
    }

    /**
     * Um contexto cheio recusa a pendência nova, e a ocupação de cada contexto fica visível.
     */
    @Test
    fun fullContextIsReported() = runTest {
        store.save(task(0, context = TaskContext.URGENT))
        store.save(task(0, context = TaskContext.URGENT))
        val model = editor(null)
        assertEquals(listOf(1, 0, 2), model.state.value.loads.map { it.active })
        model.onTitleChange("Consertar o chuveiro")
        model.onContextChange(TaskContext.URGENT)
        model.onDeadlineDateChange(LocalDate.of(2026, 12, 10))
        model.save()
        assertEquals(setOf(DraftError.CONTEXT_FULL), model.state.value.errors)
        assertEquals(3, store.tasks.value.size)
    }

    /**
     * Apagar remove a pendência em edição e fecha a tela.
     */
    @Test
    fun deleteRemovesTheTask() = runTest {
        val model = editor(1)
        model.delete()
        assertEquals(emptyList<Long>(), store.tasks.value.map { it.id })
        assertTrue(model.state.value.closed)
    }

    /**
     * Cria o ViewModel e começa a observar o estado, como a tela faria.
     *
     * @param taskId pendência em edição, ou null para um cadastro novo.
     * @return o ViewModel pronto.
     */
    private fun TestScope.editor(taskId: Long?): EditorViewModel {
        val model = EditorViewModel(store, FakeCapacityStore(), FakeTime(now), taskId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        return model
    }
}
