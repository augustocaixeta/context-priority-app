package br.edu.iftm.contextpriority

import android.app.Application

/**
 * Ponto de partida do processo. Guarda as dependências compartilhadas pelas telas.
 */
class ContextPriorityApp : Application() {

    /**
     * Dependências do app, criadas no primeiro uso.
     */
    val container by lazy { AppContainer(this) }
}
