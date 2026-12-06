package br.edu.iftm.contextpriority

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Troca o dispatcher principal por um de teste, para os ViewModels rodarem na JVM.
 *
 * @property dispatcher dispatcher usado no lugar do principal.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(val dispatcher: TestDispatcher = UnconfinedTestDispatcher()) : TestWatcher() {

    /**
     * Instala o dispatcher de teste antes de cada teste.
     *
     * @param description descrição do teste.
     */
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    /**
     * Devolve o dispatcher principal depois de cada teste.
     *
     * @param description descrição do teste.
     */
    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
