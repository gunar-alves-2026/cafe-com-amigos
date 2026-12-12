package br.edu.ifes.cafecomamigos.ui.navegacao

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

private data class Aba(val rota: String, val titulo: String, val icone: ImageVector)

private val abas = listOf(
    Aba(Rotas.CARDAPIO, "Cardápio", Icons.Filled.LocalCafe),
    Aba(Rotas.PEDIDOS, "Meus pedidos", Icons.Filled.Receipt),
    Aba(Rotas.BALCAO, "Balcão", Icons.Filled.Storefront),
    Aba(Rotas.CONFIGURACOES, "Ajustes", Icons.Filled.Settings),
)

/** Barra de navegação inferior com as 4 telas principais. */
@Composable
fun BarraInferior(navController: NavHostController) {
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route

    NavigationBar {
        abas.forEach { aba ->
            NavigationBarItem(
                selected = rotaAtual == aba.rota,
                onClick = { navController.irParaAba(aba.rota) },
                icon = { Icon(aba.icone, contentDescription = null) },
                label = { Text(aba.titulo) },
            )
        }
    }
}

/**
 * Navega para uma aba sem empilhar telas repetidas:
 * volta até a tela inicial e guarda/restaura o estado de cada aba.
 */
fun NavHostController.irParaAba(rota: String) {
    navigate(rota) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
