package br.edu.iftm.contextpriority.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import br.edu.iftm.contextpriority.core.ContextLoad
import br.edu.iftm.contextpriority.core.Summary
import br.edu.iftm.contextpriority.core.Task
import br.edu.iftm.contextpriority.core.attention
import br.edu.iftm.contextpriority.core.loads
import br.edu.iftm.contextpriority.core.summary
import br.edu.iftm.contextpriority.data.CapacityStore
import br.edu.iftm.contextpriority.data.TaskStore
import br.edu.iftm.contextpriority.data.TimeSource
import br.edu.iftm.contextpriority.ui.boardOf

import java.time.LocalDateTime

import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Estado do painel.
 *
 * @property name nome do usuário, usado na saudação.
 * @property summary indicadores consolidados.
 * @property loads situação de cada contexto.
 * @property attention pendências atrasadas ou vencendo logo.
 * @property now momento do último pulso do relógio.
 * @property loading true até a primeira leitura do banco.
 */
data class DashboardUiState(
    val name: String = "",
    val summary: Summary = Summary(0, 0, 0),
    val loads: List<ContextLoad> = emptyList(),
    val attention: List<Task> = emptyList(),
    val now: LocalDateTime = LocalDateTime.MIN,
    val loading: Boolean = true
)

/**
 * Monta o painel a partir das pendências, dos limites e do relógio.
 *
 * @param tasks pendências do usuário.
 * @param capacities limites do usuário.
 * @param time relógio do app.
 * @param name nome do usuário.
 */
class DashboardViewModel(tasks: TaskStore, capacities: CapacityStore, time: TimeSource, name: String) : ViewModel() {

    /**
     * Estado observado pela tela.
     */
    val state: StateFlow<DashboardUiState> = boardOf(tasks, capacities, time)
        .map { board ->
            DashboardUiState(
                name = name,
                summary = board.workload.summary(board.now),
                loads = board.workload.loads(board.now),
                attention = board.workload.attention(board.now),
                now = board.now,
                loading = false
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState(name = name))
}
