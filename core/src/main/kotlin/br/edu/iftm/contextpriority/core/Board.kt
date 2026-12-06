package br.edu.iftm.contextpriority.core

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

/**
 * Situação de um contexto no painel.
 *
 * @property context contexto descrito.
 * @property total pendências registradas no contexto.
 * @property done pendências concluídas.
 * @property active pendências abertas, que ocupam vaga.
 * @property limit limite de ativas do contexto.
 * @property overdue abertas com o prazo vencido.
 * @property dueSoon abertas que vencem nas próximas 24 horas.
 */
data class ContextLoad(
    val context: TaskContext,
    val total: Int,
    val done: Int,
    val active: Int,
    val limit: Limit,
    val overdue: Int,
    val dueSoon: Int
) {

    /**
     * Percentual de concluídas sobre o total registrado, de 0 a 100.
     */
    val percentDone: Int
        get() = percentOf(done, total)

    /**
     * Diz se o contexto chegou ao limite de ativas.
     */
    val isFull: Boolean
        get() = active >= limit.value
}

/**
 * Indicadores consolidados de todas as pendências.
 *
 * @property open pendências abertas.
 * @property doneThisWeek pendências concluídas desde segunda-feira.
 * @property resolutionRate percentual de concluídas sobre o total registrado, de 0 a 100.
 */
data class Summary(val open: Int, val doneThisWeek: Int, val resolutionRate: Int)

/**
 * Situação de um contexto em um momento.
 *
 * @param context contexto consultado.
 * @param now momento da consulta, usado nos alertas de prazo.
 * @return a carga do contexto.
 */
fun Workload.loadOf(context: TaskContext, now: LocalDateTime): ContextLoad {
    val urgencies = tasks.filter { it.context == context }.map { it.urgencyAt(now) }
    val done = urgencies.count { it == Urgency.DONE }
    return ContextLoad(
        context = context,
        total = urgencies.size,
        done = done,
        active = urgencies.size - done,
        limit = capacities.limitOf(context),
        overdue = urgencies.count { it == Urgency.OVERDUE },
        dueSoon = urgencies.count { it == Urgency.DUE_SOON }
    )
}

/**
 * Situação de todos os contextos, na ordem em que foram declarados.
 *
 * @param now momento da consulta.
 * @return uma carga por contexto.
 */
fun Workload.loads(now: LocalDateTime): List<ContextLoad> = TaskContext.entries.map { loadOf(it, now) }

/**
 * Indicadores consolidados em um momento.
 *
 * @param now momento da consulta, que define a semana atual.
 * @return o resumo global.
 */
fun Workload.summary(now: LocalDateTime): Summary {
    val weekStart = startOfWeek(now)
    val completions = tasks.mapNotNull { it.completedAt }
    return Summary(
        open = tasks.size - completions.size,
        doneThisWeek = completions.count { !it.isBefore(weekStart) },
        resolutionRate = percentOf(completions.size, tasks.size)
    )
}

/**
 * Pendências que pedem atenção, atrasadas ou vencendo nas próximas 24 horas.
 *
 * @param now momento da consulta.
 * @return as pendências, das mais graves para as menos.
 */
fun Workload.attention(now: LocalDateTime): List<Task> =
    tasks.filter { it.urgencyAt(now) in NEEDS_ATTENTION }.ordered()

/**
 * Começo da semana de um momento, na segunda-feira à meia-noite.
 *
 * @param now momento de referência.
 * @return o começo da semana.
 */
fun startOfWeek(now: LocalDateTime): LocalDateTime =
    now.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay()

/**
 * Alertas que colocam uma pendência na lista de atenção do painel.
 */
private val NEEDS_ATTENTION = setOf(Urgency.OVERDUE, Urgency.DUE_SOON)

/**
 * Percentual arredondado de uma parte sobre o todo.
 *
 * @param part quantidade da parte.
 * @param whole quantidade total.
 * @return o percentual de 0 a 100, ou 0 quando o total é zero.
 */
internal fun percentOf(part: Int, whole: Int): Int = if (whole == 0) 0 else Math.round(part * 100.0 / whole).toInt()
