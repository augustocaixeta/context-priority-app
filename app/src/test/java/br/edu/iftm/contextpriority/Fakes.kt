package br.edu.iftm.contextpriority

import br.edu.iftm.contextpriority.core.Capacities
import br.edu.iftm.contextpriority.core.Limit
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Status
import br.edu.iftm.contextpriority.core.Task
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.Title
import br.edu.iftm.contextpriority.data.CapacityStore
import br.edu.iftm.contextpriority.data.TaskStore
import br.edu.iftm.contextpriority.data.TimeSource

import java.time.LocalDateTime

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Pendências em memória. Uma pendência nova recebe o próximo identificador livre.
 *
 * @param initial pendências iniciais.
 */
class FakeTaskStore(initial: List<Task> = emptyList()) : TaskStore {

    override val tasks = MutableStateFlow(initial)

    /**
     * Grava a pendência, substituindo a de mesmo identificador.
     *
     * @param task pendência a gravar.
     */
    override suspend fun save(task: Task) {
        val stored = if (task.id == 0L) task.copy(id = (tasks.value.maxOfOrNull { it.id } ?: 0) + 1) else task
        tasks.value = tasks.value.filterNot { it.id == stored.id } + stored
    }

    /**
     * Apaga a pendência.
     *
     * @param id identificador da pendência.
     */
    override suspend fun delete(id: Long) {
        tasks.value = tasks.value.filterNot { it.id == id }
    }
}

/**
 * Limites em memória.
 *
 * @param initial limites iniciais.
 */
class FakeCapacityStore(initial: Capacities = Capacities.DEFAULT) : CapacityStore {

    override val capacities = MutableStateFlow(initial)

    /**
     * Grava o limite do contexto.
     *
     * @param context contexto alterado.
     * @param limit novo limite.
     */
    override suspend fun set(context: TaskContext, limit: Limit) {
        capacities.value = capacities.value.with(context, limit)
    }
}

/**
 * Relógio controlado pelo teste.
 *
 * @param start momento inicial.
 */
class FakeTime(start: LocalDateTime) : TimeSource {

    override val ticks = MutableStateFlow(start)

    /**
     * Momento atual do relógio de teste.
     *
     * @return o último momento emitido.
     */
    override fun now(): LocalDateTime = ticks.value
}

/**
 * Monta uma pendência válida para os testes, trocando só o que o cenário pede.
 *
 * @param id identificador da pendência.
 * @param title texto do título.
 * @param context contexto da pendência.
 * @param priority nível de prioridade.
 * @param deadline prazo limite.
 * @param status status atual.
 * @return a pendência montada.
 */
fun task(
    id: Long,
    title: String = "Pendência $id",
    context: TaskContext = TaskContext.STUDY_WORK,
    priority: Priority = Priority.MEDIUM,
    deadline: LocalDateTime = LocalDateTime.of(2026, 12, 12, 18, 0),
    status: Status = Status.Pending
): Task = Task(
    id = id,
    title = checkNotNull(Title.parse(title)),
    context = context,
    priority = priority,
    deadline = deadline,
    status = status,
    createdAt = LocalDateTime.of(2026, 12, 1, 8, 0)
)
