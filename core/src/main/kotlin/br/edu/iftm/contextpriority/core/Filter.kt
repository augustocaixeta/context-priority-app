package br.edu.iftm.contextpriority.core

/**
 * Filtros rápidos da lista de pendências. Um campo nulo não filtra.
 *
 * @property stage etapa exigida, ou null para todas.
 * @property priority prioridade exigida, ou null para todas.
 */
data class TaskFilter(val stage: Stage? = null, val priority: Priority? = null) {

    /**
     * Diz se a pendência passa pelos filtros.
     *
     * @param task pendência avaliada.
     * @return true quando a pendência atende aos dois filtros.
     */
    fun accepts(task: Task): Boolean =
        (stage == null || task.status.stage == stage) && (priority == null || task.priority == priority)
}

/**
 * Ordena as pendências para exibição. As abertas vêm primeiro, pelo prazo e, no mesmo prazo,
 * pela prioridade. Como o alerta depende só do prazo, isso já leva as atrasadas ao topo. As
 * concluídas vêm depois, da conclusão mais recente para a mais antiga.
 *
 * @return as pendências na ordem de exibição.
 */
fun List<Task>.ordered(): List<Task> {
    val (open, done) = partition { it.isOpen }
    return open.sortedWith(compareBy({ it.deadline }, { it.priority })) + done.sortedByDescending { it.completedAt }
}
