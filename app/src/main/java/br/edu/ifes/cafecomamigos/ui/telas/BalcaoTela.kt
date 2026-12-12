package br.edu.ifes.cafecomamigos.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifes.cafecomamigos.data.model.StatusPedido
import br.edu.ifes.cafecomamigos.ui.componentes.ConteudoComEstado
import br.edu.ifes.cafecomamigos.ui.componentes.PedidoCard
import br.edu.ifes.cafecomamigos.ui.componentes.TelaPadrao
import br.edu.ifes.cafecomamigos.viewmodel.BalcaoViewModel

/** Visão do atendente: todos os pedidos, avançar status e cadastrar produto. */
@Composable
fun BalcaoTela(
    viewModel: BalcaoViewModel,
    onNovoProduto: () -> Unit,
    barraInferior: @Composable () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.carregar() }

    LaunchedEffect(viewModel.mensagem) {
        viewModel.mensagem?.let {
            snackbar.showSnackbar(it)
            viewModel.limparMensagem()
        }
    }

    TelaPadrao(
        titulo = "Balcão",
        snackbarHostState = snackbar,
        barraInferior = barraInferior,
        acoes = {
            IconButton(onClick = { viewModel.carregar(mostrarCarregando = true) }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Atualizar")
            }
        },
        botaoFlutuante = {
            ExtendedFloatingActionButton(
                onClick = onNovoProduto,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Novo produto") },
            )
        },
    ) { padding ->
        ConteudoComEstado(
            estado = estado,
            mensagemVazio = "Nenhum pedido por enquanto.",
            onTentarNovamente = { viewModel.carregar(mostrarCarregando = true) },
            modifier = Modifier.padding(padding),
        ) { pedidos ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                // espaço extra embaixo para o botão flutuante não cobrir o último pedido
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(pedidos, key = { it.id }) { pedido ->
                    PedidoCard(pedido = pedido, mostrarCliente = true) {
                        val proximo = StatusPedido.proximo(pedido.status)
                        if (proximo != null) {
                            Button(
                                onClick = { viewModel.avancarStatus(pedido) },
                                enabled = viewModel.atualizandoId == null,
                            ) {
                                if (viewModel.atualizandoId == pedido.id) {
                                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(StatusPedido.rotulo(proximo))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
