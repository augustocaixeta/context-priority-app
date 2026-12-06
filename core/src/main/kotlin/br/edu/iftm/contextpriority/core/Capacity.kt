package br.edu.iftm.contextpriority.core

/**
 * Quantidade máxima de pendências ativas ao mesmo tempo em um contexto, entre [MIN] e [MAX].
 *
 * @property value quantidade máxima.
 */
@JvmInline
value class Limit internal constructor(val value: Int) {

    /**
     * Limite uma unidade acima.
     *
     * @return o novo limite, ou null quando este já é o máximo.
     */
    fun next(): Limit? = of(value + 1)

    /**
     * Limite uma unidade abaixo.
     *
     * @return o novo limite, ou null quando este já é o mínimo.
     */
    fun previous(): Limit? = of(value - 1)

    companion object {

        /**
         * Menor limite aceito.
         */
        const val MIN = 1

        /**
         * Maior limite aceito.
         */
        const val MAX = 10

        /**
         * Converte um número em limite.
         *
         * @param value quantidade desejada.
         * @return o limite, ou null quando o número está fora da faixa aceita.
         */
        fun of(value: Int): Limit? = if (value in MIN..MAX) Limit(value) else null
    }
}

/**
 * Limite de cada contexto. Todo contexto sempre tem um limite.
 *
 * @property studyWork limite de estudos e trabalho.
 * @property homePersonal limite de casa e vida pessoal.
 * @property urgent limite de urgências.
 */
data class Capacities(val studyWork: Limit, val homePersonal: Limit, val urgent: Limit) {

    /**
     * Limite de um contexto.
     *
     * @param context contexto consultado.
     * @return o limite do contexto.
     */
    fun limitOf(context: TaskContext): Limit = when (context) {
        TaskContext.STUDY_WORK -> studyWork
        TaskContext.HOME_PERSONAL -> homePersonal
        TaskContext.URGENT -> urgent
    }

    /**
     * Troca o limite de um contexto.
     *
     * @param context contexto alterado.
     * @param limit novo limite.
     * @return os limites com a troca aplicada.
     */
    fun with(context: TaskContext, limit: Limit): Capacities = when (context) {
        TaskContext.STUDY_WORK -> copy(studyWork = limit)
        TaskContext.HOME_PERSONAL -> copy(homePersonal = limit)
        TaskContext.URGENT -> copy(urgent = limit)
    }

    companion object {

        /**
         * Limites usados antes de o usuário escolher os seus.
         */
        val DEFAULT = Capacities(studyWork = Limit(3), homePersonal = Limit(4), urgent = Limit(2))
    }
}

/**
 * Pendências do usuário junto com os limites de cada contexto.
 *
 * @property tasks todas as pendências registradas.
 * @property capacities limite de cada contexto.
 */
data class Workload(val tasks: List<Task>, val capacities: Capacities) {

    /**
     * Quantidade de pendências abertas em um contexto.
     *
     * @param context contexto consultado.
     * @return pendências pendentes ou em andamento no contexto.
     */
    fun activeIn(context: TaskContext): Int = tasks.count { it.context == context && it.isOpen }

    /**
     * Diz se o contexto ainda aceita mais uma pendência ativa.
     *
     * @param context contexto consultado.
     * @return true quando as ativas estão abaixo do limite.
     */
    fun hasRoomIn(context: TaskContext): Boolean = activeIn(context) < capacities.limitOf(context).value

    /**
     * Diz se uma pendência pode ir para outra etapa sem estourar o limite do contexto.
     *
     * @param task pendência que muda de etapa.
     * @param stage etapa de destino.
     * @return true quando a mudança não acrescenta ativa ou quando há vaga.
     */
    fun canMove(task: Task, stage: Stage): Boolean = !opensSlot(task, task.context, stage) || hasRoomIn(task.context)
}

/**
 * Diz se uma pendência passa a ocupar uma vaga nova no contexto. Isso acontece quando ela é
 * nova, quando sai da conclusão ou quando chega de outro contexto, sempre numa etapa aberta.
 *
 * @param before pendência como estava, ou null quando ainda não existe.
 * @param context contexto de destino.
 * @param stage etapa de destino.
 * @return true quando a mudança acrescenta uma ativa ao contexto.
 */
internal fun opensSlot(before: Task?, context: TaskContext, stage: Stage): Boolean =
    stage != Stage.DONE && (before == null || !before.isOpen || before.context != context)
