package br.edu.iftm.contextpriority.data

import java.time.LocalDateTime

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Relógio do app. As telas usam os pulsos para atualizar os alertas de prazo sozinhas.
 */
interface TimeSource {

    /**
     * Fluxo que emite o momento atual em intervalos regulares.
     */
    val ticks: Flow<LocalDateTime>

    /**
     * Momento atual.
     *
     * @return a data e hora local.
     */
    fun now(): LocalDateTime
}

/**
 * Relógio do sistema, com um pulso a cada [periodMillis].
 *
 * @param periodMillis intervalo entre os pulsos, em milissegundos.
 */
class SystemTimeSource(private val periodMillis: Long = 30_000) : TimeSource {

    override val ticks: Flow<LocalDateTime> = flow {
        while (true) {
            emit(now())
            delay(periodMillis)
        }
    }

    /**
     * Momento atual no fuso do aparelho.
     *
     * @return a data e hora local.
     */
    override fun now(): LocalDateTime = LocalDateTime.now()
}
