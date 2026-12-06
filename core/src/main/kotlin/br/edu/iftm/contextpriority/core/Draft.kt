package br.edu.iftm.contextpriority.core

import java.time.LocalDateTime

/**
 * Motivos que impedem salvar uma pendência.
 */
enum class DraftError {
    TITLE_EMPTY,
    TITLE_TOO_LONG,
    CONTEXT_MISSING,
    DEADLINE_MISSING,
    DEADLINE_PAST,
    CONTEXT_FULL
}

/**
 * Campos do formulário como o usuário preencheu, ainda sem validação.
 *
 * @property title texto digitado no título.
 * @property context contexto escolhido, ou null quando nenhum foi escolhido.
 * @property priority nível de prioridade.
 * @property deadline prazo escolhido, ou null quando nenhum foi escolhido.
 * @property stage etapa escolhida.
 */
data class TaskDraft(
    val title: String = "",
    val context: TaskContext? = null,
    val priority: Priority = Priority.MEDIUM,
    val deadline: LocalDateTime? = null,
    val stage: Stage = Stage.PENDING
) {

    /**
     * Valida o rascunho contra o momento atual e os limites de cada contexto.
     *
     * @param now momento da validação.
     * @param workload pendências e limites atuais.
     * @param original pendência em edição, ou null quando é um cadastro novo.
     * @return a entrada validada, ou todos os problemas encontrados.
     */
    fun check(now: LocalDateTime, workload: Workload, original: Task? = null): DraftCheck {
        val errors = setOfNotNull(
            Title.problemWith(title),
            DraftError.CONTEXT_MISSING.takeIf { context == null },
            deadlineProblem(now, original),
            DraftError.CONTEXT_FULL.takeIf { blocksFullContext(workload, original) }
        )
        val entry = entryOrNull()
        return if (errors.isEmpty() && entry != null) DraftCheck.Accepted(entry) else DraftCheck.Rejected(errors)
    }

    /**
     * Problema do prazo escolhido. Um prazo que já passou só é aceito quando a edição mantém o
     * prazo original da pendência.
     *
     * @param now momento da validação.
     * @param original pendência em edição, ou null quando é um cadastro novo.
     * @return o problema encontrado, ou null quando o prazo serve.
     */
    private fun deadlineProblem(now: LocalDateTime, original: Task?): DraftError? {
        val chosen = deadline ?: return DraftError.DEADLINE_MISSING
        val kept = chosen == original?.deadline
        return if (kept || chosen.isAfter(now)) null else DraftError.DEADLINE_PAST
    }

    /**
     * Diz se salvar o rascunho acrescentaria uma ativa a um contexto que já está no limite.
     *
     * @param workload pendências e limites atuais.
     * @param original pendência em edição, ou null quando é um cadastro novo.
     * @return true quando o contexto escolhido não tem vaga para a mudança.
     */
    private fun blocksFullContext(workload: Workload, original: Task?): Boolean {
        val chosen = context ?: return false
        return opensSlot(original, chosen, stage) && !workload.hasRoomIn(chosen)
    }

    /**
     * Monta a entrada quando título, contexto e prazo existem.
     *
     * @return a entrada, ou null quando falta algum desses campos.
     */
    private fun entryOrNull(): TaskEntry? {
        val parsed = Title.parse(title) ?: return null
        val chosenContext = context ?: return null
        val chosenDeadline = deadline ?: return null
        return TaskEntry(parsed, chosenContext, priority, chosenDeadline, stage)
    }

    companion object {

        /**
         * Rascunho preenchido com os dados de uma pendência, para edição.
         *
         * @param task pendência editada.
         * @return o rascunho com os campos da pendência.
         */
        fun of(task: Task): TaskDraft = TaskDraft(
            title = task.title.text,
            context = task.context,
            priority = task.priority,
            deadline = task.deadline,
            stage = task.status.stage
        )
    }
}

/**
 * Campos de uma pendência depois da validação.
 *
 * @property title título validado.
 * @property context contexto escolhido.
 * @property priority nível de prioridade.
 * @property deadline prazo limite.
 * @property stage etapa escolhida.
 */
data class TaskEntry(
    val title: Title,
    val context: TaskContext,
    val priority: Priority,
    val deadline: LocalDateTime,
    val stage: Stage
) {

    /**
     * Monta a pendência a salvar. Na edição mantém o identificador, o momento do cadastro e a
     * data de conclusão quando a etapa não muda.
     *
     * @param now momento do salvamento.
     * @param original pendência em edição, ou null quando é um cadastro novo.
     * @return a pendência pronta para salvar, com identificador 0 quando é nova.
     */
    fun toTask(now: LocalDateTime, original: Task? = null): Task =
        original?.movedTo(stage, now)?.copy(title = title, context = context, priority = priority, deadline = deadline)
            ?: Task(0, title, context, priority, deadline, statusFor(stage, now), now)
}

/**
 * Resultado da validação de um rascunho.
 */
sealed interface DraftCheck {

    /**
     * Rascunho válido.
     *
     * @property entry campos validados.
     */
    data class Accepted(val entry: TaskEntry) : DraftCheck

    /**
     * Rascunho recusado.
     *
     * @property errors todos os problemas encontrados.
     */
    data class Rejected(val errors: Set<DraftError>) : DraftCheck
}
