package br.edu.iftm.contextpriority.ui.components

import br.edu.iftm.contextpriority.R
import br.edu.iftm.contextpriority.core.CredentialError
import br.edu.iftm.contextpriority.core.DraftError
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Stage
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.TimeLeft
import br.edu.iftm.contextpriority.core.Urgency
import br.edu.iftm.contextpriority.data.AuthFailure
import br.edu.iftm.contextpriority.ui.theme.Palette

import java.time.LocalDateTime

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Testes dos nomes, cores, mensagens e datas mostrados nas telas.
 */
class LabelsTest {

    private val moment = LocalDateTime.of(2026, 12, 6, 8, 5)

    /**
     * Cada contexto tem nome, cor e fundo próprios, para não ser confundido com outro.
     */
    @Test
    fun everyContextLooksDifferent() {
        val contexts = TaskContext.entries
        assertEquals(contexts.size, contexts.map { it.label }.toSet().size)
        assertEquals(contexts.size, contexts.map { it.color }.toSet().size)
        assertEquals(contexts.size, contexts.map { it.container }.toSet().size)
        assertEquals(R.string.context_urgent, TaskContext.URGENT.label)
    }

    /**
     * Cada prioridade e cada etapa têm nome próprio.
     */
    @Test
    fun everyPriorityAndStageHasItsName() {
        assertEquals(listOf(R.string.priority_high, R.string.priority_medium, R.string.priority_low), Priority.entries.map { it.label })
        assertEquals(listOf(R.string.stage_pending, R.string.stage_in_progress, R.string.stage_done), Stage.entries.map { it.label })
    }

    /**
     * O alerta de prazo vai do verde ao amarelo e ao vermelho, e a concluída fica neutra.
     */
    @Test
    fun urgencyGoesFromGreenToRed() {
        assertEquals(Palette.Green, Urgency.ON_TRACK.color)
        assertEquals(Palette.Amber, Urgency.DUE_SOON.color)
        assertEquals(Palette.Red, Urgency.OVERDUE.color)
        assertEquals(Palette.TextTertiary, Urgency.DONE.color)
        assertEquals(Urgency.entries.size, Urgency.entries.map { it.container }.toSet().size)
    }

    /**
     * Cada problema de formulário e cada recusa da autenticação têm a sua mensagem.
     */
    @Test
    fun everyProblemHasItsOwnMessage() {
        assertEquals(CredentialError.entries.size, CredentialError.entries.map { it.message }.toSet().size)
        assertEquals(AuthFailure.entries.size, AuthFailure.entries.map { it.message }.toSet().size)
        assertEquals(DraftError.entries.size, DraftError.entries.map { it.message }.toSet().size)
        assertEquals(R.string.failure_not_configured, AuthFailure.NOT_CONFIGURED.message)
    }

    /**
     * Cada unidade do tempo restante tem o seu plural.
     */
    @Test
    fun everyTimeUnitHasItsPlural() {
        val plurals = listOf(R.plurals.minutes, R.plurals.hours, R.plurals.days)
        assertEquals(plurals, TimeLeft.Unit.entries.map { it.plural })
    }

    /**
     * As datas saem em português, com o dia da semana em maiúscula na data por extenso.
     */
    @Test
    fun datesAreWrittenInPortuguese() {
        assertEquals("Domingo, 6 de dezembro", longDate(moment))
        assertEquals("6 dez. 2026", shortDate(moment))
        assertEquals("6 dez. às 08:05", dayAndTime(moment))
        assertEquals("08:05", clockTime(moment))
    }
}
