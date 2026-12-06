package br.edu.iftm.contextpriority.core

import java.time.LocalDateTime

/**
 * Contexto de vida ao qual uma pendência pertence. Cada contexto tem a própria capacidade.
 */
enum class TaskContext {
    STUDY_WORK,
    HOME_PERSONAL,
    URGENT
}

/**
 * Nível de prioridade de uma pendência.
 */
enum class Priority {
    HIGH,
    MEDIUM,
    LOW
}

/**
 * Etapa que o usuário escolhe para uma pendência.
 */
enum class Stage {
    PENDING,
    IN_PROGRESS,
    DONE;

    /**
     * Etapa seguinte no toque rápido da lista. A concluída volta a ser pendente.
     *
     * @return a próxima etapa.
     */
    fun next(): Stage = when (this) {
        PENDING -> IN_PROGRESS
        IN_PROGRESS -> DONE
        DONE -> PENDING
    }
}

/**
 * Status guardado de uma pendência. Só a conclusão carrega o momento em que aconteceu,
 * então não existe pendência concluída sem data nem pendência aberta com data de conclusão.
 */
sealed interface Status {

    /**
     * Etapa que corresponde a este status.
     */
    val stage: Stage

    /**
     * Pendência registrada que ainda não começou.
     */
    data object Pending : Status {
        override val stage = Stage.PENDING
    }

    /**
     * Pendência em execução.
     */
    data object InProgress : Status {
        override val stage = Stage.IN_PROGRESS
    }

    /**
     * Pendência concluída.
     *
     * @property at momento da conclusão.
     */
    data class Done(val at: LocalDateTime) : Status {
        override val stage = Stage.DONE
    }
}

/**
 * Título objetivo de uma pendência, sem espaços nas pontas e com até [MAX_LENGTH] caracteres.
 * Só existe depois de passar por [parse].
 *
 * @property text texto do título.
 */
@JvmInline
value class Title private constructor(val text: String) {

    companion object {

        /**
         * Quantidade máxima de caracteres de um título.
         */
        const val MAX_LENGTH = 60

        /**
         * Diz o que impede um texto de ser título.
         *
         * @param raw texto digitado.
         * @return o problema encontrado, ou null quando o texto serve.
         */
        fun problemWith(raw: String): DraftError? {
            val text = raw.trim()
            if (text.isEmpty()) {
                return DraftError.TITLE_EMPTY
            }
            return if (text.length > MAX_LENGTH) DraftError.TITLE_TOO_LONG else null
        }

        /**
         * Converte o texto digitado em título.
         *
         * @param raw texto digitado.
         * @return o título, ou null quando [problemWith] aponta um problema.
         */
        fun parse(raw: String): Title? = if (problemWith(raw) == null) Title(raw.trim()) else null
    }
}

/**
 * Pendência registrada pelo usuário.
 *
 * @property id identificador no banco local.
 * @property title título objetivo.
 * @property context contexto ao qual pertence.
 * @property priority nível de prioridade.
 * @property deadline prazo limite.
 * @property status status atual.
 * @property createdAt momento do cadastro.
 */
data class Task(
    val id: Long,
    val title: Title,
    val context: TaskContext,
    val priority: Priority,
    val deadline: LocalDateTime,
    val status: Status,
    val createdAt: LocalDateTime
) {

    /**
     * Diz se a pendência ainda ocupa vaga no contexto, ou seja, se não foi concluída.
     */
    val isOpen: Boolean
        get() = status !is Status.Done

    /**
     * Momento da conclusão, ou null quando a pendência está aberta.
     */
    val completedAt: LocalDateTime?
        get() = (status as? Status.Done)?.at

    /**
     * Leva a pendência para outra etapa.
     *
     * @param stage etapa de destino.
     * @param now momento da mudança, usado como data de conclusão.
     * @return a pendência na nova etapa, ou ela mesma quando já está nessa etapa.
     */
    fun movedTo(stage: Stage, now: LocalDateTime): Task =
        if (status.stage == stage) this else copy(status = statusFor(stage, now))
}

/**
 * Status que corresponde a uma etapa escolhida.
 *
 * @param stage etapa escolhida.
 * @param now momento da escolha, usado como data de conclusão.
 * @return o status da etapa.
 */
fun statusFor(stage: Stage, now: LocalDateTime): Status = when (stage) {
    Stage.PENDING -> Status.Pending
    Stage.IN_PROGRESS -> Status.InProgress
    Stage.DONE -> Status.Done(now)
}
