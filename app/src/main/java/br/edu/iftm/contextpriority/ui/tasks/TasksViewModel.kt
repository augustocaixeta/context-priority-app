package br.edu.iftm.contextpriority.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Stage
import br.edu.iftm.contextpriority.core.Task
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.TaskFilter
import br.edu.iftm.contextpriority.core.ordered
import br.edu.iftm.contextpriority.data.CapacityStore
import br.edu.iftm.contextpriority.data.TaskStore
import br.edu.iftm.contextpriority.data.TimeSource
import br.edu.iftm.contextpriority.ui.Board
import br.edu.iftm.contextpriority.ui.boardOf

import java.time.LocalDateTime

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado da lista de pendências.
 *
 * @property filter filtros rápidos escolhidos.
 * @property items pendências que passam pelos filtros, na ordem de exibição.
 * @property now momento do último pulso do relógio.
 * @property blocked contexto que recusou a última mudança de etapa, enquanto o aviso estiver aberto.
 * @property loading true até a primeira leitura do banco.
 */
data class TasksUiState(
    val filter: TaskFilter = TaskFilter(),
    val items: List<Task> = emptyList(),
    val now: LocalDateTime = LocalDateTime.MIN,
    val blocked: TaskContext? = null,
    val loading: Boolean = true
)

/**
 * Filtra, ordena e muda a etapa das pendências da lista.
 *
 * @param tasks pendências do usuário.
 * @param capacities limites do usuário.
 * @param time relógio do app.
 */
class TasksViewModel(private val tasks: TaskStore, capacities: CapacityStore, private val time: TimeSource) : ViewModel() {

    private val filter = MutableStateFlow(TaskFilter())

    private val blocked = MutableStateFlow<TaskContext?>(null)

    private val board: StateFlow<Board?> = boardOf(tasks, capacities, time).stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /**
     * Estado observado pela tela.
     */
    val state: StateFlow<TasksUiState> = combine(board.filterNotNull(), filter, blocked) { current, chosen, refused ->
        TasksUiState(
            filter = chosen,
            items = current.workload.tasks.filter(chosen::accepts).ordered(),
            now = current.now,
            blocked = refused,
            loading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasksUiState())

    /**
     * Liga o filtro de etapa, ou desliga quando ele já está ligado.
     *
     * @param stage etapa tocada.
     */
    fun toggleStage(stage: Stage) = filter.update { it.copy(stage = stage.takeUnless { _ -> it.stage == stage }) }

    /**
     * Liga o filtro de prioridade, ou desliga quando ele já está ligado.
     *
     * @param priority prioridade tocada.
     */
    fun togglePriority(priority: Priority) =
        filter.update { it.copy(priority = priority.takeUnless { _ -> it.priority == priority }) }

    /**
     * Leva a pendência para a próxima etapa, quando o limite do contexto permite.
     *
     * @param task pendência tocada.
     */
    fun advance(task: Task) {
        val workload = board.value?.workload ?: return
        val stage = task.status.stage.next()
        if (!workload.canMove(task, stage)) {
            blocked.value = task.context
            return
        }
        viewModelScope.launch { tasks.save(task.movedTo(stage, time.now())) }
    }

    /**
     * Fecha o aviso de contexto cheio.
     */
    fun dismissBlocked() {
        blocked.value = null
    }

    /**
     * Apaga a pendência.
     *
     * @param task pendência apagada.
     */
    fun delete(task: Task) {
        viewModelScope.launch { tasks.delete(task.id) }
    }
}
