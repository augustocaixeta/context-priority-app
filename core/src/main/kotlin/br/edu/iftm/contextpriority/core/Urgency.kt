package br.edu.iftm.contextpriority.core

import java.time.Duration
import java.time.LocalDateTime

/**
 * Alerta de prazo de uma pendência, declarado do mais grave ao concluído. A ordem de
 * declaração é a ordem de exibição das listas.
 */
enum class Urgency {
    OVERDUE,
    DUE_SOON,
    ON_TRACK,
    DONE
}

/**
 * Janela antes do prazo em que a pendência passa a vencer logo.
 */
val DUE_SOON_WINDOW: Duration = Duration.ofHours(24)

/**
 * Alerta de prazo da pendência em um momento.
 *
 * @param now momento da consulta.
 * @return o alerta correspondente.
 */
fun Task.urgencyAt(now: LocalDateTime): Urgency = when {
    !isOpen -> Urgency.DONE
    !deadline.isAfter(now) -> Urgency.OVERDUE
    deadline.isAfter(now.plus(DUE_SOON_WINDOW)) -> Urgency.ON_TRACK
    else -> Urgency.DUE_SOON
}

/**
 * Distância até o prazo, ou desde ele, na maior unidade completa.
 *
 * @property amount quantidade na unidade.
 * @property unit unidade da quantidade.
 * @property late true quando o prazo já passou.
 */
data class TimeLeft(val amount: Long, val unit: Unit, val late: Boolean) {

    /**
     * Unidades usadas para mostrar o tempo.
     */
    enum class Unit {
        MINUTES,
        HOURS,
        DAYS
    }
}

/**
 * Tempo entre o momento atual e o prazo.
 *
 * @param deadline prazo limite.
 * @param now momento da consulta.
 * @return o tempo restante, ou o atraso quando o prazo já passou.
 */
fun timeLeft(deadline: LocalDateTime, now: LocalDateTime): TimeLeft {
    val late = !deadline.isAfter(now)
    val size = Duration.between(now, deadline).abs()
    return when {
        size < Duration.ofHours(1) -> TimeLeft(maxOf(1, size.toMinutes()), TimeLeft.Unit.MINUTES, late)
        size < Duration.ofDays(1) -> TimeLeft(size.toHours(), TimeLeft.Unit.HOURS, late)
        else -> TimeLeft(size.toDays(), TimeLeft.Unit.DAYS, late)
    }
}
