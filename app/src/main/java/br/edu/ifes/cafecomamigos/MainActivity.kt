package br.edu.ifes.cafecomamigos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.edu.ifes.cafecomamigos.ui.navegacao.AppNavHost
import br.edu.ifes.cafecomamigos.ui.theme.CafeTheme

/** Única Activity do app. Toda a interface é desenhada com Jetpack Compose. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CafeTheme {
                AppNavHost()
            }
        }
    }
}
