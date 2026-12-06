package br.edu.iftm.contextpriority.ui.capacity

import br.edu.iftm.contextpriority.FakeCapacityStore
import br.edu.iftm.contextpriority.FakeTaskStore
import br.edu.iftm.contextpriority.FakeTime
import br.edu.iftm.contextpriority.MainDispatcherRule
import br.edu.iftm.contextpriority.core.Limit
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.data.Account
import br.edu.iftm.contextpriority.data.AuthGateway
import br.edu.iftm.contextpriority.task

import java.time.LocalDateTime

import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Testes do ViewModel da tela de capacidade.
 */
class CapacityViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val capacities = FakeCapacityStore()

    private val gateway = SessionGateway()

    /**
     * A tela mostra o limite e as ativas de cada contexto, com o nome da conta.
     */
    @Test
    fun showsLimitsAndActiveTasks() = runTest {
        val model = model()
        assertEquals(listOf(3, 4, 2), model.state.value.loads.map { it.limit.value })
        assertEquals(listOf(1, 0, 0), model.state.value.loads.map { it.active })
        assertEquals("Ana", model.state.value.name)
    }

    /**
     * Aumentar e diminuir mudam o limite uma unidade, sem passar das pontas.
     */
    @Test
    fun stepsStopAtTheBounds() = runTest {
        val model = model()
        model.increase(TaskContext.URGENT)
        assertEquals(3, capacities.capacities.value.limitOf(TaskContext.URGENT).value)
        model.decrease(TaskContext.STUDY_WORK)
        assertEquals(2, capacities.capacities.value.limitOf(TaskContext.STUDY_WORK).value)
        capacities.set(TaskContext.HOME_PERSONAL, checkNotNull(Limit.of(Limit.MAX)))
        model.increase(TaskContext.HOME_PERSONAL)
        assertEquals(Limit.MAX, capacities.capacities.value.limitOf(TaskContext.HOME_PERSONAL).value)
        capacities.set(TaskContext.URGENT, checkNotNull(Limit.of(Limit.MIN)))
        model.decrease(TaskContext.URGENT)
        assertEquals(Limit.MIN, capacities.capacities.value.limitOf(TaskContext.URGENT).value)
    }

    /**
     * Sair encerra a sessão e avisa a tela.
     */
    @Test
    fun signOutEndsTheSession() = runTest {
        val model = model()
        model.signOut()
        assertTrue(gateway.signedOut)
        assertTrue(model.state.value.signedOut)
    }

    /**
     * Cria o ViewModel e começa a observar o estado, como a tela faria.
     *
     * @return o ViewModel pronto.
     */
    private fun TestScope.model(): CapacityViewModel {
        val tasks = FakeTaskStore(listOf(task(1)))
        val model = CapacityViewModel(tasks, capacities, FakeTime(LocalDateTime.of(2026, 12, 9, 15, 0)), gateway, "Ana")
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        return model
    }

    /**
     * Gateway que só registra a saída.
     */
    private class SessionGateway : AuthGateway {

        var signedOut = false

        override val current: Account? = Account("uid-1", "Ana")

        override val isConfigured: Boolean = true

        /**
         * Não usado nesta tela.
         *
         * @param email e-mail.
         * @param password senha.
         * @return sempre uma falha.
         */
        override suspend fun signIn(email: String, password: String): Result<Account> = Result.failure(IllegalStateException())

        /**
         * Não usado nesta tela.
         *
         * @param name nome.
         * @param email e-mail.
         * @param password senha.
         * @return sempre uma falha.
         */
        override suspend fun signUp(name: String, email: String, password: String): Result<Account> =
            Result.failure(IllegalStateException())

        /**
         * Registra a saída.
         */
        override fun signOut() {
            signedOut = true
        }
    }
}
