package br.edu.iftm.contextpriority.data

import br.edu.iftm.contextpriority.core.Capacities
import br.edu.iftm.contextpriority.core.Limit
import br.edu.iftm.contextpriority.core.Task
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.data.local.CapacityDao
import br.edu.iftm.contextpriority.data.local.CapacityEntity
import br.edu.iftm.contextpriority.data.local.TaskDao
import br.edu.iftm.contextpriority.data.local.toCapacities
import br.edu.iftm.contextpriority.data.local.toEntity
import br.edu.iftm.contextpriority.data.local.toTask

import java.time.ZoneId

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Pendências de um usuário.
 */
interface TaskStore {

    /**
     * Fluxo com todas as pendências, emitido a cada alteração.
     */
    val tasks: Flow<List<Task>>

    /**
     * Grava a pendência. Uma pendência com identificador 0 é nova.
     *
     * @param task pendência a gravar.
     */
    suspend fun save(task: Task)

    /**
     * Apaga a pendência.
     *
     * @param id identificador da pendência.
     */
    suspend fun delete(id: Long)
}

/**
 * Limites de cada contexto de um usuário.
 */
interface CapacityStore {

    /**
     * Fluxo com os limites, emitido a cada alteração.
     */
    val capacities: Flow<Capacities>

    /**
     * Grava o limite de um contexto.
     *
     * @param context contexto alterado.
     * @param limit novo limite.
     */
    suspend fun set(context: TaskContext, limit: Limit)
}

/**
 * Pendências guardadas no Room.
 *
 * @param dao acesso à tabela de pendências.
 * @param ownerId identificador do usuário no Firebase.
 * @param zone fuso usado nas datas.
 */
class RoomTaskStore(private val dao: TaskDao, private val ownerId: String, private val zone: ZoneId) : TaskStore {

    override val tasks: Flow<List<Task>> = dao.observe(ownerId).map { rows -> rows.map { it.toTask(zone) } }

    /**
     * Grava a pendência no banco.
     *
     * @param task pendência a gravar.
     */
    override suspend fun save(task: Task) {
        dao.upsert(task.toEntity(ownerId, zone))
    }

    /**
     * Apaga a pendência do banco.
     *
     * @param id identificador da pendência.
     */
    override suspend fun delete(id: Long) {
        dao.delete(ownerId, id)
    }
}

/**
 * Limites guardados no Room.
 *
 * @param dao acesso à tabela de limites.
 * @param ownerId identificador do usuário no Firebase.
 */
class RoomCapacityStore(private val dao: CapacityDao, private val ownerId: String) : CapacityStore {

    override val capacities: Flow<Capacities> = dao.observe(ownerId).map { it.toCapacities() }

    /**
     * Grava o limite no banco.
     *
     * @param context contexto alterado.
     * @param limit novo limite.
     */
    override suspend fun set(context: TaskContext, limit: Limit) {
        dao.upsert(CapacityEntity(ownerId, context.name, limit.value))
    }
}
