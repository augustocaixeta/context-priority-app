package br.edu.iftm.contextpriority

import android.graphics.Color
import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text

/**
 * Activity única do app. Desenha a interface de ponta a ponta no tema escuro.
 */
class MainActivity : ComponentActivity() {

    /**
     * Configura as barras do sistema e abre o conteúdo em Compose.
     *
     * @param savedInstanceState estado salvo pelo sistema, se houver.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            Text(getString(R.string.app_name))
        }
    }
}
