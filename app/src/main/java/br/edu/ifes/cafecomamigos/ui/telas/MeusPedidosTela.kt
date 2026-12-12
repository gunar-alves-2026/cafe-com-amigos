package br.edu.ifes.cafecomamigos.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifes.cafecomamigos.data.model.Pedido
import br.edu.ifes.cafecomamigos.data.model.StatusPedido
import br.edu.ifes.cafecomamigos.ui.componentes.ConteudoComEstado
import br.edu.ifes.cafecomamigos.ui.componentes.PedidoCard
import br.edu.ifes.cafecomamigos.ui.componentes.TelaPadrao
import br.edu.ifes.cafecomamigos.viewmodel.MeusPedidosViewModel

/** Pedidos do cliente salvo no DataStore, com opção de cancelar. */
@Composable
fun MeusPedidosTela(
    viewModel: MeusPedidosViewModel,
    barraInferior: @Composable () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var pedidoParaCancelar by remember { mutableStateOf<Pedido?>(null) }

    LaunchedEffect(Unit) { viewModel.carregar() }

    // Mostra a mensagem (sucesso ou erro) do cancelamento
    LaunchedEffect(viewModel.mensagem) {
        viewModel.mensagem?.let {
            snackbar.showSnackbar(it)
            viewModel.limparMensagem()
        }
    }

    TelaPadrao(
        titulo = if (viewModel.nomeCliente.isBlank()) "Meus pedidos" else "Pedidos de ${viewModel.nomeCliente}",
        snackbarHostState = snackbar,
        barraInferior = barraInferior,
        acoes = {
            IconButton(onClick = { viewModel.carregar(mostrarCarregando = true) }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Atualizar")
            }
        },
    ) { padding ->
        ConteudoComEstado(
            estado = estado,
            mensagemVazio = "Você ainda não fez pedidos.\nEscolha algo no cardápio!",
            onTentarNovamente = { viewModel.carregar(mostrarCarregando = true) },
            modifier = Modifier.padding(padding),
        ) { pedidos ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(pedidos, key = { it.id }) { pedido ->
                    PedidoCard(pedido = pedido, mostrarCliente = false) {
                        // Só pode cancelar se ainda não começou a ser preparado
                        if (pedido.status == StatusPedido.RECEBIDO) {
                            TextButton(onClick = { pedidoParaCancelar = pedido }) {
                                Text("Cancelar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmação antes de uma ação que não pode ser desfeita
    pedidoParaCancelar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoParaCancelar = null },
            title = { Text("Cancelar pedido #${pedido.id}?") },
            text = { Text("Essa ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.cancelar(pedido)
                    pedidoParaCancelar = null
                }) { Text("Sim, cancelar") }
            },
            dismissButton = {
                TextButton(onClick = { pedidoParaCancelar = null }) { Text("Voltar") }
            },
        )
    }
}
