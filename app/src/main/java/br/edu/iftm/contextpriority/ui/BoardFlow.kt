package br.edu.iftm.contextpriority.ui

import br.edu.iftm.contextpriority.core.Workload
import br.edu.iftm.contextpriority.data.CapacityStore
import br.edu.iftm.contextpriority.data.TaskStore
import br.edu.iftm.contextpriority.data.TimeSource

import java.time.LocalDateTime

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Pendências e limites do usuário em um momento.
 *
 * @property workload pendências e limites.
 * @property now momento do último pulso do relógio.
 */
data class Board(val workload: Workload, val now: LocalDateTime)

/**
 * Junta pendências, limites e relógio em um único fluxo. Emite a cada alteração no banco e a
 * cada pulso do relógio, então as telas ficam sempre em dia.
 *
 * @param tasks pendências do usuário.
 * @param capacities limites do usuário.
 * @param time relógio do app.
 * @return o fluxo do quadro.
 */
fun boardOf(tasks: TaskStore, capacities: CapacityStore, time: TimeSource): Flow<Board> =
    combine(tasks.tasks, capacities.capacities, time.ticks) { list, limits, now -> Board(Workload(list, limits), now) }
