package br.edu.iftm.contextpriority.core

import java.time.LocalDateTime

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Testes do alerta de prazo e do tempo restante.
 */
class UrgencyTest {

    private val now = LocalDateTime.of(2026, 12, 7, 9, 0)

    /**
     * Uma pendência concluída não tem alerta, mesmo com o prazo vencido.
     */
    @Test
    fun doneTaskHasNoAlert() {
        val task = sampleTask(deadline = now.minusDays(3), status = Status.Done(now))
        assertEquals(Urgency.DONE, task.urgencyAt(now))
    }

    /**
     * Com mais de um dia de folga a pendência está em dia.
     */
    @Test
    fun moreThanADayLeftIsOnTrack() {
        assertEquals(Urgency.ON_TRACK, sampleTask(deadline = now.plusHours(24).plusMinutes(1)).urgencyAt(now))
    }

    /**
     * Dentro das últimas 24 horas a pendência vence logo.
     */
    @Test
    fun lastDayIsDueSoon() {
        assertEquals(Urgency.DUE_SOON, sampleTask(deadline = now.plusHours(24)).urgencyAt(now))
        assertEquals(Urgency.DUE_SOON, sampleTask(deadline = now.plusMinutes(1)).urgencyAt(now))
    }

    /**
     * Ao alcançar o prazo a pendência fica atrasada.
     */
    @Test
    fun reachingTheDeadlineIsOverdue() {
        assertEquals(Urgency.OVERDUE, sampleTask(deadline = now).urgencyAt(now))
        assertEquals(Urgency.OVERDUE, sampleTask(deadline = now.minusHours(5)).urgencyAt(now))
    }

    /**
     * Menos de uma hora aparece em minutos, nunca menos que um.
     */
    @Test
    fun underAnHourIsShownInMinutes() {
        assertEquals(TimeLeft(30, TimeLeft.Unit.MINUTES, late = false), timeLeft(now.plusMinutes(30), now))
        assertEquals(TimeLeft(1, TimeLeft.Unit.MINUTES, late = false), timeLeft(now.plusSeconds(20), now))
        assertEquals(TimeLeft(59, TimeLeft.Unit.MINUTES, late = true), timeLeft(now.minusMinutes(59), now))
    }

    /**
     * De uma hora até um dia aparece em horas completas.
     */
    @Test
    fun underADayIsShownInHours() {
        assertEquals(TimeLeft(1, TimeLeft.Unit.HOURS, late = false), timeLeft(now.plusHours(1), now))
        assertEquals(TimeLeft(23, TimeLeft.Unit.HOURS, late = false), timeLeft(now.plusHours(23).plusMinutes(59), now))
        assertEquals(TimeLeft(5, TimeLeft.Unit.HOURS, late = true), timeLeft(now.minusHours(5).minusMinutes(20), now))
    }

    /**
     * A partir de um dia aparece em dias completos.
     */
    @Test
    fun aDayOrMoreIsShownInDays() {
        assertEquals(TimeLeft(1, TimeLeft.Unit.DAYS, late = false), timeLeft(now.plusHours(24), now))
        assertEquals(TimeLeft(3, TimeLeft.Unit.DAYS, late = false), timeLeft(now.plusDays(3).plusHours(2), now))
        assertEquals(TimeLeft(2, TimeLeft.Unit.DAYS, late = true), timeLeft(now.minusDays(2), now))
    }
}
