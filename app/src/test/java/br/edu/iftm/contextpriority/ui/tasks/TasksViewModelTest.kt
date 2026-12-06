package br.edu.iftm.contextpriority.ui.tasks

import br.edu.iftm.contextpriority.FakeCapacityStore
import br.edu.iftm.contextpriority.FakeTaskStore
import br.edu.iftm.contextpriority.FakeTime
import br.edu.iftm.contextpriority.MainDispatcherRule
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Stage
import br.edu.iftm.contextpriority.core.Status
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.TaskFilter
import br.edu.iftm.contextpriority.task

import java.time.LocalDateTime

import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/**
 * Testes do ViewModel da lista de pendências.
 */
class TasksViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val now = LocalDateTime.of(2026, 12, 9, 15, 0)

    private val store = FakeTaskStore(
        listOf(
            task(1, deadline = now.plusDays(3), priority = Priority.HIGH),
            task(2, deadline = now.minusHours(1), status = Status.InProgress),
            task(3, status = Status.Done(now.minusDays(1)), priority = Priority.HIGH)
        )
    )

    /**
     * Sem filtro a lista traz tudo, na ordem de exibição.
     */
    @Test
    fun listsEveryTaskInDisplayOrder() = runTest {
        val model = model()
        assertEquals(listOf(2L, 1L, 3L), model.state.value.items.map { it.id })
        assertEquals(TaskFilter(), model.state.value.filter)
    }

    /**
     * Os filtros de status e prioridade se combinam, e tocar de novo no mesmo filtro o desliga.
     */
    @Test
    fun filtersCombineAndToggle() = runTest {
        val model = model()
        model.toggleStage(Stage.DONE)
        assertEquals(listOf(3L), model.state.value.items.map { it.id })
        model.toggleStage(Stage.DONE)
        model.togglePriority(Priority.HIGH)
        assertEquals(listOf(1L, 3L), model.state.value.items.map { it.id })
        model.toggleStage(Stage.PENDING)
        assertEquals(listOf(1L), model.state.value.items.map { it.id })
    }

    /**
     * O toque rápido leva a pendência para a próxima etapa.
     */
    @Test
    fun advanceMovesToTheNextStage() = runTest {
        val model = model()
        model.advance(store.tasks.value.first { it.id == 1L })
        assertEquals(Status.InProgress, store.tasks.value.first { it.id == 1L }.status)
        model.advance(store.tasks.value.first { it.id == 2L })
        assertEquals(Status.Done(now), store.tasks.value.first { it.id == 2L }.status)
    }

    /**
     * Reabrir uma concluída num contexto cheio é bloqueado e avisado, até o aviso ser dispensado.
     */
    @Test
    fun reopeningIntoAFullContextIsBlocked() = runTest {
        store.save(task(4))
        val model = model()
        model.advance(store.tasks.value.first { it.id == 3L })
        assertEquals(TaskContext.STUDY_WORK, model.state.value.blocked)
        assertEquals(Status.Done(now.minusDays(1)), store.tasks.value.first { it.id == 3L }.status)
        model.dismissBlocked()
        assertNull(model.state.value.blocked)
    }

    /**
     * Apagar remove a pendência da lista.
     */
    @Test
    fun deleteRemovesTheTask() = runTest {
        val model = model()
        model.delete(store.tasks.value.first { it.id == 2L })
        assertEquals(listOf(1L, 3L), model.state.value.items.map { it.id })
    }

    /**
     * Cria o ViewModel e começa a observar o estado, como a tela faria.
     *
     * @return o ViewModel pronto.
     */
    private fun TestScope.model(): TasksViewModel {
        val model = TasksViewModel(store, FakeCapacityStore(), FakeTime(now))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        return model
    }
}
