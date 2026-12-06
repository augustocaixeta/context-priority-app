package br.edu.iftm.contextpriority.data.local

import br.edu.iftm.contextpriority.core.Capacities
import br.edu.iftm.contextpriority.core.Limit
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Stage
import br.edu.iftm.contextpriority.core.Status
import br.edu.iftm.contextpriority.core.Task
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.Title
import br.edu.iftm.contextpriority.core.statusFor

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Converte a pendência em linha do banco.
 *
 * @param ownerId identificador do usuário no Firebase.
 * @param zone fuso usado para transformar datas em instantes.
 * @return a linha pronta para gravar.
 */
fun Task.toEntity(ownerId: String, zone: ZoneId): TaskEntity = TaskEntity(
    id = id,
    ownerId = ownerId,
    title = title.text,
    context = context.name,
    priority = priority.name,
    deadline = deadline.toMillis(zone),
    stage = status.stage.name,
    completedAt = completedAt?.toMillis(zone),
    createdAt = createdAt.toMillis(zone)
)

/**
 * Converte a linha do banco em pendência. As linhas só são gravadas por [toEntity], então um
 * valor inválido aqui indica banco corrompido e interrompe a leitura.
 *
 * @param zone fuso usado para transformar instantes em datas.
 * @return a pendência.
 */
fun TaskEntity.toTask(zone: ZoneId): Task = Task(
    id = id,
    title = checkNotNull(Title.parse(title)),
    context = TaskContext.valueOf(context),
    priority = Priority.valueOf(priority),
    deadline = deadline.toDateTime(zone),
    status = status(zone),
    createdAt = createdAt.toDateTime(zone)
)

/**
 * Junta as linhas de limite salvas sobre os limites iniciais. Diferente das pendências, um
 * limite que não cabe mais na faixa aceita volta ao valor inicial em vez de interromper a leitura,
 * porque é só uma preferência.
 *
 * @return os limites de cada contexto.
 */
fun List<CapacityEntity>.toCapacities(): Capacities = fold(Capacities.DEFAULT) { capacities, row ->
    val context = TaskContext.entries.firstOrNull { it.name == row.context }
    val limit = Limit.of(row.limit)
    if (context != null && limit != null) capacities.with(context, limit) else capacities
}

/**
 * Status guardado na linha. Só a conclusão usa a data de conclusão.
 *
 * @param zone fuso usado para transformar instantes em datas.
 * @return o status da pendência.
 */
private fun TaskEntity.status(zone: ZoneId): Status = when (val chosen = Stage.valueOf(stage)) {
    Stage.DONE -> Status.Done(checkNotNull(completedAt).toDateTime(zone))
    else -> statusFor(chosen, createdAt.toDateTime(zone))
}

/**
 * Data e hora como milissegundos desde 1970.
 *
 * @param zone fuso da data.
 * @return o instante em milissegundos.
 */
private fun LocalDateTime.toMillis(zone: ZoneId): Long = atZone(zone).toInstant().toEpochMilli()

/**
 * Milissegundos desde 1970 como data e hora local.
 *
 * @param zone fuso da data.
 * @return a data e hora.
 */
private fun Long.toDateTime(zone: ZoneId): LocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(this), zone)
