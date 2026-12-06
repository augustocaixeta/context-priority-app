package br.edu.iftm.contextpriority

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

import br.edu.iftm.contextpriority.ui.navigation.AppNavHost
import br.edu.iftm.contextpriority.ui.theme.ContextPriorityTheme

import java.util.Locale

/**
 * Activity única do app. Desenha a interface de ponta a ponta no tema escuro e sempre em
 * português do Brasil, inclusive nos seletores de data e hora do sistema.
 */
class MainActivity : ComponentActivity() {

    /**
     * Fixa o idioma do app em português do Brasil, qualquer que seja o idioma do aparelho.
     *
     * @param newBase contexto recebido do sistema.
     */
    override fun attachBaseContext(newBase: Context) {
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(PT_BR)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    /**
     * Configura as barras do sistema, aplica o tema e abre a navegação.
     *
     * @param savedInstanceState estado salvo pelo sistema, se houver.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val container = (application as ContextPriorityApp).container
        setContent {
            ContextPriorityTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavHost(container)
                }
            }
        }
    }
}

/**
 * Idioma do app.
 */
private val PT_BR: Locale = Locale.forLanguageTag("pt-BR")
