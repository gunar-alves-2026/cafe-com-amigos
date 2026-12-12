package br.edu.ifes.cafecomamigos.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.edu.ifes.cafecomamigos.viewmodel.UiState

/**
 * Componente usado por TODAS as telas que buscam dados na API.
 * Recebe o estado e desenha a tela certa para cada um dos 4 casos.
 */
@Composable
fun <T> ConteudoComEstado(
    estado: UiState<T>,
    mensagemVazio: String,
    onTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier,
    conteudo: @Composable (T) -> Unit,
) {
    when (estado) {
        is UiState.Carregando -> Carregando(modifier)
        is UiState.Vazio -> MensagemCentral(Icons.Filled.Inbox, mensagemVazio, modifier)
        is UiState.Erro -> MensagemCentral(
            icone = Icons.Filled.CloudOff,
            texto = estado.mensagem,
            modifier = modifier,
            textoBotao = "Tentar de novo",
            onBotao = onTentarNovamente,
        )
        is UiState.Sucesso -> conteudo(estado.dados)
    }
}

@Composable
fun Carregando(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Text("Carregando...", modifier = Modifier.padding(top = 12.dp))
    }
}

/** Ícone + texto centralizados, com botão opcional. Usado para "vazio" e "erro". */
@Composable
fun MensagemCentral(
    icone: ImageVector,
    texto: String,
    modifier: Modifier = Modifier,
    textoBotao: String? = null,
    onBotao: () -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icone, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.secondary)
        Text(
            texto,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
        if (textoBotao != null) {
            Button(onClick = onBotao, modifier = Modifier.padding(top = 16.dp)) { Text(textoBotao) }
        }
    }
}
