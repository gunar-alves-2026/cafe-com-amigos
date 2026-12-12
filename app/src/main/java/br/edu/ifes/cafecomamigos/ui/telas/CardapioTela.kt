package br.edu.ifes.cafecomamigos.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifes.cafecomamigos.data.model.Categoria
import br.edu.ifes.cafecomamigos.ui.componentes.ConteudoComEstado
import br.edu.ifes.cafecomamigos.ui.componentes.ProdutoCard
import br.edu.ifes.cafecomamigos.ui.componentes.TelaPadrao
import br.edu.ifes.cafecomamigos.viewmodel.CardapioViewModel
import br.edu.ifes.cafecomamigos.viewmodel.CarrinhoViewModel
import kotlinx.coroutines.launch

/** Tela inicial: cardápio vindo da API, com filtro por categoria. */
@Composable
fun CardapioTela(
    viewModel: CardapioViewModel,
    carrinho: CarrinhoViewModel,
    onAbrirProduto: (Int) -> Unit,
    onAbrirCarrinho: () -> Unit,
    barraInferior: @Composable () -> Unit,
) {
    // collectAsStateWithLifecycle: a tela "escuta" o StateFlow e se redesenha quando ele muda
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val categoriaSelecionada by viewModel.categoria.collectAsStateWithLifecycle()
    val itensCarrinho by carrinho.itens.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val escopo = rememberCoroutineScope()

    // Busca os dados sempre que a tela aparece (inclusive ao voltar de outra tela)
    LaunchedEffect(Unit) { viewModel.carregar() }

    TelaPadrao(
        titulo = "Café com Amigos",
        snackbarHostState = snackbar,
        barraInferior = barraInferior,
        acoes = {
            IconButton(onClick = { viewModel.carregar(mostrarCarregando = true) }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Atualizar")
            }
            IconButton(onClick = onAbrirCarrinho) {
                // Badge mostra quantos itens tem no carrinho
                BadgedBox(badge = {
                    val total = itensCarrinho.sumOf { it.quantidade }
                    if (total > 0) Badge { Text("$total") }
                }) {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = "Carrinho")
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Filtro por categoria
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = categoriaSelecionada == null,
                        onClick = { viewModel.selecionarCategoria(null) },
                        label = { Text("Todos") },
                    )
                }
                items(Categoria.entries) { cat ->
                    FilterChip(
                        selected = categoriaSelecionada == cat,
                        onClick = { viewModel.selecionarCategoria(cat) },
                        label = { Text(cat.rotulo) },
                    )
                }
            }

            ConteudoComEstado(
                estado = estado,
                mensagemVazio = "Nenhum produto nesta categoria.",
                onTentarNovamente = { viewModel.carregar(mostrarCarregando = true) },
            ) { produtos ->
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(produtos, key = { it.id }) { produto ->
                        ProdutoCard(
                            produto = produto,
                            onClick = { onAbrirProduto(produto.id) },
                            onAdicionar = {
                                carrinho.adicionar(produto)
                                escopo.launch { snackbar.showSnackbar("${produto.nome} adicionado ao carrinho") }
                            },
                        )
                    }
                }
            }
        }
    }
}
