package br.edu.iftm.contextpriority.ui.capacity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import br.edu.iftm.contextpriority.core.ContextLoad
import br.edu.iftm.contextpriority.core.Limit
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.loads
import br.edu.iftm.contextpriority.data.AuthGateway
import br.edu.iftm.contextpriority.data.CapacityStore
import br.edu.iftm.contextpriority.data.TaskStore
import br.edu.iftm.contextpriority.data.TimeSource
import br.edu.iftm.contextpriority.ui.boardOf

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Estado da tela de capacidade.
 *
 * @property name nome do usuário.
 * @property loads limite e ativas de cada contexto.
 * @property signedOut true quando a sessão foi encerrada e a tela deve voltar ao login.
 */
data class CapacityUiState(
    val name: String = "",
    val loads: List<ContextLoad> = emptyList(),
    val signedOut: Boolean = false
)

/**
 * Ajusta o limite de cada contexto e encerra a sessão.
 *
 * @param tasks pendências do usuário.
 * @param capacities limites do usuário.
 * @param time relógio do app.
 * @param auth entrada e saída da sessão.
 * @param name nome do usuário.
 */
class CapacityViewModel(
    tasks: TaskStore,
    private val capacities: CapacityStore,
    time: TimeSource,
    private val auth: AuthGateway,
    name: String
) : ViewModel() {

    private val signedOut = MutableStateFlow(false)

    /**
     * Estado observado pela tela.
     */
    val state: StateFlow<CapacityUiState> = combine(boardOf(tasks, capacities, time), signedOut) { board, ended ->
        CapacityUiState(name = name, loads = board.workload.loads(board.now), signedOut = ended)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CapacityUiState(name = name))

    /**
     * Aumenta o limite do contexto em uma unidade, até o máximo.
     *
     * @param context contexto ajustado.
     */
    fun increase(context: TaskContext) = step(context, Limit::next)

    /**
     * Diminui o limite do contexto em uma unidade, até o mínimo.
     *
     * @param context contexto ajustado.
     */
    fun decrease(context: TaskContext) = step(context, Limit::previous)

    /**
     * Encerra a sessão.
     */
    fun signOut() {
        auth.signOut()
        signedOut.value = true
    }

    /**
     * Grava o limite vizinho do contexto, quando ele existe.
     *
     * @param context contexto ajustado.
     * @param move passo de um limite para o vizinho.
     */
    private fun step(context: TaskContext, move: (Limit) -> Limit?) {
        viewModelScope.launch {
            move(capacities.capacities.first().limitOf(context))?.let { capacities.set(context, it) }
        }
    }
}
