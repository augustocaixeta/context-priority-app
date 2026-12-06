package br.edu.iftm.contextpriority.core

import java.time.LocalDateTime

/**
 * Monta uma pendência válida para os testes, trocando só o que o cenário pede.
 *
 * @param id identificador da pendência.
 * @param title texto do título.
 * @param context contexto da pendência.
 * @param priority nível de prioridade.
 * @param deadline prazo limite.
 * @param status status atual.
 * @param createdAt momento do cadastro.
 * @return a pendência montada.
 */
fun sampleTask(
    id: Long = 1,
    title: String = "Entregar relatório",
    context: TaskContext = TaskContext.STUDY_WORK,
    priority: Priority = Priority.MEDIUM,
    deadline: LocalDateTime = LocalDateTime.of(2026, 12, 10, 18, 0),
    status: Status = Status.Pending,
    createdAt: LocalDateTime = LocalDateTime.of(2026, 12, 1, 8, 0)
): Task = Task(
    id = id,
    title = checkNotNull(Title.parse(title)),
    context = context,
    priority = priority,
    deadline = deadline,
    status = status,
    createdAt = createdAt
)
