package br.edu.ifes.cafecomamigos.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifes.cafecomamigos.data.model.Categoria
import br.edu.ifes.cafecomamigos.ui.componentes.ConteudoComEstado
import br.edu.ifes.cafecomamigos.ui.componentes.TelaPadrao
import br.edu.ifes.cafecomamigos.ui.componentes.emReais
import br.edu.ifes.cafecomamigos.viewmodel.CarrinhoViewModel
import br.edu.ifes.cafecomamigos.viewmodel.DetalheProdutoViewModel
import kotlinx.coroutines.launch

/** Detalhe do produto: recebe o id pela rota "produto/{id}". */
@Composable
fun DetalheProdutoTela(
    produtoId: Int,
    viewModel: DetalheProdutoViewModel,
    carrinho: CarrinhoViewModel,
    onVoltar: () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val escopo = rememberCoroutineScope()

    // Carrega quando a tela abre (ou se o id mudar)
    LaunchedEffect(produtoId) { viewModel.carregar(produtoId) }

    TelaPadrao(titulo = "Detalhes", onVoltar = onVoltar, snackbarHostState = snackbar) { padding ->
        ConteudoComEstado(
            estado = estado,
            mensagemVazio = "",
            onTentarNovamente = { viewModel.carregar(produtoId) },
            modifier = Modifier.padding(padding),
        ) { produto ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AssistChip(onClick = {}, label = { Text(Categoria.rotuloDe(produto.categoria)) })
                Text(produto.nome, style = MaterialTheme.typography.headlineMedium)
                Text(produto.descricao, style = MaterialTheme.typography.bodyLarge)
                Text(
                    produto.preco.emReais(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )

                // Seletor de quantidade
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Quantidade", modifier = Modifier.weight(1f))
                    FilledTonalIconButton(onClick = viewModel::diminuir) {
                        Icon(Icons.Filled.Remove, contentDescription = "Diminuir")
                    }
                    Text(
                        "${viewModel.quantidade}",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    FilledTonalIconButton(onClick = viewModel::aumentar) {
                        Icon(Icons.Filled.Add, contentDescription = "Aumentar")
                    }
                }

                Button(
                    onClick = {
                        carrinho.adicionar(produto, viewModel.quantidade)
                        escopo.launch { snackbar.showSnackbar("${viewModel.quantidade}x ${produto.nome} no carrinho") }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Adicionar • ${(produto.preco * viewModel.quantidade).emReais()}")
                }
            }
        }
    }
}
