package br.edu.ifes.cafecomamigos.ui.componentes

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import java.text.NumberFormat
import java.util.Locale

/**
 * Estrutura comum de todas as telas: barra de título (com "voltar" opcional),
 * barra inferior, botão flutuante e Snackbar. Garante consistência visual.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaPadrao(
    titulo: String,
    onVoltar: (() -> Unit)? = null,
    snackbarHostState: SnackbarHostState? = null,
    acoes: @Composable RowScope.() -> Unit = {},
    barraInferior: @Composable () -> Unit = {},
    botaoFlutuante: @Composable () -> Unit = {},
    conteudo: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    if (onVoltar != null) {
                        IconButton(onClick = onVoltar) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                        }
                    }
                },
                actions = acoes,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            )
        },
        bottomBar = barraInferior,
        floatingActionButton = botaoFlutuante,
        snackbarHost = { if (snackbarHostState != null) SnackbarHost(snackbarHostState) },
        content = conteudo,
    )
}

/** 9.5 -> "R$ 9,50" */
fun Double.emReais(): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(this)
