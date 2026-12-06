package br.edu.iftm.contextpriority

import android.content.Context

import br.edu.iftm.contextpriority.data.Account
import br.edu.iftm.contextpriority.data.AuthGateway
import br.edu.iftm.contextpriority.data.CapacityStore
import br.edu.iftm.contextpriority.data.RoomCapacityStore
import br.edu.iftm.contextpriority.data.RoomTaskStore
import br.edu.iftm.contextpriority.data.SystemTimeSource
import br.edu.iftm.contextpriority.data.TaskStore
import br.edu.iftm.contextpriority.data.TimeSource
import br.edu.iftm.contextpriority.data.authGatewayFor
import br.edu.iftm.contextpriority.data.local.AppDatabase

import java.time.ZoneId

/**
 * Cria as dependências do app uma única vez, sem biblioteca de injeção de dependência.
 *
 * @param context contexto da aplicação.
 */
class AppContainer(context: Context) {

    private val database by lazy { AppDatabase.build(context) }

    /**
     * Entrada e saída da sessão.
     */
    val auth: AuthGateway = authGatewayFor(context)

    /**
     * Relógio do app.
     */
    val time: TimeSource = SystemTimeSource()

    /**
     * Pendências de uma conta.
     *
     * @param account conta autenticada.
     * @return as pendências da conta.
     */
    fun tasksOf(account: Account): TaskStore = RoomTaskStore(database.taskDao(), account.id, ZoneId.systemDefault())

    /**
     * Limites de uma conta.
     *
     * @param account conta autenticada.
     * @return os limites da conta.
     */
    fun capacitiesOf(account: Account): CapacityStore = RoomCapacityStore(database.capacityDao(), account.id)
}
