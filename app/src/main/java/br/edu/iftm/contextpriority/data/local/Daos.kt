package br.edu.iftm.contextpriority.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

import kotlinx.coroutines.flow.Flow

/**
 * Acesso à tabela de pendências, sempre filtrado pelo dono.
 */
@Dao
interface TaskDao {

    /**
     * Acompanha as pendências do usuário.
     *
     * @param ownerId identificador do usuário.
     * @return fluxo que emite a lista a cada alteração.
     */
    @Query("SELECT * FROM tasks WHERE ownerId = :ownerId ORDER BY id")
    fun observe(ownerId: String): Flow<List<TaskEntity>>

    /**
     * Insere a pendência nova ou substitui a existente com o mesmo identificador.
     *
     * @param task linha a gravar.
     */
    @Upsert
    suspend fun upsert(task: TaskEntity)

    /**
     * Apaga uma pendência do usuário.
     *
     * @param ownerId identificador do usuário.
     * @param id identificador da pendência.
     */
    @Query("DELETE FROM tasks WHERE ownerId = :ownerId AND id = :id")
    suspend fun delete(ownerId: String, id: Long)
}

/**
 * Acesso à tabela de limites, sempre filtrado pelo dono.
 */
@Dao
interface CapacityDao {

    /**
     * Acompanha os limites salvos do usuário.
     *
     * @param ownerId identificador do usuário.
     * @return fluxo que emite as linhas a cada alteração.
     */
    @Query("SELECT * FROM capacities WHERE ownerId = :ownerId")
    fun observe(ownerId: String): Flow<List<CapacityEntity>>

    /**
     * Grava o limite de um contexto, substituindo o anterior.
     *
     * @param capacity linha a gravar.
     */
    @Upsert
    suspend fun upsert(capacity: CapacityEntity)
}
