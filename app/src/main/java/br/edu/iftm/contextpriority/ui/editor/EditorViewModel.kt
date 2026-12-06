package br.edu.iftm.contextpriority.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import br.edu.iftm.contextpriority.core.ContextLoad
import br.edu.iftm.contextpriority.core.DraftCheck
import br.edu.iftm.contextpriority.core.DraftError
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Stage
import br.edu.iftm.contextpriority.core.Task
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.TaskDraft
import br.edu.iftm.contextpriority.core.Workload
import br.edu.iftm.contextpriority.core.loads
import br.edu.iftm.contextpriority.data.CapacityStore
import br.edu.iftm.contextpriority.data.TaskStore
import br.edu.iftm.contextpriority.data.TimeSource
import br.edu.iftm.contextpriority.ui.Board
import br.edu.iftm.contextpriority.ui.boardOf

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

/**
 * Estado do cadastro ou da edição de uma pendência.
 *
 * @property draft campos como o usuário preencheu.
 * @property errors problemas nos campos, mostrados depois da primeira tentativa de salvar.
 * @property isNew true no cadastro, false na edição.
 * @property loads situação de cada contexto, para mostrar as vagas.
 * @property now momento do último pulso do relógio.
 * @property closed true quando a tela deve fechar, depois de salvar ou apagar.
 */
data class EditorUiState(
    val draft: TaskDraft = TaskDraft(),
    val errors: Set<DraftError> = emptySet(),
    val isNew: Boolean = true,
    val loads: List<ContextLoad> = emptyList(),
    val now: LocalDateTime = LocalDateTime.MIN,
    val closed: Boolean = false
)

/**
 * Formulário em preenchimento.
 *
 * @property draft campos como o usuário preencheu.
 * @property original pendência em edição, ou null no cadastro.
 * @property submitted true depois da primeira tentativa de salvar.
 * @property closed true quando a tela deve fechar.
 */
private data class Form(
    val draft: TaskDraft = TaskDraft(),
    val original: Task? = null,
    val submitted: Boolean = false,
    val closed: Boolean = false
)

/**
 * Horário do prazo quando o usuário escolhe só a data.
 */
private val DEFAULT_DEADLINE_TIME: LocalTime = LocalTime.of(18, 0)

/**
 * Preenche, valida e salva uma pendência nova ou existente.
 *
 * @param tasks pendências do usuário.
 * @param capacities limites do usuário.
 * @param time relógio do app.
 * @param taskId pendência em edição, ou null para um cadastro novo.
 */
class EditorViewModel(
    private val tasks: TaskStore,
    capacities: CapacityStore,
    private val time: TimeSource,
    taskId: Long?
) : ViewModel() {

    private val form = MutableStateFlow(Form())

    private val board: StateFlow<Board?> = boardOf(tasks, capacities, time).stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /**
     * Estado observado pela tela.
     */
    val state: StateFlow<EditorUiState> = combine(board.filterNotNull(), form) { current, filled ->
        EditorUiState(
            draft = filled.draft,
            errors = if (filled.submitted) problemsIn(filled, current.workload) else emptySet(),
            isNew = taskId == null,
            loads = current.workload.loads(current.now),
            now = current.now,
            closed = filled.closed
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EditorUiState(isNew = taskId == null))

    init {
        if (taskId != null) {
            viewModelScope.launch { open(taskId) }
        }
    }

    /**
     * Atualiza o título.
     *
     * @param value texto digitado.
     */
    fun onTitleChange(value: String) = edit { it.copy(title = value) }

    /**
     * Escolhe o contexto.
     *
     * @param value contexto tocado.
     */
    fun onContextChange(value: TaskContext) = edit { it.copy(context = value) }

    /**
     * Escolhe a prioridade.
     *
     * @param value prioridade tocada.
     */
    fun onPriorityChange(value: Priority) = edit { it.copy(priority = value) }

    /**
     * Escolhe a etapa.
     *
     * @param value etapa tocada.
     */
    fun onStageChange(value: Stage) = edit { it.copy(stage = value) }

    /**
     * Escolhe a data do prazo, mantendo o horário já escolhido.
     *
     * @param value data escolhida.
     */
    fun onDeadlineDateChange(value: LocalDate) =
        edit { it.copy(deadline = value.atTime(it.deadline?.toLocalTime() ?: DEFAULT_DEADLINE_TIME)) }

    /**
     * Escolhe o horário do prazo, mantendo a data já escolhida.
     *
     * @param value horário escolhido.
     */
    fun onDeadlineTimeChange(value: LocalTime) =
        edit { it.copy(deadline = (it.deadline?.toLocalDate() ?: time.now().toLocalDate()).atTime(value)) }

    /**
     * Valida e, sem problemas, salva a pendência e fecha a tela.
     */
    fun save() {
        val workload = board.value?.workload ?: return
        val filled = form.updateAndGet { it.copy(submitted = true) }
        val now = time.now()
        val check = filled.draft.check(now, workload, filled.original)
        if (check is DraftCheck.Accepted) {
            viewModelScope.launch {
                tasks.save(check.entry.toTask(now, filled.original))
                form.update { it.copy(closed = true) }
            }
        }
    }

    /**
     * Apaga a pendência em edição e fecha a tela.
     */
    fun delete() {
        val original = form.value.original ?: return
        viewModelScope.launch {
            tasks.delete(original.id)
            form.update { it.copy(closed = true) }
        }
    }

    /**
     * Carrega a pendência em edição. Se ela não existe mais, a tela fecha.
     *
     * @param taskId identificador da pendência.
     */
    private suspend fun open(taskId: Long) {
        val task = tasks.tasks.first().firstOrNull { it.id == taskId }
        form.update { if (task == null) it.copy(closed = true) else it.copy(draft = TaskDraft.of(task), original = task) }
    }

    /**
     * Aplica uma edição no rascunho.
     *
     * @param change alteração no rascunho.
     */
    private fun edit(change: (TaskDraft) -> TaskDraft) = form.update { it.copy(draft = change(it.draft)) }

    /**
     * Problemas do formulário no momento atual.
     *
     * @param filled formulário preenchido.
     * @param workload pendências e limites atuais.
     * @return os problemas encontrados, vazio quando o rascunho serve.
     */
    private fun problemsIn(filled: Form, workload: Workload): Set<DraftError> =
        (filled.draft.check(time.now(), workload, filled.original) as? DraftCheck.Rejected)?.errors.orEmpty()
}
