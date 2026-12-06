package br.edu.iftm.contextpriority.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Linha da tabela de pendências. Cada usuário só enxerga as próprias linhas.
 *
 * @property id identificador gerado pelo banco.
 * @property ownerId identificador do usuário no Firebase.
 * @property title título já validado.
 * @property context nome do contexto.
 * @property priority nome da prioridade.
 * @property deadline prazo em milissegundos desde 1970.
 * @property stage nome da etapa.
 * @property completedAt conclusão em milissegundos desde 1970, ou null quando aberta.
 * @property createdAt cadastro em milissegundos desde 1970.
 */
@Entity(tableName = "tasks", indices = [Index("ownerId")])
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: String,
    val title: String,
    val context: String,
    val priority: String,
    val deadline: Long,
    val stage: String,
    val completedAt: Long?,
    val createdAt: Long
)

/**
 * Linha da tabela de limites. Um contexto sem linha usa o limite inicial.
 *
 * @property ownerId identificador do usuário no Firebase.
 * @property context nome do contexto.
 * @property limit limite de pendências ativas.
 */
@Entity(tableName = "capacities", primaryKeys = ["ownerId", "context"])
data class CapacityEntity(
    val ownerId: String,
    val context: String,
    val limit: Int
)
