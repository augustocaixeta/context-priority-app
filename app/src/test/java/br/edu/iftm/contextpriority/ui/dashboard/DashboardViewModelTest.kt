package br.edu.iftm.contextpriority.ui.dashboard

import br.edu.iftm.contextpriority.FakeCapacityStore
import br.edu.iftm.contextpriority.FakeTaskStore
import br.edu.iftm.contextpriority.FakeTime
import br.edu.iftm.contextpriority.MainDispatcherRule
import br.edu.iftm.contextpriority.core.Status
import br.edu.iftm.contextpriority.core.Summary
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.task

import java.time.LocalDateTime

import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Testes do ViewModel do painel.
 */
class DashboardViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val now = LocalDateTime.of(2026, 12, 9, 15, 0)

    private val time = FakeTime(now)

    private val store = FakeTaskStore(
        listOf(
            task(1, status = Status.Done(now.minusHours(2))),
            task(2, deadline = now.plusHours(2)),
            task(3, context = TaskContext.URGENT, deadline = now.plusDays(3))
        )
    )

    /**
     * O painel mostra o nome, o resumo, a carga de cada contexto e a lista de atenção.
     */
    @Test
    fun showsSummaryLoadsAndAttention() = runTest {
        val model = DashboardViewModel(store, FakeCapacityStore(), time, "Ana")
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        val state = model.state.value
        assertEquals("Ana", state.name)
        assertEquals(Summary(open = 2, doneThisWeek = 1, resolutionRate = 33), state.summary)
        assertEquals(listOf(2, 0, 1), state.loads.map { it.total })
        assertEquals(listOf(2L), state.attention.map { it.id })
        assertEquals(false, state.loading)
    }

    /**
     * Os alertas acompanham o relógio sem nenhuma ação do usuário.
     */
    @Test
    fun alertsFollowTheClock() = runTest {
        val model = DashboardViewModel(store, FakeCapacityStore(), time, "Ana")
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        assertEquals(0, model.state.value.loads.first().overdue)
        time.ticks.value = now.plusHours(3)
        assertEquals(1, model.state.value.loads.first().overdue)
        assertEquals(now.plusHours(3), model.state.value.now)
    }

    /**
     * Uma pendência salva em outra tela aparece no painel na hora.
     */
    @Test
    fun newTasksShowUpRightAway() = runTest {
        val model = DashboardViewModel(store, FakeCapacityStore(), time, "Ana")
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        store.save(task(0, context = TaskContext.HOME_PERSONAL))
        assertEquals(listOf(2, 1, 1), model.state.value.loads.map { it.total })
    }
}
